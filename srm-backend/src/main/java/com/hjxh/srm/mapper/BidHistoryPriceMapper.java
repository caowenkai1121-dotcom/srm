package com.hjxh.srm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjxh.srm.entity.BidHistoryPrice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 招标历史价格Mapper
 *
 * @author hjxh
 * @date 2026
 */
@Mapper
public interface BidHistoryPriceMapper extends BaseMapper<BidHistoryPrice> {

    /**
     * 根据物料编码查询历史价格
     */
    List<BidHistoryPrice> selectByItemCode(@Param("itemCode") String itemCode);

    /**
     * 根据物料名称模糊查询历史价格
     */
    List<BidHistoryPrice> selectByItemName(@Param("itemName") String itemName);

    /**
     * 批量插入历史价格
     */
    int batchInsert(@Param("list") List<BidHistoryPrice> list);
}
