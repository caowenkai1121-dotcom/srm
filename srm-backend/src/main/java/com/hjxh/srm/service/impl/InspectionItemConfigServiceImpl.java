package com.hjxh.srm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjxh.srm.entity.InspectionItemConfig;
import com.hjxh.srm.mapper.InspectionItemConfigMapper;
import com.hjxh.srm.service.InspectionItemConfigService;
import com.hjxh.srm.vo.quality.IncomingInspectionItemVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 检验项目配置服务实现
 *
 * @author hjxh
 * @date 2024
 */
@Service
public class InspectionItemConfigServiceImpl extends ServiceImpl<InspectionItemConfigMapper, InspectionItemConfig> implements InspectionItemConfigService {

    @Override
    public List<InspectionItemConfig> listByCategoryId(Long categoryId) {
        LambdaQueryWrapper<InspectionItemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionItemConfig::getCategoryId, categoryId);
        wrapper.eq(InspectionItemConfig::getStatus, 1);
        wrapper.eq(InspectionItemConfig::getDeleted, 0);
        wrapper.orderByAsc(InspectionItemConfig::getSortOrder);
        return list(wrapper);
    }

    @Override
    public List<InspectionItemConfig> listByMaterialId(Long materialId) {
        // 根据物料关联的品类查询检验项目
        // 这里简化处理，实际需要关联查询物料表获取品类ID
        LambdaQueryWrapper<InspectionItemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionItemConfig::getStatus, 1);
        wrapper.eq(InspectionItemConfig::getDeleted, 0);
        wrapper.orderByAsc(InspectionItemConfig::getSortOrder);
        return list(wrapper);
    }

    @Override
    public List<IncomingInspectionItemVO> getItemConfigDetailList(Long categoryId) {
        List<InspectionItemConfig> configs = listByCategoryId(categoryId);
        List<IncomingInspectionItemVO> voList = new ArrayList<>();

        for (InspectionItemConfig config : configs) {
            IncomingInspectionItemVO vo = new IncomingInspectionItemVO();
            BeanUtils.copyProperties(config, vo);
            vo.setItemConfigId(config.getId());
            vo.setItemName(config.getItemName());
            vo.setStandardValue(config.getStandardValue());
            vo.setUpperLimit(config.getUpperLimit());
            vo.setLowerLimit(config.getLowerLimit());
            vo.setIsKey(config.getIsKey());
            vo.setItemTypeName(getItemTypeName(config.getItemType()));
            voList.add(vo);
        }

        return voList;
    }

    private String getItemTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "外观检验";
            case 2: return "尺寸检验";
            case 3: return "功能检验";
            case 4: return "性能检验";
            case 5: return "化学检验";
            case 6: return "其他";
            default: return "";
        }
    }
}