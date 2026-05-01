package com.ruoyi.uav.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import org.dromara.common.tenant.core.TenantEntity;

/**
 * 无人机设备对象 uav_device
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public class UavDevice extends TenantEntity
{
    private static final long serialVersionUID = 1L;

    /** 设备 ID */
    private Long deviceId;

    /** 设备名称 */
    @Excel(name = "设备名称")
    private String deviceName;

    /** 设备序列号 */
    @Excel(name = "设备序列号")
    private String deviceSn;

    /** 设备类型 (fixed_wing/multi_rotor/unmanned_vehicle) */
    @Excel(name = "设备类型")
    private String deviceType;

    /** 厂商 */
    @Excel(name = "厂商")
    private String manufacturer;

    /** 型号 */
    @Excel(name = "型号")
    private String model;

    /** 状态 (0 正常 1 停用) */
    @Excel(name = "状态")
    private String status;

    /** 边缘盒子类型 */
    @Excel(name = "边缘盒子类型")
    private String edgeBoxType;

    /** 边缘盒子 IP */
    @Excel(name = "边缘盒子 IP")
    private String edgeBoxIp;

    /** 相机类型 (visible/infrared/dual) */
    @Excel(name = "相机类型")
    private String cameraType;

    /** GPS enabled (0 否 1 是) */
    @Excel(name = "GPS enabled")
    private String gpsEnabled;

    /** 电池容量 (mAh) */
    @Excel(name = "电池容量")
    private BigDecimal batteryCapacity;

    /** 最大飞行时长 (分钟) */
    @Excel(name = "最大飞行时长")
    private Integer maxFlightTime;

    /** 购买日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "购买日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date purchaseDate;

    /** 保修截止日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "保修截止日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date warrantyDate;

    public void setDeviceId(Long deviceId) 
    {
        this.deviceId = deviceId;
    }

    public Long getDeviceId() 
    {
        return deviceId;
    }

    public void setDeviceName(String deviceName) 
    {
        this.deviceName = deviceName;
    }

    public String getDeviceName() 
    {
        return deviceName;
    }

    public void setDeviceSn(String deviceSn) 
    {
        this.deviceSn = deviceSn;
    }

    public String getDeviceSn() 
    {
        return deviceSn;
    }

    public void setDeviceType(String deviceType) 
    {
        this.deviceType = deviceType;
    }

    public String getDeviceType() 
    {
        return deviceType;
    }

    public void setManufacturer(String manufacturer) 
    {
        this.manufacturer = manufacturer;
    }

    public String getManufacturer() 
    {
        return manufacturer;
    }

    public void setModel(String model) 
    {
        this.model = model;
    }

    public String getModel() 
    {
        return model;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setEdgeBoxType(String edgeBoxType) 
    {
        this.edgeBoxType = edgeBoxType;
    }

    public String getEdgeBoxType() 
    {
        return edgeBoxType;
    }

    public void setEdgeBoxIp(String edgeBoxIp) 
    {
        this.edgeBoxIp = edgeBoxIp;
    }

    public String getEdgeBoxIp() 
    {
        return edgeBoxIp;
    }

    public void setCameraType(String cameraType) 
    {
        this.cameraType = cameraType;
    }

    public String getCameraType() 
    {
        return cameraType;
    }

    public void setGpsEnabled(String gpsEnabled) 
    {
        this.gpsEnabled = gpsEnabled;
    }

    public String getGpsEnabled() 
    {
        return gpsEnabled;
    }

    public void setBatteryCapacity(BigDecimal batteryCapacity) 
    {
        this.batteryCapacity = batteryCapacity;
    }

    public BigDecimal getBatteryCapacity() 
    {
        return batteryCapacity;
    }

    public void setMaxFlightTime(Integer maxFlightTime) 
    {
        this.maxFlightTime = maxFlightTime;
    }

    public Integer getMaxFlightTime() 
    {
        return maxFlightTime;
    }

    public void setPurchaseDate(Date purchaseDate) 
    {
        this.purchaseDate = purchaseDate;
    }

    public Date getPurchaseDate() 
    {
        return purchaseDate;
    }

    public void setWarrantyDate(Date warrantyDate) 
    {
        this.warrantyDate = warrantyDate;
    }

    public Date getWarrantyDate() 
    {
        return warrantyDate;
    }

    public void setRemark(String remark) 
    {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("deviceId", getDeviceId())
            .append("deviceName", getDeviceName())
            .append("deviceSn", getDeviceSn())
            .append("deviceType", getDeviceType())
            .append("manufacturer", getManufacturer())
            .append("model", getModel())
            .append("status", getStatus())
            .append("edgeBoxType", getEdgeBoxType())
            .append("edgeBoxIp", getEdgeBoxIp())
            .append("cameraType", getCameraType())
            .append("gpsEnabled", getGpsEnabled())
            .append("batteryCapacity", getBatteryCapacity())
            .append("maxFlightTime", getMaxFlightTime())
            .append("purchaseDate", getPurchaseDate())
            .append("warrantyDate", getWarrantyDate())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
