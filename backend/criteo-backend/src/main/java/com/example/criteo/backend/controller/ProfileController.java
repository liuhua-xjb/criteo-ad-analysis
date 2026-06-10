package com.example.criteo.backend.controller;

import com.example.criteo.backend.dto.ApiResponse;
import com.example.criteo.backend.dto.CategoryCardinalityDto;
import com.example.criteo.backend.dto.MissingStatDto;
import com.example.criteo.backend.dto.ProfileSummaryDto;
import com.example.criteo.backend.service.ProfileService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/summary")
    public ApiResponse<ProfileSummaryDto> summary() {
        return ApiResponse.success(profileService.getSummary());
    }

    @GetMapping("/missing")
    public ApiResponse<List<MissingStatDto>> missingStats() {
        return ApiResponse.success(profileService.getMissingStats());
    }

    @GetMapping("/cardinality")
    public ApiResponse<List<CategoryCardinalityDto>> categoryCardinality() {
        return ApiResponse.success(profileService.getCategoryCardinality());
    }
}
