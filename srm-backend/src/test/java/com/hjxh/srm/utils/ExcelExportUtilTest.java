package com.hjxh.srm.utils;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ExcelExportUtilTest {

    @Test
    void generateExcel_shouldReturnNonEmptyByteArray() throws Exception {
        String[] headers = {"姓名", "年龄", "邮箱"};
        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", "张三");
        row.put("age", 28);
        row.put("email", "zhangsan@example.com");
        dataList.add(row);

        byte[] result = ExcelExportUtil.generateExcel("测试", headers, dataList, r -> new Object[]{
            r.get("name"), r.get("age"), r.get("email")
        });

        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void generateExcel_withMultipleRows() throws Exception {
        String[] headers = {"编号", "名称", "状态"};
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("code", "CODE-" + i);
            row.put("name", "供应商" + i);
            row.put("status", i % 2 == 0 ? "正常" : "停用");
            dataList.add(row);
        }

        byte[] result = ExcelExportUtil.generateExcel("供应商", headers, dataList, r -> new Object[]{
            r.get("code"), r.get("name"), r.get("status")
        });

        assertNotNull(result);
        assertTrue(result.length > 0, "Excel file should have content");
    }

    @Test
    void generateExcel_withEmptyData() throws Exception {
        String[] headers = {"列1", "列2"};
        List<Map<String, Object>> dataList = new ArrayList<>();

        byte[] result = ExcelExportUtil.generateExcel("空表", headers, dataList, r -> new Object[0]);

        assertNotNull(result);
        assertTrue(result.length > 0, "Empty Excel should still have header row");
    }

    @Test
    void generateExcel_withNullValues() throws Exception {
        String[] headers = {"编码", "名称"};
        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("code", null);
        row.put("name", "测试");
        dataList.add(row);

        byte[] result = ExcelExportUtil.generateExcel("空值测试", headers, dataList, r -> new Object[]{
            r.get("code"), r.get("name")
        });

        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void generateExcel_withNumberValues() throws Exception {
        String[] headers = {"名称", "金额", "数量"};
        List<Map<String, Object>> dataList = new ArrayList<>();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", "产品A");
        row.put("amount", 1000.50);
        row.put("quantity", 100L);
        dataList.add(row);

        byte[] result = ExcelExportUtil.generateExcel("数字测试", headers, dataList, r -> new Object[]{
            r.get("name"), r.get("amount"), r.get("quantity")
        });

        assertNotNull(result);
        assertTrue(result.length > 0);
    }
}
