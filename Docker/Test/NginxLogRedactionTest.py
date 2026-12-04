"""Exercise each checked-in access-log format with real Nginx and synthetic tokens."""

import os
from pathlib import Path
import re
import subprocess
import tempfile
import time
from urllib.request import Request, urlopen
import uuid


def docker(*args):
    return subprocess.check_output(["docker", *args], text=True).strip()


def verify(config):
    source = config.read_text(encoding="utf-8")
    start = source.find("    map $", source.index("http {"))
    log_end = source.index("    access_log ")
    # Development originally had no maps. Keeping its real format makes this regression visible.
    if start == -1 or start > log_end:
        start = source.index("    log_format main ")
    logging = source[start:log_end]
    name = "cassy-log-test-" + uuid.uuid4().hex[:12]
    with tempfile.TemporaryDirectory(prefix="cassy-nginx-log-") as directory:
        fixture = Path(directory) / "Nginx.conf"
        fixture.write_text(
            "events {}\nhttp {\n" + logging +
            "access_log /tmp/Access.log main;\n"
            "server { listen 8080; location / { return 204; } }\n}\n",
            encoding="utf-8",
        )
        try:
            docker("run", "-d", "--name", name, "-p", "127.0.0.1::8080",
                   "--mount", f"type=bind,source={fixture},target=/etc/nginx/nginx.conf,readonly",
                   os.environ.get("CASSY_NGINX_TEST_IMAGE", "nginx:1.27-alpine"))
            port = docker("port", name, "8080/tcp").rsplit(":", 1)[1]
            base = "http://127.0.0.1:" + port
            for attempt in range(50):
                try:
                    with urlopen(base + "/health", timeout=1) as response:
                        assert response.status == 204
                    break
                except OSError:
                    if attempt == 49:
                        raise
                    time.sleep(0.1)
            cases = [
                ("/r/demo-receipt-private?access_token=demo-query-private", "/r/<redacted>"),
                ("/receipts/demo-receipt-private/pdf", "/receipts/<redacted>/pdf"),
                ("/bagian/demo-share-private", "/bagian/<redacted>"),
                ("/order/demo-table-private", "/order/<redacted>"),
                ("/api/v1/public/receipts/short/demo-short-private", "/api/v1/public/receipts/short/<redacted>"),
                ("/api/v1/public/split-shares/demo-share-private/pay", "/api/v1/public/split-shares/<redacted>/pay"),
                ("/api/v1/public/orders/track/demo-order-private", "/api/v1/public/orders/track/<redacted>"),
                ("/api/v1/public/qr/demo-table-private", "/api/v1/public/qr/<redacted>"),
                ("/ws?ticket=demo-ws-private&ticket=demo-second-private", "/ws"),
                ("/api/v1/health?ticket=demo-query-private", "/api/v1/health"),
            ]
            referers = [
                "https://guest.example/r/demo-referer-private?ticket=demo-ref-query-private",
                "https://guest.example/api/v1/public/qr/demo-referer-private?access_token=demo-ref-query-private",
                "https://guest.example/ws?ticket=demo-ref-query-private",
            ]
            for index, (path, _) in enumerate(cases):
                request = Request(base + path, headers={"Referer": referers[index % len(referers)]})
                with urlopen(request, timeout=3) as response:
                    assert response.status == 204
            logs = docker("exec", name, "cat", "/tmp/Access.log")
            if re.search(r"demo-[a-z-]+-private|ticket=|access_token=", logs):
                raise AssertionError(config.name + ": sensitive fixture reached access log")
            for _, expected in cases:
                assert f"GET {expected} HTTP/1.1" in logs, (config.name, expected)
            assert "https://guest.example/r/<redacted>" in logs
            assert "https://guest.example/api/v1/public/qr/<redacted>" in logs
            assert '"https://guest.example/ws"' in logs
            print(config.name + ": 10 requests and token-bearing referers redacted")
        finally:
            docker("rm", "-f", name)


if __name__ == "__main__":
    nginx = Path(__file__).resolve().parents[1] / "Nginx"
    for filename in ("Nginx.conf", "NginxDemo.conf", "NginxProd.conf"):
        verify(nginx / filename)
