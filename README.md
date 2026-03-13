# ITSM Notification Service

Event-driven notification microservice. Consumes Kafka/Event Hub events and dispatches email, Slack, and SMS notifications.

## Kafka Topics Consumed

| Topic | Trigger | Action |
|---|---|---|
| `incident.created` | New incident | Notify reporter + assigned group |
| `incident.status.changed` | Status update | Notify stakeholders |
| `incident.sla.breached` | SLA breach | Alert managers + escalation |

## Run Locally

```bash
mvn clean package -DskipTests
java -jar target/notification-service-1.0.0-SNAPSHOT.jar \
  --KAFKA_BOOTSTRAP_SERVERS=localhost:9092 \
  --EUREKA_URL=http://localhost:8761/eureka/
```

## Configuration

| Env Variable | Default | Description |
|---|---|---|
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka/Event Hubs endpoint |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | Service registry |
| `MAIL_HOST` | `smtp.sendgrid.net` | SMTP server |
| `MAIL_USERNAME` | `apikey` | SMTP username |
| `MAIL_PASSWORD` | — | SMTP password / API key |

## Docker

```bash
docker build -t itsm-notification-service:latest .
docker run -p 8083:8083 \
  -e KAFKA_BOOTSTRAP_SERVERS=host.docker.internal:9092 \
  itsm-notification-service:latest
```
