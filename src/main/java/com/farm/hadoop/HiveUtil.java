package com.farm.hadoop;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * Hive 查询工具类
 * 用于连接Hive执行大数据分析查询
 */
@Slf4j
@Component
public class HiveUtil {

    @Value("${hive.url}")
    private String hiveUrl;

    @Value("${hive.driver-class-name}")
    private String driverClass;

    private Connection getConnection() throws Exception {
        Class.forName(driverClass);
        return DriverManager.getConnection(hiveUrl, "", "");
    }

    /**
     * 执行Hive查询，返回结果列表
     */
    public List<Map<String, Object>> query(String sql) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(meta.getColumnName(i), rs.getObject(i));
                }
                results.add(row);
            }
            log.info("Hive查询完成, SQL: {}, 结果数: {}", sql, results.size());
        } catch (Exception e) {
            log.error("Hive查询失败: {}", e.getMessage());
        }
        return results;
    }

    /**
     * 执行Hive DDL/DML语句
     */
    public boolean execute(String sql) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Hive执行成功: {}", sql);
            return true;
        } catch (Exception e) {
            log.error("Hive执行失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 查询月度销售统计
     */
    public List<Map<String, Object>> getMonthlySales() {
        return query("SELECT month, order_count, total_quantity, total_amount, buyer_count FROM dws_monthly_sales ORDER BY month DESC LIMIT 12");
    }

    /**
     * 查询分类销量排行
     */
    public List<Map<String, Object>> getCategorySales() {
        return query("SELECT category_name as name, total_sales as value FROM dws_category_sales ORDER BY total_sales DESC");
    }

    /**
     * 查询词云数据
     */
    public List<Map<String, Object>> getWordCloudData() {
        return query("SELECT name, value FROM dws_product_wordcloud ORDER BY value DESC LIMIT 50");
    }

    /**
     * 查询农户销售排行
     */
    public List<Map<String, Object>> getFarmerRanking() {
        return query("SELECT farmer_id, order_count, total_amount, total_quantity FROM dws_farmer_ranking ORDER BY total_amount DESC LIMIT 20");
    }

    /**
     * 查询供需趋势
     */
    public List<Map<String, Object>> getSupplyDemandTrend(String categoryName) {
        return query("SELECT month, demand_quantity, supply_stock FROM dws_supply_demand_trend WHERE category_name = '" + categoryName + "' ORDER BY month");
    }
}
