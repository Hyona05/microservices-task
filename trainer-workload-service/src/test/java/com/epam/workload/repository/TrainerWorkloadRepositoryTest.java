package com.epam.workload.repository;

import com.epam.workload.model.TrainerWorkload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TrainerWorkloadRepository (in-memory DB) unit tests")
class TrainerWorkloadRepositoryTest {

    private TrainerWorkloadRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TrainerWorkloadRepository();
    }

    @Test
    @DisplayName("findByUsername: returns empty when nothing was stored")
    void findByUsername_notFound_returnsEmpty() {
        assertThat(repository.findByUsername("nobody")).isEmpty();
    }

    @Test
    @DisplayName("findOrCreate: creates a new record on first call")
    void findOrCreate_createsNewRecord() {
        TrainerWorkload workload = repository.findOrCreate("john.smith");

        assertThat(workload).isNotNull();
        assertThat(workload.getUsername()).isEqualTo("john.smith");
    }

    @Test
    @DisplayName("findOrCreate: returns the same instance on subsequent calls")
    void findOrCreate_returnsSameInstance() {
        TrainerWorkload first = repository.findOrCreate("john.smith");
        first.setFirstName("John");

        TrainerWorkload second = repository.findOrCreate("john.smith");

        assertThat(second).isSameAs(first);
        assertThat(second.getFirstName()).isEqualTo("John");
    }

    @Test
    @DisplayName("save + findByUsername: round-trips the stored record")
    void save_thenFindByUsername_returnsIt() {
        TrainerWorkload workload = new TrainerWorkload();
        workload.setUsername("jane.doe");
        workload.setFirstName("Jane");

        repository.save(workload);

        assertThat(repository.findByUsername("jane.doe"))
                .isPresent()
                .get()
                .extracting(TrainerWorkload::getFirstName)
                .isEqualTo("Jane");
    }
}
