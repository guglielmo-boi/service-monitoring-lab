# Incremental exercises

Use the same working tree throughout. Complete the guided examples first and keep the stack running. Times assume images have already been built and the examples have been completed. Work in Prometheus at http://localhost:9090; Grafana is reserved for the home assignment.

## 1 — Instrument the composition (15 min)

**Goal:** Enable automatic instrumentation on the two remaining services.

1. In `compose.yaml`, copy the catalog's `JAVA_TOOL_OPTIONS` setting into the two Exercise 1 TODOs. Each service already has its own `OTEL_SERVICE_NAME` and shared exporter settings.
2. Recreate the affected containers with `docker compose up -d shipping-service checkout-service`. Wait for both applications to start, then run `python3 scripts/load.py --seconds 60`.
3. Run the request-rate query from Example 1 in Prometheus. Identify the three services. Optionally inspect `http_client_request_duration_seconds_count` for checkout's outgoing requests.

**Check:** After export and scrape cycles, the request-rate query shows catalog, shipping and checkout. Explain why only catalog was visible before the change.

## 2 — Count successful checkout quotes (15–20 min)

**Goal:** Add a simple application-specific counter using the OpenTelemetry API.

1. In `CheckoutController.kt`, at the two Exercise 2 TODOs, declare a counter named `lab.checkout.quotes.successful` and increment it once before returning a successful quote. Follow the catalog example; this time no attributes are required. Import `io.opentelemetry.api.GlobalOpenTelemetry`.
2. Rebuild and restart checkout with `docker compose up -d --build checkout-service`. Wait for startup, then send a successful request:

   ```sh
   curl -i 'http://localhost:8080/checkout-quotes?productId=p1'
   ```

3. Wait for export and scraping (allow 15 seconds), then query `lab_checkout_quotes_successful_total{service_name="checkout-service"}`. Repeat the successful request and verify that the counter increases by one. Send `curl -i 'http://localhost:8080/checkout-quotes?scenario=failure'` and verify that the counter does not increase after another export/scrape cycle. Stop any background traffic before these checks.

**Check:** The counter measures successful business operations, rather than all incoming requests. It resets if the process restarts.

Optional: Add bounded outcome attributes to record both successful and unsuccessful quotations, following Example 2. Not required for the next exercise or assignment.

## 3 — Diagnose a slow service with Prometheus (20 min)

**Goal:** Use PromQL to identify a bottleneck in the composition.

1. Reuse the request-rate query from Example 1. In Prometheus, select Graph and a short time range (e.g. 15 minutes).
2. Complete the mean-duration query by replacing `METRIC_SUM` and `METRIC_COUNT` with the HTTP server duration histogram's `_sum` and `_count` metric names (inspect the metric selector or Collector exposition if needed):

   ```promql
   sum by (service_name) (rate(METRIC_SUM[1m]))
   /
   sum by (service_name) (rate(METRIC_COUNT[1m]))
   ```

   The result is seconds per request, averaged over the last minute. No requests means no defined average. The sum of duration rates divided by the count rate weights requests correctly.
3. Run the following in sequence (each runs for 90 seconds; inspect the graphs during or after the experiments):

   ```sh
   python3 scripts/load.py --scenario normal --seconds 90
   python3 scripts/load.py --scenario slow --seconds 90
   ```

   Which two services become slower? Which remains approximately unchanged? Which dependency is the likely source of the degradation? Explain why the sequential traffic generator may also show lower throughput when shipping is slow.

**Check:** Identify shipping as the likely bottleneck and observe increased checkout latency. Use your actual graphs, not exact expected latency numbers. Save the two completed PromQL queries for the home assignment.

Optional: Run `python3 scripts/load.py --scenario failure --seconds 90` and inspect `sum by (service_name, http_response_status_code) (rate(http_server_request_duration_seconds_count[1m]))`. Shipping returns 503 and checkout returns 502. A status series that has never been observed may be absent, rather than zero.

Metric names above are expected for the pinned exporter configuration; inspect `/metrics` on port 9464 if they differ. See [Prometheus histograms](https://prometheus.io/docs/practices/histograms/) for the average calculation.
