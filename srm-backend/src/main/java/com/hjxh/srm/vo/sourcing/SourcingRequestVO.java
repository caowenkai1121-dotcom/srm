package com.hjxh.srm.vo.sourcing;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 寻源需求VO
 *
 * @author hjxh
 * @date 2026
 */
@Data
public class SourcingRequestVO {

    private Long id;

    /**
     * 需求编号
     */
    private String requestCode;

    /**
     * 需求名称
     */
    private String requestName;

    /**
     * 需求类型：1-物资采购，2-工程采购，3-服务采购
     */
    private Integer requestType;

    /**
     * 需求类型名称
     */
    private String requestTypeName;

    /**
     * 紧急程度：1-普通，2-紧急，3-特急
     */
    private Integer urgency;

    /**
     * 紧急程度名称
     */
    private String urgencyName;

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
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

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
     * 状态：0-草稿，1-审批中，2-已审批，3-已转招标，4-已取消
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 关联招标项目ID
     */
    private Long projectId;

    /**
     * 招标项目编号
     */
    private String projectCode;

    /**
     * 招标项目名称
     */
    private String projectName;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批人
     */
    private String approverName;

    /**
     * 审批意见
     */
    private String approvalOpinion;

    /**
     * 备注
     */
    private String remark;

    /**
     * 物料明细数量
     */
    private Integer itemCount;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 物料明细列表
     */
    private List<ItemVO> items;

    /**
     * 物料明细VO
     */
    @Data
    public static class ItemVO {
        private Long id;
        private String itemCode;
        private String itemName;
        private String specification;
        private String unit;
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
