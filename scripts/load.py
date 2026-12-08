#!/usr/bin/env python3
"""Generate bounded local HTTP traffic; no third-party packages required."""
import argparse
import time
from urllib.request import urlopen
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode

p = argparse.ArgumentParser()
p.add_argument("--scenario", choices=["normal", "slow", "failure", "mixed"], default="normal")
p.add_argument("--seconds", type=int, default=60)
p.add_argument("--interval", type=float, default=0.2)
a = p.parse_args()
if a.seconds <= 0 or a.interval < 0.05:
    p.error("seconds must be positive and interval at least 0.05")
end = time.monotonic() + a.seconds
n = 0
while time.monotonic() < end:
    scenario = a.scenario if a.scenario != "mixed" else ["normal", "normal", "slow", "failure"][n % 4]
    query = urlencode({"productId": "p1", "quantity": 2, "scenario": scenario})
    start = time.monotonic()
    try:
        with urlopen("http://127.0.0.1:8080/checkout-quotes?" + query, timeout=8) as response:
            status = response.status
    except HTTPError as e:
        status = e.code
        e.close()
    except (URLError, TimeoutError) as e:
        status = str(e)
    print(f"{scenario:8} {status} {(time.monotonic()-start)*1000:.0f} ms", flush=True)
    n += 1
    time.sleep(a.interval)
