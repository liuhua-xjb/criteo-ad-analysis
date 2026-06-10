package com.example.criteo.backend.service;

import com.example.criteo.backend.dto.ModelMetricsDto;
import com.example.criteo.backend.dto.ModelPredictionDto;
import com.example.criteo.backend.model.ModelMetricsDocument;
import com.example.criteo.backend.model.ModelPredictionDocument;
import com.example.criteo.backend.repository.ModelMetricsRepository;
import com.example.criteo.backend.repository.ModelPredictionRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ModelService {

    private final ModelMetricsRepository modelMetricsRepository;
    private final ModelPredictionRepository modelPredictionRepository;

    public ModelService(ModelMetricsRepository modelMetricsRepository, ModelPredictionRepository modelPredictionRepository) {
        this.modelMetricsRepository = modelMetricsRepository;
        this.modelPredictionRepository = modelPredictionRepository;
    }

    public ModelMetricsDto getMetrics() {
        try {
            ModelMetricsDocument document = modelMetricsRepository.findFirstByOrderByGeneratedAtDesc();
            if (document != null) {
                return toMetricsDto(document, false);
            }
        } catch (Exception ignored) {
        }
        return mockMetrics();
    }

    public List<ModelPredictionDto> getPredictions() {
        try {
            List<ModelPredictionDocument> documents = modelPredictionRepository.findAllByOrderBySampleIdAsc();
            if (documents != null && !documents.isEmpty()) {
                List<ModelPredictionDto> result = new ArrayList<ModelPredictionDto>();
                for (ModelPredictionDocument document : documents) {
                    result.add(toPredictionDto(document, false));
                }
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockPredictions();
    }

    private ModelMetricsDto toMetricsDto(ModelMetricsDocument document, boolean mock) {
        ModelMetricsDto dto = new ModelMetricsDto();
        dto.setAlgorithm(document.getAlgorithm());
        dto.setAccuracy(value(document.getAccuracy()));
        dto.setAuc(value(document.getAuc()));
        dto.setPrecision(value(document.getPrecision()));
        dto.setRecall(value(document.getRecall()));
        dto.setF1(value(document.getF1()));
        dto.setTrainCount(value(document.getTrainCount()));
        dto.setTestCount(value(document.getTestCount()));
        dto.setMaxRows(value(document.getMaxRows()));
        dto.setFeatureColumns(document.getFeatureColumns());
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private ModelPredictionDto toPredictionDto(ModelPredictionDocument document, boolean mock) {
        ModelPredictionDto dto = new ModelPredictionDto();
        dto.setSampleId(value(document.getSampleId()));
        dto.setLabel(value(document.getLabel()));
        dto.setPrediction(value(document.getPrediction()));
        dto.setProbability(value(document.getProbability()));
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private ModelMetricsDto mockMetrics() {
        ModelMetricsDto dto = new ModelMetricsDto();
        dto.setAlgorithm("Logistic Regression");
        dto.setAccuracy(0.742);
        dto.setAuc(0.781);
        dto.setPrecision(0.654);
        dto.setRecall(0.516);
        dto.setF1(0.577);
        dto.setTrainCount(160000);
        dto.setTestCount(40000);
        dto.setMaxRows(200000);
        dto.setFeatureColumns("I1-I13,C1-C5");
        dto.setGeneratedAt(Instant.now().toString());
        dto.setMock(true);
        return dto;
    }

    private List<ModelPredictionDto> mockPredictions() {
        List<ModelPredictionDto> result = new ArrayList<ModelPredictionDto>();
        for (int i = 1; i <= 20; i++) {
            double label = i % 4 == 0 ? 1.0 : 0.0;
            double probability = 0.08 + (i % 9) * 0.095;
            double prediction = probability >= 0.5 ? 1.0 : 0.0;
            ModelPredictionDto dto = new ModelPredictionDto();
            dto.setSampleId(i);
            dto.setLabel(label);
            dto.setPrediction(prediction);
            dto.setProbability(probability);
            dto.setGeneratedAt(Instant.now().toString());
            dto.setMock(true);
            result.add(dto);
        }
        return result;
    }

    private int value(Integer value) {
        return value == null ? 0 : value;
    }

    private long value(Long value) {
        return value == null ? 0L : value;
    }

    private double value(Double value) {
        return value == null ? 0.0 : value;
    }
}
