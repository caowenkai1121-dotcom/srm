package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.entity.SourcingHistoryPrice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 历史价格服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SourcingHistoryPriceService extends IService<SourcingHistoryPrice> {

    /**
     * 查询物料历史价格
     */
    List<SourcingHistoryPrice> queryByItem(String itemCode, String itemName, Integer limit);

    /**
     * 查询供应商历史价格
     */
    List<SourcingHistoryPrice> queryBySupplier(Long supplierId, Integer limit);

    /**
     * 记录历史价格
     */
    void recordHistoryPrice(String itemCode, String itemName, String specification, String unit,
                           Long supplierId, String supplierName, BigDecimal unitPrice, String currency,
                           BigDecimal quantity, BigDecimal amount, LocalDate orderTime,
                           String orderType, Long orderId, String orderCode);

    /**
     * 获取物料平均价格
     */
    BigDecimal getAveragePrice(String itemCode, String itemName);

    /**
     * 获取物料最低价格
     */
    BigDecimal getLowestPrice(String itemCode, String itemName);
}
