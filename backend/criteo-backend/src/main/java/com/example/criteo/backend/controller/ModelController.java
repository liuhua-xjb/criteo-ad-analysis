package com.example.criteo.backend.controller;

import com.example.criteo.backend.dto.ApiResponse;
import com.example.criteo.backend.dto.ModelMetricsDto;
import com.example.criteo.backend.dto.ModelPredictionDto;
import com.example.criteo.backend.service.ModelService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/model")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping("/metrics")
    public ApiResponse<ModelMetricsDto> metrics() {
        return ApiResponse.success(modelService.getMetrics());
    }

    @GetMapping("/predictions")
    public ApiResponse<List<ModelPredictionDto>> predictions() {
        return ApiResponse.success(modelService.getPredictions());
    }
}
