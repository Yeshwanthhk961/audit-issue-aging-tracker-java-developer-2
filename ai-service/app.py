import os
from flask import Flask, jsonify, request
from flask_limiter import Limiter
from flask_limiter.util import get_remote_address
from dotenv import load_dotenv

from routes.describe  import describe_bp
from routes.recommend import recommend_bp
from routes.report    import report_bp
from routes.health    import health_bp

# Try to load .env from current dir or parent dir
load_dotenv()
if not os.getenv("REDIS_HOST"):
    load_dotenv(os.path.join(os.path.dirname(__file__), "..", ".env"))


app = Flask(__name__)

# ── Rate limiting ──────────────────────────────────────────────
limiter = Limiter(
    get_remote_address,
    app=app,
    default_limits=["30 per minute"],
    storage_uri=f"redis://{os.getenv('REDIS_HOST','localhost')}:{os.getenv('REDIS_PORT',6379)}",
    storage_options={"socket_connect_timeout": 2},
    strategy="fixed-window",
)

# ── Input size guard (middleware) ──────────────────────────────
@app.before_request
def limit_payload_size():
    max_bytes = 1024 * 10  # 10 KB
    if request.content_length and request.content_length > max_bytes:
        return jsonify({"error": "Request payload too large"}), 413


# ── Register blueprints ────────────────────────────────────────
app.register_blueprint(describe_bp)
app.register_blueprint(recommend_bp)
app.register_blueprint(report_bp)
app.register_blueprint(health_bp)


# ── 429 / 400 JSON handlers ────────────────────────────────────
@app.errorhandler(429)
def rate_limit_exceeded(e):
    return jsonify({"error": "Rate limit exceeded. Max 30 requests/minute."}), 429


@app.errorhandler(404)
def not_found(e):
    return jsonify({"error": "Endpoint not found"}), 404


@app.errorhandler(500)
def server_error(e):
    return jsonify({"error": "Internal server error"}), 500


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=False)
