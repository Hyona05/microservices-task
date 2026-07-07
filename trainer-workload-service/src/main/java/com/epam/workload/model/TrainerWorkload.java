package com.epam.workload.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory representation of a single trainer's workload.
 * years -> (month -> total training minutes for that month)
 * Access to the nested maps is synchronized on the enclosing instance
 * to keep ADD/DELETE operations for the same trainer consistent.
 */
@Getter
@Setter
public class TrainerWorkload {

    private String username;
    private String firstName;
    private String lastName;
    private Boolean isActive;

    private final Map<Integer, Map<Integer, Integer>> years = new ConcurrentHashMap<>();

    public synchronized void applyAdd(LocalDate date, int duration) {
        Map<Integer, Integer> months = years.computeIfAbsent(date.getYear(), y -> new TreeMap<>());
        months.merge(date.getMonthValue(), duration, Integer::sum);
    }

    public synchronized void applyDelete(LocalDate date, int duration) {
        Map<Integer, Integer> months = years.get(date.getYear());
        if (months == null) {
            return;
        }
        months.merge(date.getMonthValue(), -duration, Integer::sum);
        if (months.get(date.getMonthValue()) <= 0) {
            months.remove(date.getMonthValue());
        }
        if (months.isEmpty()) {
            years.remove(date.getYear());
        }
    }
}
