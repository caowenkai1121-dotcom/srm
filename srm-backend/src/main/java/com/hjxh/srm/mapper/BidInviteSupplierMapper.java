package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidInviteSupplier;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 招标邀请供应商Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidInviteSupplierMapper extends BaseMapper<BidInviteSupplier> {

    /**
     * 根据项目ID查询邀请供应商列表
     */
    List<BidInviteSupplier> selectByProjectId(@Param("projectId") Long projectId);

    /**
     * 批量插入邀请供应商
     */
    int batchInsert(@Param("list") List<BidInviteSupplier> list);

    /**
     * 根据项目ID和供应商ID查询
     */
    BidInviteSupplier selectByProjectAndSupplier(@Param("projectId") Long projectId, @Param("supplierId") Long supplierId);
}
