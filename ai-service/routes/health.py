import time
from flask import Blueprint, jsonify
from services.groq_client import _redis

health_bp = Blueprint("health", __name__)
_start_time = time.time()


@health_bp.route("/health", methods=["GET"])
def health():
    redis_ok = False
    if _redis:
        try:
            _redis.ping()
            redis_ok = True
        except Exception:
            pass

    uptime_sec = round(time.time() - _start_time)
    return jsonify({
        "status": "ok",
        "model": "llama-3.3-70b-versatile",
        "redis_connected": redis_ok,
        "uptime_seconds": uptime_sec,
    })
