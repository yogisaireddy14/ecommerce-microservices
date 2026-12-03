# ChangeRadar E-Commerce Microservices Testbed

A Java 17 / Spring Boot 3.3.5 Maven multi-module repository containing **16 independently runnable services**. Built as a realistic repository for ChangeRadar pull-request impact analysis, dependency mapping, risk scoring, test generation and incident investigation.

## Services

| Service | Port | Responsibility |
|---|---:|---|
| api-gateway | 8080 | Central entry point and route registry |
| identity-service | 8081 | Authentication, roles and permissions |
| customer-service | 8082 | Customer profiles and addresses |
| catalog-service | 8083 | Product catalog and product details |
| pricing-service | 8084 | Pricing, tax and discounts |
| cart-service | 8085 | Shopping cart and validation |
| order-service | 8086 | Order orchestration and lifecycle |
| inventory-service | 8087 | Stock levels and reservations |
| payment-service | 8088 | Payment authorization and refunds |
| shipping-service | 8089 | Shipment creation and tracking |
| notification-service | 8090 | Email and SMS notification simulation |
| promotion-service | 8091 | Coupons and promotional rules |
| review-service | 8092 | Product ratings and customer reviews |
| recommendation-service | 8093 | Personalized product recommendations |
| search-service | 8094 | Product and order search |
| returns-service | 8095 | Returns, exchanges and refund requests |

## Requirements

- JDK 17+
- Maven 3.9+
- Git
- No Docker, database, Kafka or paid service is required for this starter.

## Build and test

From the repository root:

```bash
mvn clean verify
```

## Run an individual service

```bash
mvn -pl catalog-service spring-boot:run
```

Run each application in its own terminal. Or on Windows PowerShell use:

```powershell
.\scripts\start-all.ps1
```

Every service exposes the same diagnostic endpoints:
- `GET /api/<route>/health`
- `GET /api/<route>/info`
- `POST /api/<route>/simulate`
- `GET /api/<route>/failure` (intentional HTTP 500 for incident testing)
- `GET /actuator/health`

Example for Catalog (port 8083):

```bash
curl http://localhost:8083/api/catalog/health
curl http://localhost:8083/actuator/health
curl -X POST http://localhost:8083/api/catalog/simulate -H "Content-Type: application/json" -d '{"sku":"SKU-100","quantity":2}'
```

## Intended dependency map for ChangeRadar

These are explicit business dependency edges for ChangeRadar's service topology. They are documented architecture relationships; actual cross-service HTTP/event integration is an extension point in this starter.

```text
API Gateway -> Identity, Customer, Catalog, Cart, Order, Search
Identity -> Customer
Customer -> Order, Cart, Review, Returns, Notification
Cart -> Customer, Catalog, Pricing, Promotion, Inventory
Order -> Customer, Cart, Pricing, Promotion, Inventory, Payment, Shipping, Notification
Pricing -> Catalog, Promotion
Inventory -> Catalog, Order, Returns
Payment -> Order, Customer, Returns
Shipping -> Order, Customer, Notification
Notification -> Customer
Promotion -> Pricing, Customer
Review -> Customer, Catalog
Recommendation -> Customer, Catalog, Review
Search -> Catalog, Pricing, Review
Returns -> Order, Payment, Inventory, Notification
```

## Suggested ChangeRadar PR scenarios

1. **Catalog contract regression:** rename a product response field; trace impact to Cart, Search, Review and Recommendation.
2. **Pricing regression:** change tax or discount calculation; trace impact to Cart and Order.
3. **Inventory race condition:** alter reservation/release semantics; trace impact to Cart, Order and Returns.
4. **Payment status regression:** change payment status values; trace impact to Order and Returns.
5. **Security regression:** weaken role checks in Identity; trace impact to Gateway and customer-facing APIs.
6. **Notification payload change:** rename event fields; trace impact to Order and Shipping.
7. **Operational failure:** call a service's `/failure` endpoint and test monitoring/incident investigation.

## Push to GitHub

```bash
git init
git add .
git commit -m "Initial 16-service e-commerce platform"
git branch -M main
git remote add origin https://github.com/<your-user>/<your-repo>.git
git push -u origin main
```

GitHub Actions runs `mvn -B clean verify` for pushes and pull requests.

## Scope

Each service is a separate Spring Boot application with its own port, configuration, controller and test. This is a runnable microservice-shaped testbed, not a fully production-hardened commerce system: persistent storage, real authentication, message broker integration, service discovery, distributed tracing and live inter-service calls are intentionally left as follow-on work. The dependency map is included to support ChangeRadar topology and impact-analysis tests without requiring Docker or local infrastructure.
