# Examples — guided demonstrations

## Example 1: automatic instrumentation

Start the stack and run `python3 scripts/load.py --seconds 90`. Although checkout invokes catalog and shipping, only catalog has `JAVA_TOOL_OPTIONS: -javaagent:/app/opentelemetry-javaagent.jar` enabled in `compose.yaml`. Inspect the OpenTelemetry settings, Collector pipeline and Prometheus scrape configuration. Open `http://localhost:9464/metrics` to see the translated exposition, then Prometheus.

Query:

```promql
sum by (service_name) (rate(http_server_request_duration_seconds_count[1m]))
```

This estimates completed requests per second. Inspect the catalog histogram's `_bucket`, `_sum`, and `_count` series. Explain why the two other services have no application metrics yet and why `up == 1` is not proof that all three services work.

## Example 2: manual instrumentation

Read `CatalogController.kt`. An OpenTelemetry counter `lab.catalog.lookups` counts lookups by the low-cardinality outcome `found` or `not_found` using the agent's GlobalOpenTelemetry instance.

```sh
curl -i http://localhost:8081/products/p1
curl -i http://localhost:8081/products/missing
```

After an export and scrape, inspect `lab_catalog_lookups_total` in Prometheus and compare its `outcome` series. Contrast this business counter with automatically recorded HTTP request metrics. Do not attach product IDs, user IDs or arbitrary URLs as metric labels: this causes high cardinality.
