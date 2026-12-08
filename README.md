# Service Monitoring and Observability — SDE lab

A small Kotlin/Spring Boot application that composes REST services and demonstrates metric-based observability with OpenTelemetry, Prometheus and Grafana. This is the **student starter**: only the catalog is instrumented initially. The exercise TODOs are intentional.

## Architecture

```mermaid
flowchart LR
  U[Client] -->|HTTP GET| C[Checkout service]
  C -->|HTTP GET| P[Catalog service]
  C -->|HTTP GET| S[Shipping service]
  C -.->|OTLP after exercise 1| O[OTel Collector]
  P -.->|OTLP| O
  S -.->|OTLP after exercise 1| O
  M[Prometheus] -->|scrape /metrics| O
  G[Grafana] -->|PromQL queries| M
```

Checkout is a Process-Centric Service; catalog is a simplified Data Service (in-memory); shipping is a Business Logic Service with controllable delay/failure. Shipping is a local simulation, not an external provider or adapter. The lab is not intended to satisfy the four-layer final project requirements.

## Prerequisites

- Docker Engine/Desktop with Docker Compose v2, Internet access for the initial image build.
- `curl` and Python 3 for the optional traffic and smoke scripts.
- JDK 21 and Maven 3.9 only if building outside Docker; no local Kotlin installation needed.

## Start

```sh
docker compose up --build -d
docker compose logs -f checkout-service
```

Wait for Spring Boot to start in all three services, then in another terminal:

```sh
python3 scripts/smoke.py
curl -s 'http://localhost:8080/checkout-quotes?productId=p1&quantity=2&zone=local'
```

Expected quote: `{"productId":"p1","quantity":2,"subtotalCents":1000,"shippingCents":300,"totalCents":1300,"currency":"EUR"}`.

| Endpoint | URL |
|---|---|
| Checkout | http://localhost:8080/checkout-quotes |
| Catalog | http://localhost:8081/products/p1 |
| Shipping | http://localhost:8082/shipping-quotes |
| Collector metrics | http://localhost:9464/metrics |
| Prometheus | http://localhost:9090 |
| Grafana (home assignment only) | http://localhost:3000 (admin / lab-admin) |

All exposed ports bind to localhost. Credentials and fault controls are strictly for the classroom. The images use explicit releases for the lab prototype, not a production security baseline.

## Follow the lab

Grafana is not started by default. For the home assignment only, run `docker compose --profile assignment up -d grafana`.

1. [Examples](docs/examples.md): automatic instrumentation and a manual business counter.
2. [Exercises](docs/exercises.md): instrument both remaining services, count successful checkout quotes, and diagnose faults with PromQL.
3. [Home assignment](docs/home-assignment.md): start Grafana and create a small dashboard using the queries from the lab.
4. [API contracts](docs/api.md).

Allow several export/scrape cycles (5 s each) after traffic starts. Use at least 60–90 s of traffic for rate queries. Inspect actual metric and label names at `/metrics` if queries return no data. With this exporter configuration the expected names are `http_server_request_duration_seconds_*`, `http_client_request_duration_seconds_*`, `lab_catalog_lookups_total`; service identity is `service_name`. Prometheus `up` measures reachability of the Collector scrape endpoint, not individual applications.

```sh
python3 scripts/load.py --scenario mixed --seconds 90
docker compose --profile assignment down
# To reset Grafana's saved UI state too: docker compose --profile assignment down -v
```

## Implementation status

Draft starter: business code, deployment configuration, examples, exercises, scripts and a provisioned one-panel dashboard for the assignment. The source/configuration files were statically checked; the complete Docker build and runtime have not been tested yet. Run the smoke script and validate the exported metric names before using the lab in a live session. No slides or separate instructor solutions yet.

## References

- [OpenTelemetry Java instrumentation](https://opentelemetry.io/docs/languages/java/instrumentation/)
- [HTTP semantic conventions](https://opentelemetry.io/docs/specs/semconv/http/http-metrics/)
- [OpenTelemetry Java API](https://opentelemetry.io/docs/languages/java/api/)
- [Prometheus query functions](https://prometheus.io/docs/prometheus/latest/querying/functions/)
- [Grafana provisioning](https://grafana.com/docs/grafana/latest/administration/provisioning/)
