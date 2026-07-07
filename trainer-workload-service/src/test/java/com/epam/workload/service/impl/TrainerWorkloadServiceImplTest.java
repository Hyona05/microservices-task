package com.epam.workload.service.impl;

import com.epam.workload.dto.request.ActionType;
import com.epam.workload.dto.request.TrainerWorkloadRequest;
import com.epam.workload.dto.response.TrainerWorkloadResponse;
import com.epam.workload.exception.NotFoundException;
import com.epam.workload.model.TrainerWorkload;
import com.epam.workload.repository.TrainerWorkloadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("TrainerWorkloadServiceImpl unit tests")
class TrainerWorkloadServiceImplTest {

    @Mock
    private TrainerWorkloadRepository repository;

    @InjectMocks
    private TrainerWorkloadServiceImpl service;

    private TrainerWorkload existingWorkload;

    @BeforeEach
    void setUp() {
        existingWorkload = new TrainerWorkload();
        existingWorkload.setUsername("john.smith");
    }

    @Test
    @DisplayName("processWorkload: ADD creates a new record and persists it")
    void processWorkload_add_createsAndSaves() {
        given(repository.findOrCreate("john.smith")).willReturn(existingWorkload);

        TrainerWorkloadRequest request = new TrainerWorkloadRequest(
                "john.smith", "John", "Smith", true,
                LocalDate.of(2026, 6, 15), 60, ActionType.ADD);

        service.processWorkload(request);

        assertThat(existingWorkload.getFirstName()).isEqualTo("John");
        assertThat(existingWorkload.getLastName()).isEqualTo("Smith");
        assertThat(existingWorkload.getIsActive()).isTrue();
        assertThat(existingWorkload.getYears().get(2026)).containsEntry(6, 60);
        verify(repository).save(existingWorkload);
    }

    @Test
    @DisplayName("processWorkload: ADD twice accumulates duration for the same month")
    void processWorkload_addTwice_accumulates() {
        given(repository.findOrCreate("john.smith")).willReturn(existingWorkload);

        TrainerWorkloadRequest request = new TrainerWorkloadRequest(
                "john.smith", "John", "Smith", true,
                LocalDate.of(2026, 6, 15), 60, ActionType.ADD);

        service.processWorkload(request);
        service.processWorkload(request);

        assertThat(existingWorkload.getYears().get(2026)).containsEntry(6, 120);
    }

    @Test
    @DisplayName("processWorkload: DELETE reduces the previously added duration")
    void processWorkload_delete_reducesDuration() {
        existingWorkload.applyAdd(LocalDate.of(2026, 6, 15), 90);
        given(repository.findOrCreate("john.smith")).willReturn(existingWorkload);

        TrainerWorkloadRequest request = new TrainerWorkloadRequest(
                "john.smith", "John", "Smith", true,
                LocalDate.of(2026, 6, 15), 30, ActionType.DELETE);

        service.processWorkload(request);

        assertThat(existingWorkload.getYears().get(2026)).containsEntry(6, 60);
        verify(repository).save(existingWorkload);
    }

    @Test
    @DisplayName("getWorkload: returns a mapped response sorted by year/month")
    void getWorkload_returnsSummary() {
        existingWorkload.setFirstName("John");
        existingWorkload.setLastName("Smith");
        existingWorkload.setIsActive(true);
        existingWorkload.applyAdd(LocalDate.of(2026, 3, 1), 60);
        existingWorkload.applyAdd(LocalDate.of(2026, 1, 1), 45);
        existingWorkload.applyAdd(LocalDate.of(2025, 12, 1), 30);

        given(repository.findByUsername("john.smith")).willReturn(Optional.of(existingWorkload));

        TrainerWorkloadResponse response = service.getWorkload("john.smith");

        assertThat(response.trainerUsername()).isEqualTo("john.smith");
        assertThat(response.years()).hasSize(2);
        assertThat(response.years().get(0).year()).isEqualTo(2025);
        assertThat(response.years().get(1).year()).isEqualTo(2026);
        assertThat(response.years().get(1).months()).hasSize(2);
        assertThat(response.years().get(1).months().get(0).month()).isEqualTo(1);
    }

    @Test
    @DisplayName("getWorkload: throws NotFoundException when the trainer is unknown")
    void getWorkload_unknownTrainer_throwsNotFound() {
        given(repository.findByUsername("ghost")).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.getWorkload("ghost"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("ghost");
    }
}
