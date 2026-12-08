#!/usr/bin/env python3
"""Run after services have started; checks business API contracts."""
import json
from urllib.request import urlopen
from urllib.error import HTTPError

def get(path, status):
    try:
        with urlopen("http://127.0.0.1:" + path, timeout=10) as r:
            actual, data = r.status, json.load(r)
    except HTTPError as e:
        actual, data = e.code, None
        e.close()
    assert actual == status, (path, actual, status)
    return data

assert get("8081/products/p1", 200)["priceCents"] == 500
assert get("8082/shipping-quotes?zone=remote", 200)["feeCents"] == 900
assert get("8080/checkout-quotes?quantity=2", 200)["totalCents"] == 1300
assert get("8080/checkout-quotes?scenario=slow", 200)["totalCents"] == 800
get("8080/checkout-quotes?scenario=failure", 502)
get("8080/checkout-quotes?productId=missing", 404)
get("8080/checkout-quotes?quantity=0", 400)
print("Business API smoke checks passed.")
