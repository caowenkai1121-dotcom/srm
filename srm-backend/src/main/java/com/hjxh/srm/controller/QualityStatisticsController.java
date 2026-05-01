package com.hjxh.srm.controller;

import com.hjxh.srm.common.Result;
import com.hjxh.srm.dto.quality.QualityStatisticsQueryDTO;
import com.hjxh.srm.service.QualityStatisticsService;
import com.hjxh.srm.vo.quality.QualityStatisticsVO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质量统计分析控制器
 *
 * @author hjxh
 * @date 2024
 */
@RestController
@RequestMapping("/quality/statistics")
public class QualityStatisticsController {

    @Autowired
    private QualityStatisticsService qualityStatisticsService;

    /**
     * 质量综合统计
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/overall")
    public Result<QualityStatisticsVO> getOverallStatistics(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = qualityStatisticsService.getOverallStatistics(queryDTO);
        return Result.success(vo);
    }

    /**
     * 按供应商统计质量数据
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/by-supplier")
    public Result<List<QualityStatisticsVO>> getStatisticsBySupplier(QualityStatisticsQueryDTO queryDTO) {
        List<QualityStatisticsVO> list = qualityStatisticsService.getStatisticsBySupplier(queryDTO);
        return Result.success(list);
    }

    /**
     * 按品类统计质量数据
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/by-category")
    public Result<List<QualityStatisticsVO>> getStatisticsByCategory(QualityStatisticsQueryDTO queryDTO) {
        List<QualityStatisticsVO> list = qualityStatisticsService.getStatisticsByCategory(queryDTO);
        return Result.success(list);
    }

    /**
     * 按物料统计质量数据
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/by-material")
    public Result<List<QualityStatisticsVO>> getStatisticsByMaterial(QualityStatisticsQueryDTO queryDTO) {
        List<QualityStatisticsVO> list = qualityStatisticsService.getStatisticsByMaterial(queryDTO);
        return Result.success(list);
    }

    /**
     * 按时间周期统计趋势数据
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/by-period")
    public Result<List<QualityStatisticsVO>> getStatisticsByPeriod(QualityStatisticsQueryDTO queryDTO) {
        List<QualityStatisticsVO> list = qualityStatisticsService.getStatisticsByPeriod(queryDTO);
        return Result.success(list);
    }

    /**
     * 不良项分析
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/defect")
    public Result<QualityStatisticsVO> getDefectAnalysis(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = qualityStatisticsService.getDefectAnalysis(queryDTO);
        return Result.success(vo);
    }

    /**
     * 8D报告统计
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/8d-report")
    public Result<QualityStatisticsVO> get8DReportStatistics(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = qualityStatisticsService.get8DReportStatistics(queryDTO);
        return Result.success(vo);
    }

    /**
     * 客诉统计
     */
    @PreAuthorize("hasAuthority('quality:statistics')")
    @GetMapping("/complaint")
    public Result<QualityStatisticsVO> getComplaintStatistics(QualityStatisticsQueryDTO queryDTO) {
        QualityStatisticsVO vo = qualityStatisticsService.getComplaintStatistics(queryDTO);
        return Result.success(vo);
    }
}