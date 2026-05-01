package com.hjxh.srm.controller;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 数据导出控制器 (参数化查询安全版本)
 */
@RestController
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String[] LEVEL_NAMES = {"", "战略", "核心", "一般", "受限"};
    private static final String[] SUPPLIER_STATUS_NAMES = {"", "注册", "准入", "潜在", "合格", "淘汰", "黑名单"};
    private static final String[] ORDER_STATUS_NAMES = {"", "待确认", "已确认", "发货中", "已收货", "已完结", "已取消"};

    @GetMapping("/supplier")
    public ResponseEntity<byte[]> exportSupplier(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer supplierStatus) throws Exception {

        StringBuilder sql = new StringBuilder(
            "SELECT supplier_code, supplier_name, short_name, credit_code, " +
            "supplier_level, supplier_status, contact_person, contact_phone, create_time " +
            "FROM supplier WHERE deleted = 0");
        List<Object> params = new ArrayList<>();

        if (supplierName != null && !supplierName.isEmpty()) {
            sql.append(" AND supplier_name LIKE ?");
            params.add("%" + supplierName + "%");
        }
        if (supplierStatus != null) {
            sql.append(" AND supplier_status = ?");
            params.add(supplierStatus);
        }
        sql.append(" ORDER BY create_time DESC");

        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("供应商列表");

            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"序号", "供应商编码", "供应商名称", "简称", "信用代码", "等级", "状态", "联系人", "联系电话", "创建时间"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> row = list.get(i);
                Row dataRow = sheet.createRow(i + 1);
                dataRow.createCell(0).setCellValue(i + 1);
                dataRow.createCell(1).setCellValue(str(row, "supplier_code"));
                dataRow.createCell(2).setCellValue(str(row, "supplier_name"));
                dataRow.createCell(3).setCellValue(str(row, "short_name"));
                dataRow.createCell(4).setCellValue(str(row, "credit_code"));

                Object level = row.get("supplier_level");
                dataRow.createCell(5).setCellValue(level != null ? LEVEL_NAMES[Integer.parseInt(level.toString())] : "");

                Object status = row.get("supplier_status");
                dataRow.createCell(6).setCellValue(status != null ? SUPPLIER_STATUS_NAMES[Integer.parseInt(status.toString())] : "");

                dataRow.createCell(7).setCellValue(str(row, "contact_person"));
                dataRow.createCell(8).setCellValue(str(row, "contact_phone"));
                dataRow.createCell(9).setCellValue(str(row, "create_time"));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return buildResponse(out.toByteArray(), "供应商列表");
        }
    }

    @GetMapping("/purchase-order")
    public ResponseEntity<byte[]> exportPurchaseOrder(
            @RequestParam(required = false) String orderCode,
            @RequestParam(required = false) Integer orderStatus) throws Exception {

        StringBuilder sql = new StringBuilder(
            "SELECT po.order_code, s.supplier_name, po.total_amount, po.order_status, " +
            "po.create_time, po.delivery_date " +
            "FROM purchase_order po " +
            "LEFT JOIN supplier s ON s.id = po.supplier_id " +
            "WHERE po.deleted = 0");
        List<Object> params = new ArrayList<>();

        if (orderCode != null && !orderCode.isEmpty()) {
            sql.append(" AND po.order_code LIKE ?");
            params.add("%" + orderCode + "%");
        }
        if (orderStatus != null) {
            sql.append(" AND po.order_status = ?");
            params.add(orderStatus);
        }
        sql.append(" ORDER BY po.create_time DESC");

        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("采购订单");

            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"序号", "订单编号", "供应商名称", "订单金额", "订单状态", "下单时间", "交货日期"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }

            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> row = list.get(i);
                Row dataRow = sheet.createRow(i + 1);
                dataRow.createCell(0).setCellValue(i + 1);
                dataRow.createCell(1).setCellValue(str(row, "order_code"));
                dataRow.createCell(2).setCellValue(str(row, "supplier_name"));
                dataRow.createCell(3).setCellValue(row.get("total_amount") != null
                    ? Double.parseDouble(row.get("total_amount").toString()) : 0);

                Object status = row.get("order_status");
                dataRow.createCell(4).setCellValue(status != null ? ORDER_STATUS_NAMES[Integer.parseInt(status.toString())] : "");

                dataRow.createCell(5).setCellValue(str(row, "create_time"));
                dataRow.createCell(6).setCellValue(str(row, "delivery_date"));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return buildResponse(out.toByteArray(), "采购订单");
        }
    }

    @GetMapping("/contract")
    public ResponseEntity<byte[]> exportContract(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer contractStatus) throws Exception {

        StringBuilder sql = new StringBuilder(
            "SELECT c.contract_code, s.supplier_name, c.contract_name as contract_title, c.contract_amount as total_amount, " +
            "c.contract_status, c.start_date, c.end_date, c.sign_date, c.create_time " +
            "FROM contract c " +
            "LEFT JOIN supplier s ON s.id = c.supplier_id " +
            "WHERE c.deleted = 0");
        List<Object> params = new ArrayList<>();

        if (supplierName != null && !supplierName.isEmpty()) {
            sql.append(" AND s.supplier_name LIKE ?");
            params.add("%" + supplierName + "%");
        }
        if (contractStatus != null) {
            sql.append(" AND c.contract_status = ?");
            params.add(contractStatus);
        }
        sql.append(" ORDER BY c.create_time DESC");

        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());

        String[] contractStatusNames = {"", "草稿", "待审核", "审核中", "已生效", "已到期", "已终止", "已续签"};

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("合同列表");
            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"序号", "合同编号", "供应商", "合同标题", "合同金额", "状态", "开始日期", "结束日期", "签订日期", "创建时间"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }

            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> row = list.get(i);
                Row dataRow = sheet.createRow(i + 1);
                dataRow.createCell(0).setCellValue(i + 1);
                dataRow.createCell(1).setCellValue(str(row, "contract_code"));
                dataRow.createCell(2).setCellValue(str(row, "supplier_name"));
                dataRow.createCell(3).setCellValue(str(row, "contract_title"));
                dataRow.createCell(4).setCellValue(row.get("total_amount") != null
                    ? Double.parseDouble(row.get("total_amount").toString()) : 0);

                Object status = row.get("contract_status");
                int statusIdx = status != null ? Integer.parseInt(status.toString()) : 0;
                dataRow.createCell(5).setCellValue(statusIdx < contractStatusNames.length ? contractStatusNames[statusIdx] : "");

                dataRow.createCell(6).setCellValue(str(row, "start_date"));
                dataRow.createCell(7).setCellValue(str(row, "end_date"));
                dataRow.createCell(8).setCellValue(str(row, "sign_date"));
                dataRow.createCell(9).setCellValue(str(row, "create_time"));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return buildResponse(out.toByteArray(), "合同列表");
        }
    }

    @GetMapping("/quality-inspection")
    public ResponseEntity<byte[]> exportQualityInspection(
            @RequestParam(required = false) String supplierName,
            @RequestParam(required = false) Integer inspectionResult) throws Exception {

        StringBuilder sql = new StringBuilder(
            "SELECT qi.inspection_code, s.supplier_name, NULL as batch_no, qi.inspection_type, " +
            "qi.inspection_result, qi.inspector, qi.inspection_time as inspection_date, qi.create_time " +
            "FROM quality_inspection qi " +
            "LEFT JOIN supplier s ON s.id = qi.supplier_id " +
            "WHERE qi.deleted = 0");
        List<Object> params = new ArrayList<>();

        if (supplierName != null && !supplierName.isEmpty()) {
            sql.append(" AND s.supplier_name LIKE ?");
            params.add("%" + supplierName + "%");
        }
        if (inspectionResult != null) {
            sql.append(" AND qi.inspection_result = ?");
            params.add(inspectionResult);
        }
        sql.append(" ORDER BY qi.create_time DESC");

        List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());

        String[] resultNames = {"", "合格", "不合格", "让步接收"};

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("质检记录");
            CellStyle headerStyle = createHeaderStyle(workbook);
            String[] headers = {"序号", "质检编号", "供应商", "批次号", "检验类型", "检验结果", "检验人", "检验日期", "创建时间"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 20 * 256);
            }

            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> row = list.get(i);
                Row dataRow = sheet.createRow(i + 1);
                dataRow.createCell(0).setCellValue(i + 1);
                dataRow.createCell(1).setCellValue(str(row, "inspection_code"));
                dataRow.createCell(2).setCellValue(str(row, "supplier_name"));
                dataRow.createCell(3).setCellValue(str(row, "batch_no"));
                dataRow.createCell(4).setCellValue(str(row, "inspection_type"));

                Object result = row.get("inspection_result");
                int resultIdx = result != null ? Integer.parseInt(result.toString()) : 0;
                dataRow.createCell(5).setCellValue(resultIdx < resultNames.length ? resultNames[resultIdx] : "");

                dataRow.createCell(6).setCellValue(str(row, "inspector"));
                dataRow.createCell(7).setCellValue(str(row, "inspection_date"));
                dataRow.createCell(8).setCellValue(str(row, "create_time"));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return buildResponse(out.toByteArray(), "质检记录");
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GOLD.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private String str(Map<String, Object> row, String key) {
        Object val = row.get(key);
        return val != null ? val.toString() : "";
    }

    private ResponseEntity<byte[]> buildResponse(byte[] data, String prefix) throws Exception {
        String filename = URLEncoder.encode(
            prefix + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx",
            StandardCharsets.UTF_8);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        httpHeaders.setContentDispositionFormData("attachment", filename);
        return ResponseEntity.ok().headers(httpHeaders).body(data);
    }
}
