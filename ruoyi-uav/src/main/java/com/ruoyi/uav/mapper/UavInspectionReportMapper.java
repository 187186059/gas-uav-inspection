package com.ruoyi.uav.mapper;

import java.util.List;
import com.ruoyi.uav.domain.UavInspectionReport;

/**
 * 巡检报告Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public interface UavInspectionReportMapper 
{
    /**
     * 查询巡检报告
     * 
     * @param reportId 巡检报告ID
     * @return 巡检报告
     */
    public UavInspectionReport selectUavInspectionReportById(Long reportId);

    /**
     * 查询巡检报告列表
     * 
     * @param uavInspectionReport 巡检报告
     * @return 巡检报告集合
     */
    public List<UavInspectionReport> selectUavInspectionReportList(UavInspectionReport uavInspectionReport);

    /**
     * 新增巡检报告
     * 
     * @param uavInspectionReport 巡检报告
     * @return 结果
     */
    public int insertUavInspectionReport(UavInspectionReport uavInspectionReport);

    /**
     * 修改巡检报告
     * 
     * @param uavInspectionReport 巡检报告
     * @return 结果
     */
    public int updateUavInspectionReport(UavInspectionReport uavInspectionReport);

    /**
     * 删除巡检报告
     * 
     * @param reportId 巡检报告ID
     * @return 结果
     */
    public int deleteUavInspectionReportById(Long reportId);

    /**
     * 批量删除巡检报告
     * 
     * @param reportIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteUavInspectionReportByIds(Long[] reportIds);
    
    /**
     * 根据任务ID查询巡检报告
     * 
     * @param taskId 任务ID
     * @return 巡检报告
     */
    public UavInspectionReport selectUavInspectionReportByTaskId(Long taskId);
}