package com.example.criteo.backend.controller;

import com.example.criteo.backend.dto.AnalysisModule;
import com.example.criteo.backend.dto.ApiResponse;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    @GetMapping("/analyses")
    public ApiResponse<List<AnalysisModule>> listAnalyses() {
        return ApiResponse.success(Arrays.asList(
                new AnalysisModule("profile", "数据质量画像与样本不平衡分析", "/api/profile/summary", "profile_summary", "ready"),
                new AnalysisModule("numericCtr", "数值特征区间点击率分析", "/api/numeric-features/{feature}/bins", "numeric_feature_bins", "ready"),
                new AnalysisModule("categoryCtr", "类别特征高频值 CTR 与冷热价值识别", "/api/categorical-features/{feature}/top-values", "categorical_feature_top_values", "ready"),
                new AnalysisModule("combinationCtr", "特征组合点击率分析", "/api/feature-combinations", "feature_combination_ctr", "ready"),
                new AnalysisModule("anomaly", "异常点击特征模式识别", "/api/anomaly-patterns", "anomaly_click_patterns", "ready"),
                new AnalysisModule("model", "Spark MLlib 点击预测模型", "/api/model/metrics", "model_metrics", "ready")
        ));
    }
}
