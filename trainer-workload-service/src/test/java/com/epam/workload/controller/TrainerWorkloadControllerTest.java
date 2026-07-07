package com.epam.workload.controller;

import com.epam.workload.dto.request.ActionType;
import com.epam.workload.dto.request.TrainerWorkloadRequest;
import com.epam.workload.dto.response.MonthSummaryResponse;
import com.epam.workload.dto.response.TrainerWorkloadResponse;
import com.epam.workload.dto.response.YearSummaryResponse;
import com.epam.workload.exception.NotFoundException;
import com.epam.workload.security.JwtService;
import com.epam.workload.service.TrainerWorkloadService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TrainerWorkloadController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("TrainerWorkloadController MockMvc tests")
class TrainerWorkloadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TrainerWorkloadService trainerWorkloadService;

    // JwtAuthenticationFilter is a Filter bean, so @WebMvcTest still instantiates
    // it even with addFilters=false (that flag only skips wiring it into the
    // MockMvc request chain, not its bean creation). Its constructor requires
    // JwtService, so it must be mocked here or context loading fails.
    @MockitoBean
    private JwtService jwtService;

    @Test
    @DisplayName("POST /api/v1/trainer-workloads: valid request returns 200 OK")
    void processWorkload_validRequest_returnsOk() throws Exception {
        TrainerWorkloadRequest request = new TrainerWorkloadRequest(
                "john.smith", "John", "Smith", true,
                LocalDate.of(2026, 6, 15), 60, ActionType.ADD);

        mockMvc.perform(post("/api/v1/trainer-workloads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(trainerWorkloadService).processWorkload(any(TrainerWorkloadRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/trainer-workloads: missing required field returns 400")
    void processWorkload_missingField_returnsBadRequest() throws Exception {
        String invalidJson = """
                {
                  "trainerUsername": "",
                  "trainerFirstName": "John",
                  "trainerLastName": "Smith",
                  "isActive": true,
                  "trainingDate": "2026-06-15",
                  "trainingDuration": 60,
                  "actionType": "ADD"
                }
                """;

        mockMvc.perform(post("/api/v1/trainer-workloads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/trainer-workloads/{username}: returns the workload summary")
    void getWorkload_found_returnsSummary() throws Exception {
        TrainerWorkloadResponse response = new TrainerWorkloadResponse(
                "john.smith", "John", "Smith", true,
                List.of(new YearSummaryResponse(2026, List.of(new MonthSummaryResponse(6, 60)))));

        given(trainerWorkloadService.getWorkload("john.smith")).willReturn(response);

        mockMvc.perform(get("/api/v1/trainer-workloads/{username}", "john.smith"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainerUsername").value("john.smith"))
                .andExpect(jsonPath("$.years[0].year").value(2026))
                .andExpect(jsonPath("$.years[0].months[0].trainingsSummaryDuration").value(60));
    }

    @Test
    @DisplayName("GET /api/v1/trainer-workloads/{username}: unknown trainer returns 404")
    void getWorkload_notFound_returns404() throws Exception {
        given(trainerWorkloadService.getWorkload("ghost"))
                .willThrow(new NotFoundException("No workload data found for trainer: ghost"));

        mockMvc.perform(get("/api/v1/trainer-workloads/{username}", "ghost"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No workload data found for trainer: ghost"));
    }
}