package com.hjxh.srm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

/**
 * 供应商资质实体
 *
 * @author hjxh
 * @date 2024
 */
@TableName("supplier_qualification")
public class SupplierQualification extends BaseEntity {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 资质名称
     */
    private String qualificationName;

    /**
     * 资质类型
     */
    private String qualificationType;

    /**
     * 证书编号
     */
    private String certificateNo;

    /**
     * 发证日期
     */
    private LocalDate issueDate;

    /**
     * 到期日期
     */
    private LocalDate expiryDate;

    /**
     * 发证机关
     */
    private String issueAuthority;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getQualificationName() {
        return qualificationName;
    }

    public void setQualificationName(String qualificationName) {
        this.qualificationName = qualificationName;
    }

    public String getQualificationType() {
        return qualificationType;
    }

    public void setQualificationType(String qualificationType) {
        this.qualificationType = qualificationType;
    }

    public String getCertificateNo() {
        return certificateNo;
    }

    public void setCertificateNo(String certificateNo) {
        this.certificateNo = certificateNo;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getIssueAuthority() {
        return issueAuthority;
    }

    public void setIssueAuthority(String issueAuthority) {
        this.issueAuthority = issueAuthority;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
