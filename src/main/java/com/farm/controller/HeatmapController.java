package com.farm.controller;

import com.farm.common.Result;
import com.farm.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/heatmap")
@RequiredArgsConstructor
public class HeatmapController {

    private final OrderMapper orderMapper;

    // 获取区县销售热力图数据
    @GetMapping("/district")
    public Result<List<Map<String, Object>>> getDistrictHeatmap() {
        List<Map<String, Object>> data = orderMapper.getDistrictSalesData();

        // 添加坐标信息（山西晋中各区县的大致坐标）
        Map<String, double[]> coordinates = new HashMap<>();
        coordinates.put("榆次区", new double[]{112.708, 37.698});
        coordinates.put("太谷区", new double[]{112.551, 37.421});
        coordinates.put("祁县", new double[]{112.335, 37.358});
        coordinates.put("平遥县", new double[]{112.176, 37.189});
        coordinates.put("灵石县", new double[]{111.778, 36.848});
        coordinates.put("寿阳县", new double[]{113.176, 37.895});
        coordinates.put("昔阳县", new double[]{113.707, 37.612});
        coordinates.put("和顺县", new double[]{113.570, 37.329});
        coordinates.put("左权县", new double[]{113.379, 37.082});
        coordinates.put("榆社县", new double[]{112.975, 37.071});

        for (Map<String, Object> item : data) {
            String district = (String) item.get("district");
            if (coordinates.containsKey(district)) {
                double[] coord = coordinates.get(district);
                item.put("lng", coord[0]);
                item.put("lat", coord[1]);
            }
        }

        return Result.ok(data);
    }
}
