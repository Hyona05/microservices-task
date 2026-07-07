package com.epam.rest.client;

import com.epam.rest.dto.request.TrainerWorkloadRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Circuit breaker fallback: if trainer-workload-service is down or the
 * circuit is open, the main service must keep working (training is still
 * saved in its own DB) - the workload sync is only logged as failed,
 * never allowed to break the caller's request.
 */
@Slf4j
@Component
public class TrainerWorkloadClientFallbackFactory implements FallbackFactory<TrainerWorkloadClient> {

    @Override
    public TrainerWorkloadClient create(Throwable cause) {
        return request -> log.error(
                "[{}] trainer-workload-service unavailable, workload NOT synced for trainer '{}' ({}): {}",
                MDC.get("transactionId"), request.trainerUsername(), request.actionType(), cause.getMessage()
        );
    }
}
