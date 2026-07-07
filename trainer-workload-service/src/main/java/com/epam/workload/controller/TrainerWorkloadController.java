package com.epam.workload.controller;

import com.epam.workload.dto.request.TrainerWorkloadRequest;
import com.epam.workload.dto.response.TrainerWorkloadResponse;
import com.epam.workload.service.TrainerWorkloadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/trainer-workloads")
@RequiredArgsConstructor
@Tag(name = "Trainer Workload", description = "Trainer monthly workload accounting")
public class TrainerWorkloadController {

    private final TrainerWorkloadService trainerWorkloadService;

    @Operation(summary = "Accept a trainer workload change (ADD/DELETE) from the main service")
    @PostMapping
    public ResponseEntity<Void> processWorkload(@Valid @RequestBody TrainerWorkloadRequest request) {
        trainerWorkloadService.processWorkload(request);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get a trainer's monthly training duration summary")
    @GetMapping("/{username}")
    public ResponseEntity<TrainerWorkloadResponse> getWorkload(@PathVariable String username) {
        return ResponseEntity.ok(trainerWorkloadService.getWorkload(username));
    }
}
