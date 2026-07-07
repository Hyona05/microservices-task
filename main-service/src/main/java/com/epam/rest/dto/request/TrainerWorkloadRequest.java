package com.epam.rest.dto.request;

import java.time.LocalDate;

/**
 * Contract sent to the Trainer Workload microservice every time
 * a training session is added to or removed from the system.
 * Field order/names must match TrainerWorkloadRequest on the receiving side.
 */
public record TrainerWorkloadRequest(
        String trainerUsername,
        String trainerFirstName,
        String trainerLastName,
        Boolean isActive,
        LocalDate trainingDate,
        Integer trainingDuration,
        ActionType actionType
) {}
