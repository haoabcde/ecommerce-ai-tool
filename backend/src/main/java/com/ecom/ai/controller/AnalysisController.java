package com.ecom.ai.controller;

import com.ecom.ai.common.Result;
import com.ecom.ai.service.AnalysisService;
import com.ecom.ai.service.UserContext;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 数据分析接口：订单 / 流量 / 评价。
 */
@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;
    private final UserContext userContext;

    public AnalysisController(AnalysisService analysisService, UserContext userContext) {
        this.analysisService = analysisService;
        this.userContext = userContext;
    }

    @GetMapping("/orders")
    public Result<Map<String, Object>> orders(@RequestParam(defaultValue = "30") int days) {
        Long shopId = userContext.currentShopId();
        return Result.ok(analysisService.orderAnalysis(shopId, days));
    }

    @GetMapping("/traffic")
    public Result<Map<String, Object>> traffic(@RequestParam(defaultValue = "30") int days) {
        Long shopId = userContext.currentShopId();
        return Result.ok(analysisService.trafficAnalysis(shopId, days));
    }

    @GetMapping("/reviews")
    public Result<Map<String, Object>> reviews() {
        Long shopId = userContext.currentShopId();
        return Result.ok(analysisService.reviewAnalysis(shopId));
    }
}
