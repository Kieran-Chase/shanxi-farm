package com.farm.controller;

import com.farm.common.Result;
import com.farm.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/prediction")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    // 获取农户的销量预测和生产建议
    @GetMapping("/farmer/{farmerId}")
    public Result<Map<String, Object>> getFarmerPrediction(@PathVariable Long farmerId) {
        return Result.ok(predictionService.getFarmerPrediction(farmerId));
    }
}
