package com.example.criteo.backend.controller;

import com.example.criteo.backend.dto.ApiResponse;
import com.example.criteo.backend.dto.CategoricalFeatureTopValueDto;
import com.example.criteo.backend.dto.NumericFeatureBinDto;
import com.example.criteo.backend.service.FeatureCtrService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FeatureCtrController {

    private final FeatureCtrService featureCtrService;

    public FeatureCtrController(FeatureCtrService featureCtrService) {
        this.featureCtrService = featureCtrService;
    }

    @GetMapping("/numeric-features/{feature}/bins")
    public ApiResponse<List<NumericFeatureBinDto>> numericBins(@PathVariable String feature) {
        return ApiResponse.success(featureCtrService.getNumericBins(feature));
    }

    @GetMapping("/categorical-features/{feature}/top-values")
    public ApiResponse<List<CategoricalFeatureTopValueDto>> categoricalTopValues(@PathVariable String feature) {
        return ApiResponse.success(featureCtrService.getCategoryTopValues(feature));
    }
}
