package com.epam.workload.service;

import com.epam.workload.dto.request.TrainerWorkloadRequest;
import com.epam.workload.dto.response.TrainerWorkloadResponse;

public interface TrainerWorkloadService {

    void processWorkload(TrainerWorkloadRequest request);

    TrainerWorkloadResponse getWorkload(String username);
}
