package com.ruoyi.uav.service;

import java.util.List;
import com.ruoyi.uav.domain.UavDevice;

/**
 * 无人机设备Service接口
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public interface IUavDeviceService 
{
    /**
     * 查询无人机设备
     * 
     * @param deviceId 无人机设备 ID
     * @return 无人机设备
     */
    public UavDevice selectUavDeviceById(Long deviceId);

    /**
     * 查询无人机设备列表
     * 
     * @param uavDevice 无人机设备
     * @return 无人机设备集合
     */
    public List<UavDevice> selectUavDeviceList(UavDevice uavDevice);

    /**
     * 新增无人机设备
     * 
     * @param uavDevice 无人机设备
     * @return 结果
     */
    public int insertUavDevice(UavDevice uavDevice);

    /**
     * 修改无人机设备
     * 
     * @param uavDevice 无人机设备
     * @return 结果
     */
    public int updateUavDevice(UavDevice uavDevice);

    /**
     * 批量删除无人机设备
     * 
     * @param deviceIds 需要删除的无人机设备 ID
     * @return 结果
     */
    public int deleteUavDeviceByIds(Long[] deviceIds);

    /**
     * 删除无人机设备信息
     * 
     * @param deviceId 无人机设备 ID
     * @return 结果
     */
    public int deleteUavDeviceById(Long deviceId);
}
