package com.ruoyi.uav.service;

import java.util.List;
import com.ruoyi.uav.domain.UavInspectionReport;

/**
 * 巡检报告 Service 接口
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public interface IUavInspectionReportService 
{
    /**
     * 查询巡检报告
     * 
     * @param reportId 巡检报告 ID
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
     * 批量删除巡检报告
     * 
     * @param reportIds 需要删除的巡检报告 ID
     * @return 结果
     */
    public int deleteUavInspectionReportByIds(Long[] reportIds);

    /**
     * 删除巡检报告信息
     * 
     * @param reportId 巡检报告 ID
     * @return 结果
     */
    public int deleteUavInspectionReportById(Long reportId);

    /**
     * 生成巡检报告
     * 
     * @param taskId 任务 ID
     * @return 报告 ID
     */
    public Long generateReport(Long taskId);

    /**
     * 发布巡检报告
     * 
     * @param reportId 报告 ID
     * @return 结果
     */
    public int publishReport(Long reportId);
}
