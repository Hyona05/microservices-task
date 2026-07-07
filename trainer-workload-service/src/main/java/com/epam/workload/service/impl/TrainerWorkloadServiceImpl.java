package com.epam.workload.service.impl;

import com.epam.workload.dto.request.ActionType;
import com.epam.workload.dto.request.TrainerWorkloadRequest;
import com.epam.workload.dto.response.MonthSummaryResponse;
import com.epam.workload.dto.response.TrainerWorkloadResponse;
import com.epam.workload.dto.response.YearSummaryResponse;
import com.epam.workload.exception.NotFoundException;
import com.epam.workload.model.TrainerWorkload;
import com.epam.workload.repository.TrainerWorkloadRepository;
import com.epam.workload.service.TrainerWorkloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadServiceImpl implements TrainerWorkloadService {

    private final TrainerWorkloadRepository repository;

    @Override
    public void processWorkload(TrainerWorkloadRequest request) {
        TrainerWorkload workload = repository.findOrCreate(request.trainerUsername());

        workload.setFirstName(request.trainerFirstName());
        workload.setLastName(request.trainerLastName());
        workload.setIsActive(request.isActive());

        if (request.actionType() == ActionType.ADD) {
            workload.applyAdd(request.trainingDate(), request.trainingDuration());
            log.info("Workload ADD applied for trainer '{}': +{} min on {}",
                    request.trainerUsername(), request.trainingDuration(), request.trainingDate());
        } else if (request.actionType() == ActionType.DELETE) {
            workload.applyDelete(request.trainingDate(), request.trainingDuration());
            log.info("Workload DELETE applied for trainer '{}': -{} min on {}",
                    request.trainerUsername(), request.trainingDuration(), request.trainingDate());
        }

        repository.save(workload);
    }

    @Override
    public TrainerWorkloadResponse getWorkload(String username) {
        TrainerWorkload workload = repository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("No workload data found for trainer: " + username));

        List<YearSummaryResponse> years = workload.getYears().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(yearEntry -> new YearSummaryResponse(
                        yearEntry.getKey(),
                        yearEntry.getValue().entrySet().stream()
                                .sorted(Map.Entry.comparingByKey())
                                .map(monthEntry -> new MonthSummaryResponse(monthEntry.getKey(), monthEntry.getValue()))
                                .toList()
                ))
                .toList();

        return new TrainerWorkloadResponse(
                workload.getUsername(),
                workload.getFirstName(),
                workload.getLastName(),
                workload.getIsActive(),
                years
        );
    }
}
