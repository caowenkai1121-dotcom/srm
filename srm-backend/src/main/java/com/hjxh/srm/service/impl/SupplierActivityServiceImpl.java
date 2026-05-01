package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.SupplierActivity;
import com.hjxh.srm.mapper.SupplierActivityMapper;
import com.hjxh.srm.service.SupplierActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 供应商活动服务实现
 *
 * @author hjxh
 * @date 2026
 */
@Service
public class SupplierActivityServiceImpl extends ServiceImpl<SupplierActivityMapper, SupplierActivity> implements SupplierActivityService {

    @Autowired
    private SupplierActivityMapper activityMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<SupplierActivity> getActivityTimeline(Long supplierId, String activityType, Integer limit) {
        LambdaQueryWrapper<SupplierActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierActivity::getSupplierId, supplierId);

        if (activityType != null && !activityType.isEmpty()) {
            wrapper.eq(SupplierActivity::getActivityType, activityType);
        }

        wrapper.orderByDesc(SupplierActivity::getOccurTime);

        Page<SupplierActivity> page = new Page<>(1, limit != null ? limit : 50);
        Page<SupplierActivity> result = activityMapper.selectPage(page, wrapper);
        return result.getRecords();
    }

    @Override
    public List<Map<String, Object>> getTodoList(Long supplierId) {
        List<Map<String, Object>> todoList = new ArrayList<>();

        // 待确认订单
        String orderSql = "SELECT '订单确认' as type, 'order' as businessType, " +
                "po.id as businessId, po.order_code as businessCode, " +
                "CONCAT('订单【', po.order_code, '】待确认') as title, " +
                "po.create_time as createTime " +
                "FROM purchase_order po WHERE po.deleted = 0 AND po.order_status = 1 ";
        if (supplierId != null) {
            orderSql += "AND po.supplier_id = " + supplierId;
        }
        orderSql += " ORDER BY po.create_time DESC LIMIT 10";
        todoList.addAll(jdbcTemplate.queryForList(orderSql));

        // 待处理客诉
        String complaintSql = "SELECT '客诉处理' as type, 'complaint' as businessType, " +
                "qc.id as businessId, qc.complaint_code as businessCode, " +
                "CONCAT('客诉单【', qc.complaint_code, '】待处理') as title, " +
                "qc.create_time as createTime " +
                "FROM quality_complaint qc WHERE qc.deleted = 0 AND qc.complaint_status IN (1,2) ";
        if (supplierId != null) {
            complaintSql += "AND qc.supplier_id = " + supplierId;
        }
        complaintSql += " ORDER BY qc.create_time DESC LIMIT 10";
        todoList.addAll(jdbcTemplate.queryForList(complaintSql));

        // 待提交报价
        String quoteSql = "SELECT '报价待提交' as type, 'sourcing' as businessType, " +
                "sr.id as businessId, sr.request_code as businessCode, " +
                "CONCAT('询价单【', sr.request_code, '】待报价') as title, " +
                "sr.create_time as createTime " +
                "FROM sourcing_request sr WHERE sr.deleted = 0 AND sr.status = 1 ";
        if (supplierId != null) {
            quoteSql += "AND EXISTS (SELECT 1 FROM sourcing_inquiry si INNER JOIN sourcing_inquiry_supplier sis ON sis.inquiry_id = si.id WHERE si.request_id = sr.id AND sis.supplier_id = " + supplierId + " AND sis.is_quoted = 0)";
        }
        quoteSql += " ORDER BY sr.create_time DESC LIMIT 10";
        todoList.addAll(jdbcTemplate.queryForList(quoteSql));

        // 待签署合同
        String contractSql = "SELECT '合同签署' as type, 'contract' as businessType, " +
                "c.id as businessId, c.contract_code as businessCode, " +
                "CONCAT('合同【', c.contract_code, '】待签署') as title, " +
                "c.create_time as createTime " +
                "FROM contract c WHERE c.deleted = 0 AND c.contract_status = 1 ";
        if (supplierId != null) {
            contractSql += "AND c.supplier_id = " + supplierId;
        }
        contractSql += " ORDER BY c.create_time DESC LIMIT 10";
        todoList.addAll(jdbcTemplate.queryForList(contractSql));

        // 按创建时间排序
        todoList.sort((a, b) -> {
            Object ta = a.get("createTime");
            Object tb = b.get("createTime");
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return String.valueOf(tb).compareTo(String.valueOf(ta));
        });

        if (todoList.size() > 20) {
            todoList = todoList.subList(0, 20);
        }

        return todoList;
    }

    @Override
    public void recordActivity(Long supplierId, String activityType, String title, String content,
                               String businessType, Long businessId, String operator, String operatorRole) {
        SupplierActivity activity = new SupplierActivity();
        activity.setSupplierId(supplierId);
        activity.setActivityType(activityType);
        activity.setActivityTitle(title);
        activity.setActivityContent(content);
        activity.setBusinessType(businessType);
        activity.setBusinessId(businessId);
        activity.setOperator(operator);
        activity.setOperatorRole(operatorRole);
        activity.setOccurTime(LocalDateTime.now());
        activityMapper.insert(activity);
    }
}
