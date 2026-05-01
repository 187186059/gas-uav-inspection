package com.ruoyi.uav.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import org.dromara.common.tenant.core.TenantEntity;

/**
 * 检测目标对象 uav_detection_target
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public class UavDetectionTarget extends TenantEntity
{
    private static final long serialVersionUID = 1L;

    /** 目标 ID */
    private Long targetId;

    /** 任务 ID */
    @Excel(name = "任务 ID")
    private Long taskId;

    /** 设备 ID */
    @Excel(name = "设备 ID")
    private Long deviceId;

    /** 目标类型 (pedestrian/people/truck/car/motor/...) */
    @Excel(name = "目标类型")
    private String targetType;

    /** 目标分类 (工人/车辆/...) */
    @Excel(name = "目标分类")
    private String targetClass;

    /** 置信度 */
    @Excel(name = "置信度")
    private BigDecimal confidence;

    /** 检测框 [x1,y1,x2,y2] */
    private String bbox;

    /** 截图 URL */
    @Excel(name = "截图 URL")
    private String imageUrl;

    /** 视频片段 URL */
    @Excel(name = "视频片段 URL")
    private String videoUrl;

    /** Qwen 确认 (0 未确认 1 确认 2 否定) */
    @Excel(name = "Qwen 确认")
    private String qwenConfirm;

    /** Qwen 推理结果 */
    private String qwenResult;

    /** 位置坐标 (String 表示，后续转换) */
    @Excel(name = "位置坐标")
    private String location;

    /** 海拔 (米) */
    @Excel(name = "海拔")
    private BigDecimal altitude;

    /** 完整 GeoJSON */
    private String geoJson;

    /** 检测时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "检测时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date detectionTime;

    /** 是否告警 (0 否 1 是) */
    @Excel(name = "是否告警")
    private String isAlert;

    /** 告警级别 (1 一般 2 重要 3 紧急) */
    @Excel(name = "告警级别")
    private String alertLevel;

    /** 告警状态 (0 未处理 1 处理中 2 已处理) */
    @Excel(name = "告警状态")
    private String alertStatus;

    /** 处理人 ID */
    @Excel(name = "处理人 ID")
    private Long handlerId;

    /** 处理人名称（非数据库字段） */
    private String handlerName;

    /** 处理时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;

    /** 处理结果 */
    private String handleResult;

    public void setTargetId(Long targetId) 
    {
        this.targetId = targetId;
    }

    public Long getTargetId() 
    {
        return targetId;
    }

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setDeviceId(Long deviceId) 
    {
        this.deviceId = deviceId;
    }

    public Long getDeviceId() 
    {
        return deviceId;
    }

    public void setTargetType(String targetType) 
    {
        this.targetType = targetType;
    }

    public String getTargetType() 
    {
        return targetType;
    }

    public void setTargetClass(String targetClass) 
    {
        this.targetClass = targetClass;
    }

    public String getTargetClass() 
    {
        return targetClass;
    }

    public void setConfidence(BigDecimal confidence) 
    {
        this.confidence = confidence;
    }

    public BigDecimal getConfidence() 
    {
        return confidence;
    }

    public void setBbox(String bbox) 
    {
        this.bbox = bbox;
    }

    public String getBbox() 
    {
        return bbox;
    }

    public void setImageUrl(String imageUrl) 
    {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() 
    {
        return imageUrl;
    }

    public void setVideoUrl(String videoUrl) 
    {
        this.videoUrl = videoUrl;
    }

    public String getVideoUrl() 
    {
        return videoUrl;
    }

    public void setQwenConfirm(String qwenConfirm) 
    {
        this.qwenConfirm = qwenConfirm;
    }

    public String getQwenConfirm() 
    {
        return qwenConfirm;
    }

    public void setQwenResult(String qwenResult) 
    {
        this.qwenResult = qwenResult;
    }

    public String getQwenResult() 
    {
        return qwenResult;
    }

    public void setLocation(String location) 
    {
        this.location = location;
    }

    public String getLocation() 
    {
        return location;
    }

    public void setAltitude(BigDecimal altitude) 
    {
        this.altitude = altitude;
    }

    public BigDecimal getAltitude() 
    {
        return altitude;
    }

    public void setGeoJson(String geoJson) 
    {
        this.geoJson = geoJson;
    }

    public String getGeoJson() 
    {
        return geoJson;
    }

    public void setDetectionTime(Date detectionTime) 
    {
        this.detectionTime = detectionTime;
    }

    public Date getDetectionTime() 
    {
        return detectionTime;
    }

    public void setIsAlert(String isAlert) 
    {
        this.isAlert = isAlert;
    }

    public String getIsAlert() 
    {
        return isAlert;
    }

    public void setAlertLevel(String alertLevel) 
    {
        this.alertLevel = alertLevel;
    }

    public String getAlertLevel() 
    {
        return alertLevel;
    }

    public void setAlertStatus(String alertStatus) 
    {
        this.alertStatus = alertStatus;
    }

    public String getAlertStatus() 
    {
        return alertStatus;
    }

    public void setHandlerId(Long handlerId) 
    {
        this.handlerId = handlerId;
    }

    public Long getHandlerId() 
    {
        return handlerId;
    }

    public String getHandlerName() 
    {
        return handlerName;
    }

    public void setHandlerName(String handlerName) 
    {
        this.handlerName = handlerName;
    }

    public void setHandleTime(Date handleTime) 
    {
        this.handleTime = handleTime;
    }

    public Date getHandleTime() 
    {
        return handleTime;
    }

    public void setHandleResult(String handleResult) 
    {
        this.handleResult = handleResult;
    }

    public String getHandleResult() 
    {
        return handleResult;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("targetId", getTargetId())
            .append("taskId", getTaskId())
            .append("deviceId", getDeviceId())
            .append("targetType", getTargetType())
            .append("targetClass", getTargetClass())
            .append("confidence", getConfidence())
            .append("bbox", getBbox())
            .append("imageUrl", getImageUrl())
            .append("videoUrl", getVideoUrl())
            .append("qwenConfirm", getQwenConfirm())
            .append("qwenResult", getQwenResult())
            .append("location", getLocation())
            .append("altitude", getAltitude())
            .append("geoJson", getGeoJson())
            .append("detectionTime", getDetectionTime())
            .append("isAlert", getIsAlert())
            .append("alertLevel", getAlertLevel())
            .append("alertStatus", getAlertStatus())
            .append("handlerId", getHandlerId())
            .append("handlerName", getHandlerName())
            .append("handleTime", getHandleTime())
            .append("handleResult", getHandleResult())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
