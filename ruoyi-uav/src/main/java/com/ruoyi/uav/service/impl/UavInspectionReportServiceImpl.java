package com.ruoyi.uav.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.uav.domain.UavInspectionReport;
import com.ruoyi.uav.mapper.UavInspectionReportMapper;
import com.ruoyi.uav.service.IUavInspectionReportService;

/**
 * 巡检报告 Service 业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@Service
public class UavInspectionReportServiceImpl implements IUavInspectionReportService 
{
    @Autowired
    private UavInspectionReportMapper uavInspectionReportMapper;

    /**
     * 查询巡检报告
     * 
     * @param reportId 巡检报告 ID
     * @return 巡检报告
     */
    @Override
    public UavInspectionReport selectUavInspectionReportById(Long reportId)
    {
        return uavInspectionReportMapper.selectUavInspectionReportById(reportId);
    }

    /**
     * 查询巡检报告列表
     * 
     * @param uavInspectionReport 巡检报告
     * @return 巡检报告
     */
    @Override
    public List<UavInspectionReport> selectUavInspectionReportList(UavInspectionReport uavInspectionReport)
    {
        return uavInspectionReportMapper.selectUavInspectionReportList(uavInspectionReport);
    }

    /**
     * 新增巡检报告
     * 
     * @param uavInspectionReport 巡检报告
     * @return 结果
     */
    @Override
    public int insertUavInspectionReport(UavInspectionReport uavInspectionReport)
    {
        return uavInspectionReportMapper.insertUavInspectionReport(uavInspectionReport);
    }

    /**
     * 修改巡检报告
     * 
     * @param uavInspectionReport 巡检报告
     * @return 结果
     */
    @Override
    public int updateUavInspectionReport(UavInspectionReport uavInspectionReport)
    {
        return uavInspectionReportMapper.updateUavInspectionReport(uavInspectionReport);
    }

    /**
     * 批量删除巡检报告
     * 
     * @param reportIds 需要删除的巡检报告 ID
     * @return 结果
     */
    @Override
    public int deleteUavInspectionReportByIds(Long[] reportIds)
    {
        return uavInspectionReportMapper.deleteUavInspectionReportByIds(reportIds);
    }

    /**
     * 删除巡检报告信息
     * 
     * @param reportId 巡检报告 ID
     * @return 结果
     */
    @Override
    public int deleteUavInspectionReportById(Long reportId)
    {
        return uavInspectionReportMapper.deleteUavInspectionReportById(reportId);
    }

    /**
     * 生成巡检报告
     * 
     * @param taskId 任务 ID
     * @return 报告 ID
     */
    @Override
    public Long generateReport(Long taskId)
    {
        // 创建新报告
        UavInspectionReport report = new UavInspectionReport();
        report.setTaskId(taskId);
        report.setReportName("巡检报告_" + taskId + "_" + System.currentTimeMillis());
        report.setReportStatus("0"); // 生成中
        report.setGenerateTime(new Date());
        
        uavInspectionReportMapper.insertUavInspectionReport(report);
        return report.getReportId();
    }

    /**
     * 发布巡检报告
     * 
     * @param reportId 报告 ID
     * @return 结果
     */
    @Override
    public int publishReport(Long reportId)
    {
        UavInspectionReport report = uavInspectionReportMapper.selectUavInspectionReportById(reportId);
        if (report == null)
        {
            throw new RuntimeException("报告不存在");
        }
        report.setReportStatus("2"); // 已发布
        report.setPublishTime(new Date());
        return uavInspectionReportMapper.updateUavInspectionReport(report);
    }
}
