package com.example.criteo.backend.service;

import com.example.criteo.backend.dto.CategoricalFeatureTopValueDto;
import com.example.criteo.backend.dto.NumericFeatureBinDto;
import com.example.criteo.backend.model.CategoricalFeatureTopValueDocument;
import com.example.criteo.backend.model.NumericFeatureBinDocument;
import com.example.criteo.backend.repository.CategoricalFeatureTopValueRepository;
import com.example.criteo.backend.repository.NumericFeatureBinRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FeatureCtrService {

    private final NumericFeatureBinRepository numericFeatureBinRepository;
    private final CategoricalFeatureTopValueRepository categoricalFeatureTopValueRepository;

    public FeatureCtrService(
            NumericFeatureBinRepository numericFeatureBinRepository,
            CategoricalFeatureTopValueRepository categoricalFeatureTopValueRepository
    ) {
        this.numericFeatureBinRepository = numericFeatureBinRepository;
        this.categoricalFeatureTopValueRepository = categoricalFeatureTopValueRepository;
    }

    public List<NumericFeatureBinDto> getNumericBins(String feature) {
        String normalized = normalizeFeature(feature);
        try {
            List<NumericFeatureBinDocument> documents = numericFeatureBinRepository.findByFeatureOrderByBinOrderAsc(normalized);
            if (documents != null && !documents.isEmpty()) {
                List<NumericFeatureBinDto> result = new ArrayList<NumericFeatureBinDto>();
                for (NumericFeatureBinDocument document : documents) {
                    result.add(toNumericDto(document, false));
                }
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockNumericBins(normalized);
    }

    public List<CategoricalFeatureTopValueDto> getCategoryTopValues(String feature) {
        String normalized = normalizeFeature(feature);
        try {
            List<CategoricalFeatureTopValueDocument> documents = categoricalFeatureTopValueRepository.findByFeatureOrderByImpressionsDesc(normalized);
            if (documents != null && !documents.isEmpty()) {
                List<CategoricalFeatureTopValueDto> result = new ArrayList<CategoricalFeatureTopValueDto>();
                for (CategoricalFeatureTopValueDocument document : documents) {
                    result.add(toCategoryDto(document, false));
                }
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockCategoryTopValues(normalized);
    }

    private NumericFeatureBinDto toNumericDto(NumericFeatureBinDocument document, boolean mock) {
        NumericFeatureBinDto dto = new NumericFeatureBinDto();
        dto.setFeature(document.getFeature());
        dto.setBinLabel(document.getBinLabel());
        dto.setBinOrder(value(document.getBinOrder()));
        dto.setImpressions(value(document.getImpressions()));
        dto.setClicks(value(document.getClicks()));
        dto.setCtr(value(document.getCtr()));
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private CategoricalFeatureTopValueDto toCategoryDto(CategoricalFeatureTopValueDocument document, boolean mock) {
        CategoricalFeatureTopValueDto dto = new CategoricalFeatureTopValueDto();
        dto.setFeature(document.getFeature());
        dto.setFeatureValue(document.getFeatureValue());
        dto.setImpressions(value(document.getImpressions()));
        dto.setClicks(value(document.getClicks()));
        dto.setCtr(value(document.getCtr()));
        dto.setType(document.getType());
        dto.setExposureThreshold(value(document.getExposureThreshold()));
        dto.setCtrThreshold(value(document.getCtrThreshold()));
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private List<NumericFeatureBinDto> mockNumericBins(String feature) {
        String[] labels = new String[]{"missing", "0", "1-5", "6-20", "21-100", "100+"};
        long[] impressions = new long[]{18000, 23000, 26000, 19000, 10000, 4000};
        double[] ctrs = new double[]{0.19, 0.21, 0.27, 0.31, 0.25, 0.18};
        List<NumericFeatureBinDto> result = new ArrayList<NumericFeatureBinDto>();
        for (int i = 0; i < labels.length; i++) {
            NumericFeatureBinDto dto = new NumericFeatureBinDto();
            dto.setFeature(feature);
            dto.setBinLabel(labels[i]);
            dto.setBinOrder(i);
            dto.setImpressions(impressions[i]);
            dto.setClicks(Math.round(impressions[i] * ctrs[i]));
            dto.setCtr(ctrs[i]);
            dto.setGeneratedAt(Instant.now().toString());
            dto.setMock(true);
            result.add(dto);
        }
        return result;
    }

    private List<CategoricalFeatureTopValueDto> mockCategoryTopValues(String feature) {
        String[] types = new String[]{"热门优质型", "曝光浪费型", "潜力增长型", "冷门低效型"};
        List<CategoricalFeatureTopValueDto> result = new ArrayList<CategoricalFeatureTopValueDto>();
        for (int i = 1; i <= 20; i++) {
            long impressions = 52000L - i * 1900L;
            double ctr = 0.14 + (i % 7) * 0.035;
            CategoricalFeatureTopValueDto dto = new CategoricalFeatureTopValueDto();
            dto.setFeature(feature);
            dto.setFeatureValue("hash_" + feature + "_" + i);
            dto.setImpressions(impressions);
            dto.setClicks(Math.round(impressions * ctr));
            dto.setCtr(ctr);
            dto.setType(types[(i - 1) % types.length]);
            dto.setExposureThreshold(33000.0);
            dto.setCtrThreshold(0.256);
            dto.setGeneratedAt(Instant.now().toString());
            dto.setMock(true);
            result.add(dto);
        }
        return result;
    }

    private String normalizeFeature(String feature) {
        return feature == null ? "" : feature.trim().toUpperCase();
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
