package org.example.service;

import org.example.analyze.AnalyzeCaseRequest;
import org.example.analyze.CaseAnalysisResponse;
import org.example.analyze.CaseAnalyticsGrpc;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class CaseAnalyticsServiceImpl extends CaseAnalyticsGrpc.CaseAnalyticsImplBase {
    private static final Logger log = LoggerFactory.getLogger(CaseAnalyticsServiceImpl.class);

    @Override
    public void analyzeCase(AnalyzeCaseRequest request, StreamObserver<CaseAnalysisResponse> responseObserver) {
        log.info("gRPC запрос: анализ дела id={} \"{}\" (приоритет={}, статус={})",
                request.getCaseId(), request.getTitle(), request.getPriority(), request.getStatus());

        try {
            int estimatedWorkloadMinutes = estimateWorkloadMinutes(request);
            String difficultyLevel = classifyDifficulty(request, estimatedWorkloadMinutes);
            double readinessScore = calculateReadinessScore(request, estimatedWorkloadMinutes);

            CaseAnalysisResponse response = CaseAnalysisResponse.newBuilder()
                    .setCaseId(request.getCaseId())
                    .setEstimatedWorkloadMinutes(estimatedWorkloadMinutes)
                    .setDifficultyLevel(difficultyLevel)
                    .setReadinessScore(readinessScore)
                    .build();

            log.info("gRPC ответ: дело id={}, готовность={}",
                    response.getCaseId(), readinessScore);

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception ex) {
            log.error("Ошибка анализа дела id={}", request.getCaseId(), ex);
        }
    }

    private int estimateWorkloadMinutes(AnalyzeCaseRequest request) {
        int priorityFactor = Math.max(request.getPriority(), 1) * 35;
        int descriptionFactor = request.getDescription() == null ? 0 : Math.min(request.getDescription().length() * 2, 140);
        int statusFactor = switch (normalize(request.getStatus())) {
            case "in_progress" -> 30;
            case "new" -> 15;
            case "closed" -> 0;
            default -> 10;
        };
        int deadlineFactor = calculateDeadlineFactor(request.getDeadline());
        return 45 + priorityFactor + descriptionFactor + statusFactor + deadlineFactor;
    }

    private String classifyDifficulty(AnalyzeCaseRequest request, int estimatedWorkloadMinutes) {
        int priority = request.getPriority();
        int descriptionLength = request.getDescription() == null ? 0 : request.getDescription().length();

        if (estimatedWorkloadMinutes >= 220 || priority >= 5 || descriptionLength > 180) {
            return "HARD";
        }
        if (estimatedWorkloadMinutes >= 140 || priority >= 3) {
            return "MEDIUM";
        }
        return "EASY";
    }

    private double calculateReadinessScore(AnalyzeCaseRequest request, int estimatedWorkloadMinutes) {
        double score = estimatedWorkloadMinutes / 3.0;
        score += switch (normalize(request.getStatus())) {
            case "in_progress" -> 20.0;
            case "new" -> 12.0;
            case "closed" -> 0.0;
            default -> 6.0;
        };
        score += deadlineUrgencyBonus(request.getDeadline());
        return Math.round(score * 100.0) / 100.0;
    }

    private int calculateDeadlineFactor(String deadline) {
        if (deadline == null || deadline.isBlank()) return 0;
        LocalDate targetDate = LocalDate.parse(deadline);
        long daysToDeadline = ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
        if (daysToDeadline <= 7) return 45;
        if (daysToDeadline <= 30) return 25;
        return 10;
    }

    private double deadlineUrgencyBonus(String deadline) {
        if (deadline == null || deadline.isBlank()) return 5.0;
        LocalDate targetDate = LocalDate.parse(deadline);
        long daysToDeadline = ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
        if (daysToDeadline <= 7) return 35.0;
        if (daysToDeadline <= 30) return 18.0;
        return 8.0;
    }

    private String normalize(String status) {
        return status == null ? "" : status.trim().toLowerCase();
    }
}
