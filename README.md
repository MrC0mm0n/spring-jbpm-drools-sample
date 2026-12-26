# Spring Boot + jBPM + Drools Sample

Sample project integrating **Spring Boot 3.5.10**, **jBPM**, and **Drools** via **Apache KIE 10.2.0** (`jbpm-with-drools-spring-boot-starter` + `kogito-maven-plugin`).

## Flow Overview

1. Client calls `POST /api/orders/process` (or `GET /api/orders/sample`).
2. `OrderProcessService` starts the jBPM BPMN2 process `orderApproval` (`src/main/resources/com/example/order/order-approval.bpmn`).
3. The BPMN2 **Business Rule Task** executes Drools rules in `ruleflow-group "discount-rules"` (`src/main/resources/com/example/order/order-discount.drl`):
   - `GOLD`: 20% discount
   - `SILVER`: 10% discount
   - `REGULAR` / other: 0% discount
   - Auto-approved if `finalAmount <= 1000`, otherwise flagged for `MANUAL_REVIEW`.
4. The BPMN2 **Exclusive Gateway** routes the order to either **Auto-Approve Order** (`APPROVED`) or **Flag for Manual Review** (`MANUAL_REVIEW`).

## Running Tests

```powershell
mvn test
```

> If your OpenJDK truststore hits a `PKIX path building failed` error when downloading Maven dependencies on Windows, pass the Windows system root store:
> ```powershell
> $env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT"
> mvn test
> ```

## Running the App

```powershell
mvn spring-boot:run
```

Then test the endpoints:

```powershell
# Run built-in sample orders
curl http://localhost:8080/api/orders/sample

# Submit a custom order
curl -X POST http://localhost:8080/api/orders/process `
  -H "Content-Type: application/json" `
  -d '{"customerName":"Jane","customerTier":"GOLD","amount":600}'
```

Apache KIE / Kogito also auto-generates REST endpoints for the BPMN2 process at `/orderApproval`.
