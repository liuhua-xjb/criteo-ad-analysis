package com.example.criteo.backend.service;

import com.example.criteo.backend.dto.CategoryCardinalityDto;
import com.example.criteo.backend.dto.MissingStatDto;
import com.example.criteo.backend.dto.ProfileSummaryDto;
import com.example.criteo.backend.model.CategoryCardinalityDocument;
import com.example.criteo.backend.model.MissingStatDocument;
import com.example.criteo.backend.model.ProfileSummaryDocument;
import com.example.criteo.backend.repository.CategoryCardinalityRepository;
import com.example.criteo.backend.repository.MissingStatRepository;
import com.example.criteo.backend.repository.ProfileSummaryRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final ProfileSummaryRepository profileSummaryRepository;
    private final MissingStatRepository missingStatRepository;
    private final CategoryCardinalityRepository categoryCardinalityRepository;

    public ProfileService(
            ProfileSummaryRepository profileSummaryRepository,
            MissingStatRepository missingStatRepository,
            CategoryCardinalityRepository categoryCardinalityRepository
    ) {
        this.profileSummaryRepository = profileSummaryRepository;
        this.missingStatRepository = missingStatRepository;
        this.categoryCardinalityRepository = categoryCardinalityRepository;
    }

    public ProfileSummaryDto getSummary() {
        try {
            ProfileSummaryDocument document = profileSummaryRepository.findFirstByOrderByGeneratedAtDesc();
            if (document != null) {
                return toSummaryDto(document, false);
            }
        } catch (Exception ignored) {
        }
        return mockSummary();
    }

    public List<MissingStatDto> getMissingStats() {
        try {
            List<MissingStatDocument> documents = missingStatRepository.findAllByOrderByFieldNameAsc();
            if (documents != null && !documents.isEmpty()) {
                List<MissingStatDto> result = new ArrayList<MissingStatDto>();
                for (MissingStatDocument document : documents) {
                    result.add(toMissingDto(document, false));
                }
                Collections.sort(result, fieldNameComparator());
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockMissingStats();
    }

    public List<CategoryCardinalityDto> getCategoryCardinality() {
        try {
            List<CategoryCardinalityDocument> documents = categoryCardinalityRepository.findAllByOrderByDistinctCountDesc();
            if (documents != null && !documents.isEmpty()) {
                List<CategoryCardinalityDto> result = new ArrayList<CategoryCardinalityDto>();
                for (CategoryCardinalityDocument document : documents) {
                    result.add(toCardinalityDto(document, false));
                }
                return result;
            }
        } catch (Exception ignored) {
        }
        return mockCategoryCardinality();
    }

    private ProfileSummaryDto toSummaryDto(ProfileSummaryDocument document, boolean mock) {
        ProfileSummaryDto dto = new ProfileSummaryDto();
        dto.setTotalSamples(value(document.getTotalSamples()));
        dto.setClickSamples(value(document.getClickSamples()));
        dto.setNonClickSamples(value(document.getNonClickSamples()));
        dto.setOverallCtr(value(document.getOverallCtr()));
        dto.setPositiveRatio(value(document.getPositiveRatio()));
        dto.setNegativeRatio(value(document.getNegativeRatio()));
        dto.setNegativePositiveRatio(value(document.getNegativePositiveRatio()));
        dto.setSourcePath(document.getSourcePath());
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private MissingStatDto toMissingDto(MissingStatDocument document, boolean mock) {
        MissingStatDto dto = new MissingStatDto();
        dto.setFieldName(document.getFieldName());
        dto.setFieldType(document.getFieldType());
        dto.setMissingCount(value(document.getMissingCount()));
        dto.setMissingRate(value(document.getMissingRate()));
        dto.setTotalSamples(value(document.getTotalSamples()));
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private CategoryCardinalityDto toCardinalityDto(CategoryCardinalityDocument document, boolean mock) {
        CategoryCardinalityDto dto = new CategoryCardinalityDto();
        dto.setFieldName(document.getFieldName());
        dto.setDistinctCount(value(document.getDistinctCount()));
        dto.setTotalSamples(value(document.getTotalSamples()));
        dto.setGeneratedAt(document.getGeneratedAt());
        dto.setMock(mock);
        return dto;
    }

    private ProfileSummaryDto mockSummary() {
        ProfileSummaryDto dto = new ProfileSummaryDto();
        dto.setTotalSamples(100000);
        dto.setClickSamples(25600);
        dto.setNonClickSamples(74400);
        dto.setOverallCtr(0.256);
        dto.setPositiveRatio(0.256);
        dto.setNegativeRatio(0.744);
        dto.setNegativePositiveRatio(2.90625);
        dto.setSourcePath("mock:D:\\Downloads\\train.txt");
        dto.setGeneratedAt(Instant.now().toString());
        dto.setMock(true);
        return dto;
    }

    private List<MissingStatDto> mockMissingStats() {
        List<MissingStatDto> result = new ArrayList<MissingStatDto>();
        result.add(mockMissingStat("label", "label", 0, 0.0));
        for (int i = 1; i <= 13; i++) {
            result.add(mockMissingStat("I" + i, "numeric", i * 700L, i * 0.007));
        }
        for (int i = 1; i <= 26; i++) {
            result.add(mockMissingStat("C" + i, "categorical", i * 120L, i * 0.0012));
        }
        return result;
    }

    private MissingStatDto mockMissingStat(String fieldName, String fieldType, long missingCount, double missingRate) {
        MissingStatDto dto = new MissingStatDto();
        dto.setFieldName(fieldName);
        dto.setFieldType(fieldType);
        dto.setMissingCount(missingCount);
        dto.setMissingRate(missingRate);
        dto.setTotalSamples(100000);
        dto.setGeneratedAt(Instant.now().toString());
        dto.setMock(true);
        return dto;
    }

    private List<CategoryCardinalityDto> mockCategoryCardinality() {
        List<CategoryCardinalityDto> result = new ArrayList<CategoryCardinalityDto>();
        for (int i = 1; i <= 26; i++) {
            CategoryCardinalityDto dto = new CategoryCardinalityDto();
            dto.setFieldName("C" + i);
            dto.setDistinctCount(90000L - i * 2500L);
            dto.setTotalSamples(100000);
            dto.setGeneratedAt(Instant.now().toString());
            dto.setMock(true);
            result.add(dto);
        }
        Collections.sort(result, new Comparator<CategoryCardinalityDto>() {
            @Override
            public int compare(CategoryCardinalityDto left, CategoryCardinalityDto right) {
                return Long.compare(right.getDistinctCount(), left.getDistinctCount());
            }
        });
        return result;
    }

    private Comparator<MissingStatDto> fieldNameComparator() {
        return new Comparator<MissingStatDto>() {
            @Override
            public int compare(MissingStatDto left, MissingStatDto right) {
                return fieldOrder(left.getFieldName()) - fieldOrder(right.getFieldName());
            }
        };
    }

    private int fieldOrder(String fieldName) {
        if ("label".equals(fieldName)) {
            return 0;
        }
        if (fieldName != null && fieldName.startsWith("I")) {
            return Integer.parseInt(fieldName.substring(1));
        }
        if (fieldName != null && fieldName.startsWith("C")) {
            return 100 + Integer.parseInt(fieldName.substring(1));
        }
        return 1000;
    }

    private long value(Long value) {
        return value == null ? 0L : value;
    }

    private double value(Double value) {
        return value == null ? 0.0 : value;
    }
}
