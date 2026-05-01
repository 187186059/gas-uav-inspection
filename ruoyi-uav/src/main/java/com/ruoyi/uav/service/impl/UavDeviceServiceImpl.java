package com.ruoyi.uav.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.uav.domain.UavDevice;
import com.ruoyi.uav.mapper.UavDeviceMapper;
import com.ruoyi.uav.service.IUavDeviceService;

/**
 * 无人机设备 Service 业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@Service
public class UavDeviceServiceImpl implements IUavDeviceService 
{
    @Autowired
    private UavDeviceMapper uavDeviceMapper;

    /**
     * 查询无人机设备
     * 
     * @param deviceId 无人机设备 ID
     * @return 无人机设备
     */
    @Override
    public UavDevice selectUavDeviceById(Long deviceId)
    {
        return uavDeviceMapper.selectUavDeviceById(deviceId);
    }

    /**
     * 查询无人机设备列表
     * 
     * @param uavDevice 无人机设备
     * @return 无人机设备
     */
    @Override
    public List<UavDevice> selectUavDeviceList(UavDevice uavDevice)
    {
        return uavDeviceMapper.selectUavDeviceList(uavDevice);
    }

    /**
     * 新增无人机设备
     * 
     * @param uavDevice 无人机设备
     * @return 结果
     */
    @Override
    public int insertUavDevice(UavDevice uavDevice)
    {
        return uavDeviceMapper.insertUavDevice(uavDevice);
    }

    /**
     * 修改无人机设备
     * 
     * @param uavDevice 无人机设备
     * @return 结果
     */
    @Override
    public int updateUavDevice(UavDevice uavDevice)
    {
        return uavDeviceMapper.updateUavDevice(uavDevice);
    }

    /**
     * 批量删除无人机设备
     * 
     * @param deviceIds 需要删除的无人机设备 ID
     * @return 结果
     */
    @Override
    public int deleteUavDeviceByIds(Long[] deviceIds)
    {
        return uavDeviceMapper.deleteUavDeviceByIds(deviceIds);
    }

    /**
     * 删除无人机设备信息
     * 
     * @param deviceId 无人机设备 ID
     * @return 结果
     */
    @Override
    public int deleteUavDeviceById(Long deviceId)
    {
        return uavDeviceMapper.deleteUavDeviceById(deviceId);
    }
}
