package com.ruoyi.uav.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import org.dromara.common.tenant.core.TenantEntity;

/**
 * 巡检任务对象 uav_inspection_task
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public class UavInspectionTask extends TenantEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务 ID */
    private Long taskId;

    /** 任务名称 */
    @Excel(name = "任务名称")
    private String taskName;

    /** 任务类型 (regular/temporary/emergency) */
    @Excel(name = "任务类型")
    private String taskType;

    /** 状态 (0 待执行 1 执行中 2 已完成 3 已取消) */
    @Excel(name = "状态")
    private String taskStatus;

    /** 设备 ID */
    @Excel(name = "设备 ID")
    private Long deviceId;

    /** 设备名称（非数据库字段） */
    private String deviceName;

    /** 区域编码 */
    @Excel(name = "区域编码")
    private String areaCode;

    /** 区域名称 */
    @Excel(name = "区域名称")
    private String areaName;

    /** 航点坐标 (GeoJSON) */
    private String routeWaypoints;

    /** 飞行高度 (米) */
    @Excel(name = "飞行高度")
    private BigDecimal flightHeight;

    /** 飞行速度 (m/s) */
    @Excel(name = "飞行速度")
    private BigDecimal flightSpeed;

    /** 检测配置 (YOLO 类别/置信度/Qwen 提示词) */
    private String detectionConfig;

    /** 计划开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "计划开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 计划结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "计划结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 实际开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualStartTime;

    /** 实际结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actualEndTime;

    /** 操作员 ID */
    @Excel(name = "操作员 ID")
    private Long operatorId;

    /** 操作员名称（非数据库字段） */
    private String operatorName;

    /** 优先级 (1 低 2 中 3 高) */
    @Excel(name = "优先级")
    private Integer priority;

    /** PowerJob 任务 ID */
    @Excel(name = "PowerJob 任务 ID")
    private Long powerjobId;

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setTaskName(String taskName) 
    {
        this.taskName = taskName;
    }

    public String getTaskName() 
    {
        return taskName;
    }

    public void setTaskType(String taskType) 
    {
        this.taskType = taskType;
    }

    public String getTaskType() 
    {
        return taskType;
    }

    public void setTaskStatus(String taskStatus) 
    {
        this.taskStatus = taskStatus;
    }

    public String getTaskStatus() 
    {
        return taskStatus;
    }

    public void setDeviceId(Long deviceId) 
    {
        this.deviceId = deviceId;
    }

    public Long getDeviceId() 
    {
        return deviceId;
    }

    public String getDeviceName() 
    {
        return deviceName;
    }

    public void setDeviceName(String deviceName) 
    {
        this.deviceName = deviceName;
    }

    public void setAreaCode(String areaCode) 
    {
        this.areaCode = areaCode;
    }

    public String getAreaCode() 
    {
        return areaCode;
    }

    public void setAreaName(String areaName) 
    {
        this.areaName = areaName;
    }

    public String getAreaName() 
    {
        return areaName;
    }

    public void setRouteWaypoints(String routeWaypoints) 
    {
        this.routeWaypoints = routeWaypoints;
    }

    public String getRouteWaypoints() 
    {
        return routeWaypoints;
    }

    public void setFlightHeight(BigDecimal flightHeight) 
    {
        this.flightHeight = flightHeight;
    }

    public BigDecimal getFlightHeight() 
    {
        return flightHeight;
    }

    public void setFlightSpeed(BigDecimal flightSpeed) 
    {
        this.flightSpeed = flightSpeed;
    }

    public BigDecimal getFlightSpeed() 
    {
        return flightSpeed;
    }

    public void setDetectionConfig(String detectionConfig) 
    {
        this.detectionConfig = detectionConfig;
    }

    public String getDetectionConfig() 
    {
        return detectionConfig;
    }

    public void setStartTime(Date startTime) 
    {
        this.startTime = startTime;
    }

    public Date getStartTime() 
    {
        return startTime;
    }

    public void setEndTime(Date endTime) 
    {
        this.endTime = endTime;
    }

    public Date getEndTime() 
    {
        return endTime;
    }

    public void setActualStartTime(Date actualStartTime) 
    {
        this.actualStartTime = actualStartTime;
    }

    public Date getActualStartTime() 
    {
        return actualStartTime;
    }

    public void setActualEndTime(Date actualEndTime) 
    {
        this.actualEndTime = actualEndTime;
    }

    public Date getActualEndTime() 
    {
        return actualEndTime;
    }

    public void setOperatorId(Long operatorId) 
    {
        this.operatorId = operatorId;
    }

    public Long getOperatorId() 
    {
        return operatorId;
    }

    public String getOperatorName() 
    {
        return operatorName;
    }

    public void setOperatorName(String operatorName) 
    {
        this.operatorName = operatorName;
    }

    public void setPriority(Integer priority) 
    {
        this.priority = priority;
    }

    public Integer getPriority() 
    {
        return priority;
    }

    public void setPowerjobId(Long powerjobId) 
    {
        this.powerjobId = powerjobId;
    }

    public Long getPowerjobId() 
    {
        return powerjobId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("taskId", getTaskId())
            .append("taskName", getTaskName())
            .append("taskType", getTaskType())
            .append("taskStatus", getTaskStatus())
            .append("deviceId", getDeviceId())
            .append("deviceName", getDeviceName())
            .append("areaCode", getAreaCode())
            .append("areaName", getAreaName())
            .append("routeWaypoints", getRouteWaypoints())
            .append("flightHeight", getFlightHeight())
            .append("flightSpeed", getFlightSpeed())
            .append("detectionConfig", getDetectionConfig())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("actualStartTime", getActualStartTime())
            .append("actualEndTime", getActualEndTime())
            .append("operatorId", getOperatorId())
            .append("operatorName", getOperatorName())
            .append("priority", getPriority())
            .append("powerjobId", getPowerjobId())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
