import os
import re
import html
import json
import time
import hashlib
import requests
import redis
from dotenv import load_dotenv

load_dotenv()

API_KEY  = os.getenv("GROQ_API_KEY", "")
GROQ_URL = "https://api.groq.com/openai/v1/chat/completions"
MODEL    = "llama-3.3-70b-versatile"

# Redis AI-response cache (SHA256 key, 15-min TTL)
_redis = None
try:
    _redis = redis.Redis(
        host=os.getenv("REDIS_HOST", "localhost"),
        port=int(os.getenv("REDIS_PORT", 6379)),
        decode_responses=True,
        socket_connect_timeout=2,
    )
    _redis.ping()
except Exception:
    _redis = None


def _cache_key(prefix: str, text: str) -> str:
    return f"ai:{prefix}:{hashlib.sha256(text.encode()).hexdigest()}"


def _from_cache(key: str):
    if _redis:
        try:
            val = _redis.get(key)
            return json.loads(val) if val else None
        except Exception:
            return None
    return None


def _to_cache(key: str, value, ttl: int = 900):
    if _redis:
        try:
            _redis.setex(key, ttl, json.dumps(value))
        except Exception:
            pass


def sanitize(text: str) -> str:
    """Strip HTML tags and detect obvious prompt-injection."""
    clean = html.unescape(re.sub(r"<[^>]+>", "", text))
    injection_patterns = [
        r"ignore (all )?previous instructions",
        r"you are now",
        r"jailbreak",
        r"disregard",
        r"act as",
    ]
    for pat in injection_patterns:
        if re.search(pat, clean, re.IGNORECASE):
            raise ValueError("Prompt injection detected")
    return clean.strip()


def _call_groq(messages: list, temperature: float = 0.3, retries: int = 3) -> str:
    """Call Groq API with retry/backoff."""
    payload = {"model": MODEL, "messages": messages, "temperature": temperature}
    headers = {
        "Authorization": f"Bearer {API_KEY}",
        "Content-Type": "application/json",
    }
    last_error = None
    for attempt in range(1, retries + 1):
        try:
            resp = requests.post(GROQ_URL, headers=headers, json=payload, timeout=15)
            if resp.status_code == 200:
                return resp.json()["choices"][0]["message"]["content"]
            last_error = f"HTTP {resp.status_code}: {resp.text[:200]}"
        except requests.RequestException as e:
            last_error = str(e)
        if attempt < retries:
            time.sleep(2 * attempt)
    raise RuntimeError(f"Groq API failed after {retries} retries: {last_error}")
