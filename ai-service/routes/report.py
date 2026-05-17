import json, re
from flask import Blueprint, request, jsonify
from datetime import datetime, timezone
from services.groq_client import sanitize, _call_groq, _cache_key, _from_cache, _to_cache

report_bp = Blueprint("report", __name__)

PROMPT_TEMPLATE = """You are a senior audit report writer.

Generate a structured internal audit report for the issue below.

Return ONLY valid JSON in this exact format:
{{
  "title": "Audit Report: [brief issue title]",
  "executive_summary": "2-3 sentence summary for senior management",
  "overview": "Detailed paragraph describing the issue context and scope",
  "risk_rating": "Critical|High|Medium|Low",
  "key_findings": [
    "Finding 1",
    "Finding 2",
    "Finding 3"
  ],
  "recommendations": [
    "Recommendation 1",
    "Recommendation 2",
    "Recommendation 3"
  ],
  "conclusion": "1-2 sentences on expected outcome if recommendations are adopted"
}}

Audit Issue: {issue}"""

FALLBACK_REPORT = {
    "title": "Audit Report: Issue Under Review",
    "executive_summary": "An audit issue has been identified requiring management attention and remediation.",
    "overview": "The identified issue represents a control gap that may expose the organisation to operational or compliance risk.",
    "risk_rating": "Medium",
    "key_findings": ["Control gap identified", "Process documentation incomplete", "Monitoring not in place"],
    "recommendations": ["Implement corrective controls", "Update process documentation", "Establish ongoing monitoring"],
    "conclusion": "Timely implementation of the recommendations will reduce exposure and improve the control environment.",
    "is_fallback": True
}


def _extract_report(text: str):
    match = re.search(r"\{.*\}", text, re.DOTALL)
    if not match:
        return None
    try:
        return json.loads(match.group(0))
    except json.JSONDecodeError:
        return None


@report_bp.route("/generate-report", methods=["POST"])
def generate_report():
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

    key = _cache_key("report", issue)
    cached = _from_cache(key)
    if cached:
        return jsonify({**cached, "cached": True,
                        "generated_at": datetime.now(timezone.utc).isoformat()})

    try:
        prompt   = PROMPT_TEMPLATE.format(issue=issue)
        raw_resp = _call_groq([{"role": "user", "content": prompt}], temperature=0.4)
        report   = _extract_report(raw_resp)
        if report is None:
            report = FALLBACK_REPORT.copy()
        else:
            report["is_fallback"] = False
            _to_cache(key, report)
        report["generated_at"] = datetime.now(timezone.utc).isoformat()
        return jsonify(report)
    except Exception as e:
        return jsonify({**FALLBACK_REPORT,
                        "error": str(e),
                        "generated_at": datetime.now(timezone.utc).isoformat()}), 200
