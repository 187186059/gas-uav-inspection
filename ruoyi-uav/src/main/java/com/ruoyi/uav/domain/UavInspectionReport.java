package com.ruoyi.uav.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import org.dromara.common.tenant.core.TenantEntity;

/**
 * 巡检报告对象 uav_inspection_report
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public class UavInspectionReport extends TenantEntity
{
    private static final long serialVersionUID = 1L;

    /** 报告 ID */
    private Long reportId;

    /** 任务 ID */
    @Excel(name = "任务 ID")
    private Long taskId;

    /** 报告名称 */
    @Excel(name = "报告名称")
    private String reportName;

    /** 报告类型 (daily/weekly/monthly/special) */
    @Excel(name = "报告类型")
    private String reportType;

    /** 状态 (0 生成中 1 已完成 2 已发布) */
    @Excel(name = "状态")
    private String reportStatus;

    /** 报告文件 URL */
    @Excel(name = "报告文件 URL")
    private String reportUrl;

    /** 检测目标总数 */
    @Excel(name = "检测目标总数")
    private Integer totalTargets;

    /** 确认目标数 */
    @Excel(name = "确认目标数")
    private Integer confirmedTargets;

    /** 告警数量 */
    @Excel(name = "告警数量")
    private Integer alertCount;

    /** 统计数据 */
    private String statistics;

    /** 生成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date generateTime;

    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date publishTime;

    public void setReportId(Long reportId) 
    {
        this.reportId = reportId;
    }

    public Long getReportId() 
    {
        return reportId;
    }

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setReportName(String reportName) 
    {
        this.reportName = reportName;
    }

    public String getReportName() 
    {
        return reportName;
    }

    public void setReportType(String reportType) 
    {
        this.reportType = reportType;
    }

    public String getReportType() 
    {
        return reportType;
    }

    public void setReportStatus(String reportStatus) 
    {
        this.reportStatus = reportStatus;
    }

    public String getReportStatus() 
    {
        return reportStatus;
    }

    public void setReportUrl(String reportUrl) 
    {
        this.reportUrl = reportUrl;
    }

    public String getReportUrl() 
    {
        return reportUrl;
    }

    public void setTotalTargets(Integer totalTargets) 
    {
        this.totalTargets = totalTargets;
    }

    public Integer getTotalTargets() 
    {
        return totalTargets;
    }

    public void setConfirmedTargets(Integer confirmedTargets) 
    {
        this.confirmedTargets = confirmedTargets;
    }

    public Integer getConfirmedTargets() 
    {
        return confirmedTargets;
    }

    public void setAlertCount(Integer alertCount) 
    {
        this.alertCount = alertCount;
    }

    public Integer getAlertCount() 
    {
        return alertCount;
    }

    public void setStatistics(String statistics) 
    {
        this.statistics = statistics;
    }

    public String getStatistics() 
    {
        return statistics;
    }

    public void setGenerateTime(Date generateTime) 
    {
        this.generateTime = generateTime;
    }

    public Date getGenerateTime() 
    {
        return generateTime;
    }

    public void setPublishTime(Date publishTime) 
    {
        this.publishTime = publishTime;
    }

    public Date getPublishTime() 
    {
        return publishTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("reportId", getReportId())
            .append("taskId", getTaskId())
            .append("reportName", getReportName())
            .append("reportType", getReportType())
            .append("reportStatus", getReportStatus())
            .append("reportUrl", getReportUrl())
            .append("totalTargets", getTotalTargets())
            .append("confirmedTargets", getConfirmedTargets())
            .append("alertCount", getAlertCount())
            .append("statistics", getStatistics())
            .append("generateTime", getGenerateTime())
            .append("publishTime", getPublishTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("delFlag", getDelFlag())
            .toString();
    }
}
