package com.epam.workload.dto.response;

public record MonthSummaryResponse(
        int month,
        int trainingsSummaryDuration
) {}
