from flask import Blueprint, request, jsonify
from datetime import datetime, timezone
from services.groq_client import sanitize, _call_groq, _cache_key, _from_cache, _to_cache

describe_bp = Blueprint("describe", __name__)

PROMPT_TEMPLATE = """You are a senior internal audit expert.

Given the audit issue below, produce a clear, professional 2-3 sentence description that:
- Explains the root cause and business impact
- Uses formal audit language
- Is factual and specific

Audit Issue: {issue}

Respond with ONLY the description text, no labels or JSON."""


@describe_bp.route("/describe", methods=["POST"])
def describe():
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

    key = _cache_key("describe", issue)
    cached = _from_cache(key)
    if cached:
        return jsonify({"description": cached, "cached": True,
                        "generated_at": datetime.now(timezone.utc).isoformat()})

    try:
        prompt = PROMPT_TEMPLATE.format(issue=issue)
        description = _call_groq([{"role": "user", "content": prompt}])
        _to_cache(key, description)
        return jsonify({
            "description": description,
            "cached": False,
            "is_fallback": False,
            "generated_at": datetime.now(timezone.utc).isoformat()
        })
    except Exception as e:
        return jsonify({
            "description": "AI service temporarily unavailable. Please review this issue manually.",
            "is_fallback": True,
            "error": str(e),
            "generated_at": datetime.now(timezone.utc).isoformat()
        }), 200
