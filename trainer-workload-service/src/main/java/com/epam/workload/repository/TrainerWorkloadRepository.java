package com.epam.workload.repository;

import com.epam.workload.model.TrainerWorkload;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory "database" for trainer workload data.
 * Backed by a ConcurrentHashMap as required by the task
 * (no external/persistent DB is used for this microservice).
 */
@Repository
public class TrainerWorkloadRepository {

    private final Map<String, TrainerWorkload> storage = new ConcurrentHashMap<>();

    public Optional<TrainerWorkload> findByUsername(String username) {
        return Optional.ofNullable(storage.get(username));
    }

    public TrainerWorkload findOrCreate(String username) {
        return storage.computeIfAbsent(username, u -> {
            TrainerWorkload w = new TrainerWorkload();
            w.setUsername(u);
            return w;
        });
    }

    public void save(TrainerWorkload workload) {
        storage.put(workload.getUsername(), workload);
    }
}
