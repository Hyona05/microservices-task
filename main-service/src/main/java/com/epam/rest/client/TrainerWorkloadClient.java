package com.epam.rest.client;

import com.epam.rest.config.FeignClientConfig;
import com.epam.rest.dto.request.TrainerWorkloadRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * "trainer-workload-service" is the spring.application.name registered
 * in Eureka by the secondary microservice - no hardcoded host/port needed.
 */
@FeignClient(
        name = "trainer-workload-service",
        configuration = FeignClientConfig.class,
        fallbackFactory = TrainerWorkloadClientFallbackFactory.class
)
public interface TrainerWorkloadClient {

    @PostMapping("/api/v1/trainer-workloads")
    void processWorkload(@RequestBody TrainerWorkloadRequest request);
}
