package com.farm.hadoop;

import com.farm.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Hadoop大数据分析接口
 * 提供基于Hive的数据分析和HDFS文件操作
 */
@Api(tags = "Hadoop大数据分析")
@RestController
@RequestMapping("/api/hadoop")
public class HadoopController {

    @Autowired
    private HiveUtil hiveUtil;

    @Autowired
    private HdfsUtil hdfsUtil;

    @ApiOperation("Hive-月度销售统计")
    @GetMapping("/hive/monthly-sales")
    public Result<List<Map<String, Object>>> hiveMonthlySales() {
        return Result.ok(hiveUtil.getMonthlySales());
    }

    @ApiOperation("Hive-分类销量排行")
    @GetMapping("/hive/category-sales")
    public Result<List<Map<String, Object>>> hiveCategorySales() {
        return Result.ok(hiveUtil.getCategorySales());
    }

    @ApiOperation("Hive-词云数据")
    @GetMapping("/hive/wordcloud")
    public Result<List<Map<String, Object>>> hiveWordCloud() {
        return Result.ok(hiveUtil.getWordCloudData());
    }

    @ApiOperation("Hive-农户排行")
    @GetMapping("/hive/farmer-ranking")
    public Result<List<Map<String, Object>>> hiveFarmerRanking() {
        return Result.ok(hiveUtil.getFarmerRanking());
    }

    @ApiOperation("Hive-执行自定义查询")
    @PostMapping("/hive/query")
    public Result<List<Map<String, Object>>> hiveQuery(@RequestParam String sql) {
        return Result.ok(hiveUtil.query(sql));
    }

    @ApiOperation("HDFS-列出文件")
    @GetMapping("/hdfs/list")
    public Result<List<String>> hdfsList(@RequestParam(defaultValue = "/") String path) {
        try {
            return Result.ok(hdfsUtil.listFiles(path));
        } catch (Exception e) {
            return Result.fail("HDFS操作失败: " + e.getMessage());
        }
    }

    @ApiOperation("HDFS-读取文件")
    @GetMapping("/hdfs/read")
    public Result<String> hdfsRead(@RequestParam String path) {
        try {
            return Result.ok(hdfsUtil.readFile(path));
        } catch (Exception e) {
            return Result.fail("读取失败: " + e.getMessage());
        }
    }

    @ApiOperation("HDFS-创建目录")
    @PostMapping("/hdfs/mkdir")
    public Result<Boolean> hdfsMkdir(@RequestParam String path) {
        try {
            return Result.ok(hdfsUtil.mkdir(path));
        } catch (Exception e) {
            return Result.fail("创建目录失败: " + e.getMessage());
        }
    }

    @ApiOperation("HDFS-检查文件是否存在")
    @GetMapping("/hdfs/exists")
    public Result<Boolean> hdfsExists(@RequestParam String path) {
        try {
            return Result.ok(hdfsUtil.exists(path));
        } catch (Exception e) {
            return Result.fail("检查失败: " + e.getMessage());
        }
    }
}
