package com.hjxh.srm.dto.sourcing;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 寻源需求保存DTO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class SourcingRequestSaveDTO {

    /**
     * 主键ID（编辑时必填）
     */
    private Long id;

    /**
     * 需求名称
     */
    @NotBlank(message = "需求名称不能为空")
    private String requestName;

    /**
     * 需求类型：1-物资采购，2-工程采购，3-服务采购
     */
    private Integer requestType;

    /**
     * 紧急程度：1-普通，2-紧急，3-特急
     */
    private Integer urgency;

    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 申请部门ID
     */
    private Long deptId;

    /**
     * 申请部门名称
     */
    private String deptName;

    /**
     * 期望完成日期
     */
    private LocalDate expectDate;

    /**
     * 需求描述
     */
    private String requirementDesc;

    /**
     * 技术要求
     */
    private String technicalRequirement;

    /**
     * 交货地址
     */
    private String deliveryAddress;

    /**
     * 付款条件
     */
    private String paymentTerms;

    /**
     * 备注
     */
    private String remark;

    /**
     * 物料明细列表
     */
    private List<ItemDTO> items;

    /**
     * 物料明细DTO
     */
    @Data
    public static class ItemDTO {
        private Long id;
        private String itemCode;
        @NotBlank(message = "物料名称不能为空")
        private String itemName;
        private String specification;
        private String unit;
        @NotNull(message = "数量不能为空")
        private BigDecimal quantity;
        private BigDecimal estimatedPrice;
        private BigDecimal estimatedAmount;
        private LocalDate deliveryDate;
        private String qualityRequirement;
        private String technicalParams;
        private String remark;
        private Integer sort;
    }
}
