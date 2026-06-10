package com.example.criteo.backend.service;

import com.example.criteo.backend.dto.AnomalyClickPatternDto;
import com.example.criteo.backend.dto.FeatureCombinationCtrDto;
import com.example.criteo.backend.model.AnomalyClickPatternDocument;
import com.example.criteo.backend.model.FeatureCombinationCtrDocument;
import com.example.criteo.backend.repository.AnomalyClickPatternRepository;
import com.example.criteo.backend.repository.FeatureCombinationCtrRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PatternAnalysisService {

    private final FeatureCombinationCtrRepository featureCombinationCtrRepository;
    private final AnomalyClickPatternRepository anomalyClickPatternRepository;

    public PatternAnalysisService(
            FeatureCombinationCtrRepository featureCombinationCtrRepository,
            AnomalyClickPatternRepository anomalyClickPatternRepository
    ) {
        this.featureCombinationCtrRepository = featureCombinationCtrRepository;
        this.anomalyClickPatternRepository = anomalyClickPatternRepository;
    }

    public List<FeatureCombinationCtrDto> getFeatureCombinations() {
        try {
            List<FeatureCombinationCtrDocument> documents = featureCombinationCtrRepository.findAllByOrderByCtrDesc();
            if (documents != null && !documents.isEmpty()) {
                List<FeatureCombinationCtrDto> result = new ArrayList<FeatureCombinationCtrDto>();
                for (FeatureCombinationCtrDocument document : documents) {
                    result.add(toFeatureCombinationDto(document, false));
                }
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockFeatureCombinations();
    }

    public List<AnomalyClickPatternDto> getAnomalyPatterns() {
        try {
            List<AnomalyClickPatternDocument> documents = anomalyClickPatternRepository.findAllByOrderByCtrDesc();
            if (documents != null && !documents.isEmpty()) {
                List<AnomalyClickPatternDto> result = new ArrayList<AnomalyClickPatternDto>();
                for (AnomalyClickPatternDocument document : documents) {
                    result.add(toAnomalyDto(document, false));
                }
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockAnomalyPatterns();
    }

    private FeatureCombinationCtrDto toFeatureCombinationDto(FeatureCombinationCtrDocument document, boolean mock) {
        FeatureCombinationCtrDto dto = new FeatureCombinationCtrDto();
        dto.setCombinationName(document.getCombinationName());
        dto.setCombinationValue(document.getCombinationValue());
        dto.setImpressions(value(document.getImpressions()));
        dto.setClicks(value(document.getClicks()));
        dto.setCtr(value(document.getCtr()));
        dto.setRankType(document.getRankType());
        dto.setGlobalCtr(value(document.getGlobalCtr()));
        dto.setExposureThreshold(value(document.getExposureThreshold()));
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private AnomalyClickPatternDto toAnomalyDto(AnomalyClickPatternDocument document, boolean mock) {
        AnomalyClickPatternDto dto = new AnomalyClickPatternDto();
        dto.setFeatureName(document.getFeatureName());
        dto.setFeatureValue(document.getFeatureValue());
        dto.setImpressions(value(document.getImpressions()));
        dto.setClicks(value(document.getClicks()));
        dto.setCtr(value(document.getCtr()));
        dto.setGlobalCtr(value(document.getGlobalCtr()));
        dto.setAbnormalType(document.getAbnormalType());
        dto.setReason(document.getReason());
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private List<FeatureCombinationCtrDto> mockFeatureCombinations() {
        List<FeatureCombinationCtrDto> result = new ArrayList<FeatureCombinationCtrDto>();
        addCombination(result, "C1+C2", "a1|b2", 48000, 16800, 0.35, "高CTR组合");
        addCombination(result, "I1区间+C1", "6-20|a1", 36000, 13320, 0.37, "高CTR组合");
        addCombination(result, "C1+C3", "c4|d7", 62000, 9300, 0.15, "高曝光低CTR组合");
        addCombination(result, "C2+C5", "e8|f9", 54000, 7020, 0.13, "高曝光低CTR组合");
        addCombination(result, "I2区间+C2", "100+|z1", 1200, 684, 0.57, "低曝光高CTR组合");
        addCombination(result, "C1+C2", "x3|k9", 900, 495, 0.55, "低曝光高CTR组合");
        return result;
    }

    private void addCombination(List<FeatureCombinationCtrDto> result, String name, String value, long impressions, long clicks, double ctr, String rankType) {
        FeatureCombinationCtrDto dto = new FeatureCombinationCtrDto();
        dto.setCombinationName(name);
        dto.setCombinationValue(value);
        dto.setImpressions(impressions);
        dto.setClicks(clicks);
        dto.setCtr(ctr);
        dto.setRankType(rankType);
        dto.setGlobalCtr(0.256);
        dto.setExposureThreshold(22000.0);
        dto.setGeneratedAt(Instant.now().toString());
        dto.setMock(true);
        result.add(dto);
    }

    private List<AnomalyClickPatternDto> mockAnomalyPatterns() {
        List<AnomalyClickPatternDto> result = new ArrayList<AnomalyClickPatternDto>();
        addAnomaly(result, "C1", "05db9164", 68000, 5440, 0.08, "高曝光低点击异常", "曝光量较高，但 CTR 显著低于整体 CTR");
        addAnomaly(result, "C2", "38a947a1", 42000, 21000, 0.50, "异常高点击模式", "曝光量达到阈值，CTR 显著高于整体 CTR");
        addAnomaly(result, "C5", "9acb001f", 6, 6, 1.00, "极端稀疏高点击模式", "曝光量很低但全部点击，可能是不稳定模式");
        addAnomaly(result, "I1区间", "100+", 26000, 1560, 0.06, "高曝光低点击异常", "数值区间曝光较高但点击不足");
        addAnomaly(result, "I2区间", "21-100", 30000, 17100, 0.57, "异常高点击模式", "局部 CTR 高于整体 CTR 倍数阈值");
        return result;
    }

    private void addAnomaly(List<AnomalyClickPatternDto> result, String featureName, String featureValue, long impressions, long clicks, double ctr, String abnormalType, String reason) {
        AnomalyClickPatternDto dto = new AnomalyClickPatternDto();
        dto.setFeatureName(featureName);
        dto.setFeatureValue(featureValue);
        dto.setImpressions(impressions);
        dto.setClicks(clicks);
        dto.setCtr(ctr);
        dto.setGlobalCtr(0.256);
        dto.setAbnormalType(abnormalType);
        dto.setReason(reason);
        dto.setGeneratedAt(Instant.now().toString());
        dto.setMock(true);
        result.add(dto);
    }

    private long value(Long value) {
        return value == null ? 0L : value;
    }

    private double value(Double value) {
        return value == null ? 0.0 : value;
    }
}
