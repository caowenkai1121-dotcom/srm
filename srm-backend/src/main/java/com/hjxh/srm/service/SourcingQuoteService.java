package com.hjxh.srm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjxh.srm.common.PageResult;
import com.hjxh.srm.dto.sourcing.SourcingQuoteQueryDTO;
import com.hjxh.srm.dto.sourcing.SourcingQuoteSaveDTO;
import com.hjxh.srm.entity.SourcingQuote;
import com.hjxh.srm.vo.sourcing.SourcingQuoteVO;

import java.util.List;

/**
 * 供应商报价服务接口
 *
 * @author hjxh
 * @date 2026
 */
public interface SourcingQuoteService extends IService<SourcingQuote> {

    /**
     * 分页查询报价列表
     */
    PageResult<SourcingQuoteVO> queryPage(SourcingQuoteQueryDTO query);

    /**
     * 根据ID查询报价详情
     */
    SourcingQuoteVO getDetailById(Long id);

    /**
     * 保存报价
     */
    void saveQuote(SourcingQuoteSaveDTO dto);

    /**
     * 更新报价
     */
    void updateQuote(SourcingQuoteSaveDTO dto);

    /**
     * 提交报价
     */
    void submitQuote(Long id);

    /**
     * 撤回报价
     */
    void withdrawQuote(Long id);

    /**
     * 审核报价
     */
    void auditQuote(Long id, Integer status, String remark);

    /**
     * 获取询价单的所有报价
     */
    List<SourcingQuoteVO> listByInquiryId(Long inquiryId);

    /**
     * 获取供应商的报价列表
     */
    List<SourcingQuoteVO> listBySupplierId(Long supplierId);

    /**
     * 获取供应商对指定询价单的报价
     */
    SourcingQuoteVO getSupplierQuote(Long inquiryId, Long supplierId);
}
