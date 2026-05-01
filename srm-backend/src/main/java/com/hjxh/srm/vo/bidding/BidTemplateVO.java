package com.hjxh.srm.vo.bidding;



import lombok.Data;

/**
 * 招标模板VO
 */
@Data
public class BidTemplateVO {

    private Long id;

    private String templateName;

    private Integer templateType;

    private Integer bidType;

    private Integer evaluationMethod;

    private String description;

    private String content;

    private Integer isDefault;

    private Integer useCount;
}
