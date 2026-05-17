import json, re
from flask import Blueprint, request, jsonify
from datetime import datetime, timezone
from services.groq_client import sanitize, _call_groq, _cache_key, _from_cache, _to_cache

recommend_bp = Blueprint("recommend", __name__)

PROMPT_TEMPLATE = """You are a professional audit expert.

Provide exactly 3 actionable recommendations for the given audit issue.

STRICT RULES:
- Return ONLY valid JSON array, no markdown, no explanation
- Exactly 3 items
- Priority order: High, Medium, Low
- Each description max 1 sentence

Format:
[
  {{"action_type":"Fix","description":"...","priority":"High"}},
  {{"action_type":"Improve","description":"...","priority":"Medium"}},
  {{"action_type":"Monitor","description":"...","priority":"Low"}}
]

Audit Issue: {issue}"""

FALLBACK = [
    {"action_type": "Fix", "description": "Review and immediately remediate the identified control gap.", "priority": "High"},
    {"action_type": "Improve", "description": "Update the audit workflow to prevent recurrence of this issue.", "priority": "Medium"},
    {"action_type": "Monitor", "description": "Track implemented changes and verify effectiveness over 30 days.", "priority": "Low"},
]


def _extract_recommendations(text: str):
    match = re.search(r"\[.*\]", text, re.DOTALL)
    if not match:
        return None
    try:
        parsed = json.loads(match.group(0))
        if isinstance(parsed, list) and len(parsed) == 3:
            return parsed
    except json.JSONDecodeError:
        return None
    return None


@recommend_bp.route("/recommend", methods=["POST"])
def recommend():
    data = request.get_json(silent=True)
    if not data or "issue" not in data:
        return jsonify({"error": "Field 'issue' is required"}), 400

    raw = data["issue"]
    if not isinstance(raw, str) or len(raw.strip()) < 5:
        return jsonify({"error": "Issue must be a non-empty string (min 5 chars)"}), 400

    try:
        issue = sanitize(raw)
    except ValueError as e:
        return jsonify({"error": str(e)}), 400

    key = _cache_key("recommend", issue)
    cached = _from_cache(key)
    if cached:
        return jsonify({"recommendations": cached, "cached": True,
                        "generated_at": datetime.now(timezone.utc).isoformat()})

    try:
        prompt   = PROMPT_TEMPLATE.format(issue=issue)
        raw_resp = _call_groq([{"role": "user", "content": prompt}])
        recs     = _extract_recommendations(raw_resp)
        if recs is None:
            recs = FALLBACK
            is_fallback = True
        else:
            is_fallback = False
            _to_cache(key, recs)
        return jsonify({
            "recommendations": recs,
            "is_fallback": is_fallback,
            "cached": False,
            "generated_at": datetime.now(timezone.utc).isoformat()
        })
    except Exception as e:
        return jsonify({
            "recommendations": FALLBACK,
            "is_fallback": True,
            "error": str(e),
            "generated_at": datetime.now(timezone.utc).isoformat()
        }), 200
