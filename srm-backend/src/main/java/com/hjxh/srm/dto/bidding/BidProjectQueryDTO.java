package com.hjxh.srm.dto.bidding;

import com.hjxh.srm.dto.BaseDTO;



/**
 * 招标项目查询DTO
 *
 * @author hjxh
 * @date 2024
 */
public class BidProjectQueryDTO extends BaseDTO {

    private String projectCode;

    private String projectName;

    private Integer bidType;

    private Integer projectStatus;

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public Integer getBidType() {
        return bidType;
    }

    public void setBidType(Integer bidType) {
        this.bidType = bidType;
    }

    public Integer getProjectStatus() {
        return projectStatus;
    }

    public void setProjectStatus(Integer projectStatus) {
        this.projectStatus = projectStatus;
    }
}
