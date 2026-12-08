# Home assignment — Build a Grafana monitoring dashboard (30–40 min)

Starting from your completed lab repository, visualise the metrics you already queried in Prometheus. No new application code, alerts, SLO calculations or external services are required.

## Tasks

1. With the lab stack running, start Grafana:

   ```sh
   docker compose --profile assignment up -d grafana
   ```

   Open http://localhost:3000 and log in with `admin` / `lab-admin`. The Prometheus data source is already configured.
2. Under Dashboards > Service Monitoring, open **SDE – starter dashboard**, which already has one request-rate panel. Use **Save as copy** to create your own editable dashboard (e.g. `Checkout monitoring`). Keep the existing request-rate panel and add one Time series panel for the mean HTTP request duration by service using your completed query from Exercise 3. Use seconds as the unit and `{{service_name}}` as the legend. The query returns seconds, not milliseconds.
3. Add a Stat panel displaying the successful checkout counter from Exercise 2 (`lab_checkout_quotes_successful_total{service_name="checkout-service"}`). Use the last non-null value. The counter reports successes since the current checkout process started; it is not a lifetime total.
4. Generate normal traffic for 90 seconds, followed by slow traffic for 90 seconds. Set the dashboard time range to the last 15 minutes and refresh every 5 or 10 seconds. Observe changes in latency and request rate. Take one screenshot showing both phases and explain the likely cause in 3–5 sentences.

## Submission

Submit the exported Grafana dashboard JSON (use the dashboard export/share options), one screenshot and your short explanation. Ensure the dashboard has three panels, meaningful units and service labels, and is readable. No separate report is needed.

Optional: Add a panel showing HTTP response rates grouped by service and status code, using the optional query in Exercise 3, and generate failure traffic. Alerting, SLI/SLOs and distributed tracing can be explored later but are not assessed in this assignment.
