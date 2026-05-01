package com.hjxh.srm.vo.bidding;



import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 招标历史价格VO
 */
@Data
public class BidHistoryPriceVO {

    private Long id;

    private String itemCode;

    private String itemName;

    private String specification;

    private Long projectId;

    private String projectName;

    private Long supplierId;

    private String supplierName;

    private BigDecimal winningPrice;

    private LocalDate winningDate;

    private BigDecimal quantity;
}
