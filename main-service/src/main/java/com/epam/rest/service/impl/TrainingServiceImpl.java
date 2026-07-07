package com.epam.rest.service.impl;

import com.epam.rest.client.TrainerWorkloadClient;
import com.epam.rest.dto.request.ActionType;
import com.epam.rest.dto.request.AddTrainingRequest;
import com.epam.rest.dto.request.TrainerWorkloadRequest;
import com.epam.rest.dto.response.TrainingTypeResponse;
import com.epam.rest.entity.*;
import com.epam.rest.exception.NotFoundException;
import com.epam.rest.repository.*;
import com.epam.rest.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final TrainerWorkloadClient trainerWorkloadClient;

    @Override
    @Transactional
    public void addTraining(AddTrainingRequest req) {
        Trainee trainee = traineeRepository.findByUserUsername(req.traineeUsername())
                .orElseThrow(() -> new NotFoundException("Trainee not found: " + req.traineeUsername()));

        Trainer trainer = trainerRepository.findByUserUsername(req.trainerUsername())
                .orElseThrow(() -> new NotFoundException("Trainer not found: " + req.trainerUsername()));

        TrainingType type = trainingTypeRepository
                .findByTrainingTypeName(trainer.getSpecialization())
                .orElseThrow(() -> new NotFoundException("Training type not found"));

        Training training = Training.builder()
                .trainee(trainee)
                .trainer(trainer)
                .trainingName(req.trainingName())
                .trainingDate(req.trainingDate())
                .trainingDuration(req.trainingDuration())
                .trainingType(type)
                .build();

        trainingRepository.save(training);
        log.info("Training added: {} on {} ({} min)", req.trainingName(),
                req.trainingDate(), req.trainingDuration());

        notifyWorkloadService(trainer, training, ActionType.ADD);
    }

    @Override
    @Transactional
    public void deleteTraining(Long trainingId) {
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new NotFoundException("Training not found: " + trainingId));

        Trainer trainer = training.getTrainer();
        trainingRepository.delete(training);
        log.info("Training deleted: id={} ({} on {})", trainingId,
                training.getTrainingName(), training.getTrainingDate());

        notifyWorkloadService(trainer, training, ActionType.DELETE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingTypeResponse> getTrainingTypes() {
        return trainingTypeRepository.findAll().stream()
                .map(t -> new TrainingTypeResponse(t.getId(), t.getTrainingTypeName()))
                .toList();
    }

    /**
     * Calls the Trainer Workload microservice (through the circuit breaker
     * protected Feign client) every time a training is added or removed.
     * Failures here never roll back the main transaction - see
     * TrainerWorkloadClientFallbackFactory.
     */
    private void notifyWorkloadService(Trainer trainer, Training training, ActionType actionType) {
        TrainerWorkloadRequest workloadRequest = new TrainerWorkloadRequest(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getUser().getIsActive(),
                training.getTrainingDate(),
                training.getTrainingDuration(),
                actionType
        );
        trainerWorkloadClient.processWorkload(workloadRequest);
    }
}
