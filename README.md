# Microservices Task — Trainer Workload

This package contains 3 modules:

```
eureka-server/              -> Discovery server (port 8761)
trainer-workload-service/   -> New microservice (port 8081)
main-service/               -> "Spring_Security" project,
                                updated with Feign client + Eureka + Circuit Breaker
                                (default port 8080)
```

## Startup order

1. **Eureka Server** (must be started first):
   ```
   cd eureka-server
   ./mvnw spring-boot:run
   ```
   Dashboard opens at `http://localhost:8761`.

2. **Trainer Workload Service**:
   ```
   cd trainer-workload-service
   ./mvnw spring-boot:run
   ```
   After a few seconds, `TRAINER-WORKLOAD-SERVICE` appears on the Eureka dashboard.

3. **Main Service** (your original project, with the `local` profile):
   ```
   cd main-service
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
   ```
   `GYM-MANAGEMENT` also appears on the Eureka dashboard.

## What was added / changed

### 1. `trainer-workload-service` (new microservice)
- `POST /api/v1/trainer-workloads` — accepts a trainer workload change (ADD/DELETE)
- `GET /api/v1/trainer-workloads/{username}` — returns the trainer's monthly summary
- Data is stored **in-memory** (`ConcurrentHashMap`), no external database
- Protected with a JWT Bearer token (`jwt.secret` must match the main service)
- Two-level logging with a `transactionId` for every request (transaction + operation level)
- Registers with Eureka under the name `trainer-workload-service`
- Full unit test suite: `TrainerWorkloadTest`, `TrainerWorkloadServiceImplTest`,
  `TrainerWorkloadRepositoryTest`, `TrainerWorkloadControllerTest`, `JwtServiceTest`,
  `JwtAuthenticationFilterTest`, `GlobalExceptionHandlerTest`

### 2. `main-service` (built on top of your existing project)
- **`pom.xml`**: added `eureka-client`, `openfeign`, `circuitbreaker-resilience4j`
- **`RESTTaskApplication.java`**: added `@EnableDiscoveryClient`, `@EnableFeignClients`
- **`client/TrainerWorkloadClient.java`**: Feign interface, calls `trainer-workload-service` via Eureka
- **`client/TrainerWorkloadClientFallbackFactory.java`**: circuit breaker fallback — if the
  workload service is down, the main request still succeeds; the failure is only logged
- **`config/FeignClientConfig.java`**: attaches an `Authorization` (JWT) header and an
  `X-Transaction-Id` header to every downstream call
- **`security/JwtService.java`**: added a `generateServiceToken()` method (for calls made
  without an end-user request context)
- **`service/impl/TrainingServiceImpl.java`**:
    - `addTraining()` now sends an `ADD` event to the workload service after saving a training
    - New `deleteTraining(Long id)` method — sends a `DELETE` event to the workload service
- **`controller/TrainingController.java`**: added a `DELETE /api/trainings/{trainingId}` endpoint
- **`service/impl/TraineeServiceImpl.java`**: `deleteProfile()` now sends a `DELETE` event to the
  workload service for every training belonging to the trainee being removed (task requirement:
  "the report microservice must be invoked when a trainee is deleted")
- **`application.properties`**: added Eureka client, Resilience4j circuit breaker config, and a
  real Feign-level `connect-timeout` / `read-timeout` for the workload client (Resilience4j's
  `TimeLimiter` only applies to async/`CompletableFuture` return types, so it has no effect on a
  synchronous, void Feign method — the Feign client timeout is what actually enforces it)
- **`application-test.properties`**: `eureka.client.enabled=false` so tests don't try to reach
  a discovery server
- Existing tests (`TrainingServiceImplTest`, `TraineeServiceImplTest`) updated with a mocked
  `TrainerWorkloadClient`

## Things to keep in mind

- The `jwt.secret` value must be **identical** across both services — in
  `trainer-workload-service/application.yml` it's already set to match the value in your
  `application-local.properties`.
- `Trainer.specialization` is still used to resolve `TrainingType` — this is unchanged legacy code.
- Circuit breaker settings (`resilience4j.circuitbreaker.instances.trainer-workload-service.*`)
  live in `main-service/application.properties`.
- No `mvn`/`mvnw` in `trainer-workload-service` or `eureka-server`? Run tests directly from
  IntelliJ (right-click the `test` folder → Run 'All Tests'), or install Maven with
  `brew install maven` and run `mvn test` in each module.