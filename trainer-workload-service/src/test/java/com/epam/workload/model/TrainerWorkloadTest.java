package com.epam.workload.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TrainerWorkload model unit tests")
class TrainerWorkloadTest {

    @Test
    @DisplayName("applyAdd: accumulates duration for the same month")
    void applyAdd_accumulatesWithinSameMonth() {
        TrainerWorkload workload = new TrainerWorkload();
        LocalDate date = LocalDate.of(2026, 6, 10);

        workload.applyAdd(date, 60);
        workload.applyAdd(date, 30);

        assertThat(workload.getYears()).containsKey(2026);
        assertThat(workload.getYears().get(2026)).containsEntry(6, 90);
    }

    @Test
    @DisplayName("applyAdd: keeps separate totals for different months/years")
    void applyAdd_separatesByMonthAndYear() {
        TrainerWorkload workload = new TrainerWorkload();

        workload.applyAdd(LocalDate.of(2026, 1, 5), 60);
        workload.applyAdd(LocalDate.of(2026, 2, 5), 45);
        workload.applyAdd(LocalDate.of(2027, 1, 5), 20);

        assertThat(workload.getYears()).containsKeys(2026, 2027);
        assertThat(workload.getYears().get(2026)).containsEntry(1, 60).containsEntry(2, 45);
        assertThat(workload.getYears().get(2027)).containsEntry(1, 20);
    }

    @Test
    @DisplayName("applyDelete: reduces duration for the given month")
    void applyDelete_reducesDuration() {
        TrainerWorkload workload = new TrainerWorkload();
        LocalDate date = LocalDate.of(2026, 6, 10);

        workload.applyAdd(date, 90);
        workload.applyDelete(date, 30);

        assertThat(workload.getYears().get(2026)).containsEntry(6, 60);
    }

    @Test
    @DisplayName("applyDelete: removes the month entry once duration reaches zero")
    void applyDelete_removesMonthWhenEmpty() {
        TrainerWorkload workload = new TrainerWorkload();
        LocalDate date = LocalDate.of(2026, 6, 10);

        workload.applyAdd(date, 60);
        workload.applyDelete(date, 60);

        assertThat(workload.getYears()).doesNotContainKey(2026);
    }

    @Test
    @DisplayName("applyDelete: removes the year entry once it has no months left")
    void applyDelete_removesYearWhenAllMonthsEmpty() {
        TrainerWorkload workload = new TrainerWorkload();
        LocalDate date = LocalDate.of(2026, 3, 1);

        workload.applyAdd(date, 45);
        workload.applyDelete(date, 45);

        assertThat(workload.getYears()).isEmpty();
    }

    @Test
    @DisplayName("applyDelete: is a no-op when there is no data for that year")
    void applyDelete_noDataForYear_doesNothing() {
        TrainerWorkload workload = new TrainerWorkload();

        workload.applyDelete(LocalDate.of(2030, 1, 1), 30);

        assertThat(workload.getYears()).isEmpty();
    }
}
