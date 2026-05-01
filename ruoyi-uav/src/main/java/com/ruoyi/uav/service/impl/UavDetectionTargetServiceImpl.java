package com.ruoyi.uav.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.uav.domain.UavDetectionTarget;
import com.ruoyi.uav.mapper.UavDetectionTargetMapper;
import com.ruoyi.uav.service.IUavDetectionTargetService;

/**
 * 检测目标 Service 业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@Service
public class UavDetectionTargetServiceImpl implements IUavDetectionTargetService 
{
    @Autowired
    private UavDetectionTargetMapper uavDetectionTargetMapper;

    /**
     * 查询检测目标
     * 
     * @param targetId 检测目标 ID
     * @return 检测目标
     */
    @Override
    public UavDetectionTarget selectUavDetectionTargetById(Long targetId)
    {
        return uavDetectionTargetMapper.selectUavDetectionTargetById(targetId);
    }

    /**
     * 查询检测目标列表
     * 
     * @param uavDetectionTarget 检测目标
     * @return 检测目标
     */
    @Override
    public List<UavDetectionTarget> selectUavDetectionTargetList(UavDetectionTarget uavDetectionTarget)
    {
        return uavDetectionTargetMapper.selectUavDetectionTargetList(uavDetectionTarget);
    }

    /**
     * 新增检测目标
     * 
     * @param uavDetectionTarget 检测目标
     * @return 结果
     */
    @Override
    public int insertUavDetectionTarget(UavDetectionTarget uavDetectionTarget)
    {
        return uavDetectionTargetMapper.insertUavDetectionTarget(uavDetectionTarget);
    }

    /**
     * 修改检测目标
     * 
     * @param uavDetectionTarget 检测目标
     * @return 结果
     */
    @Override
    public int updateUavDetectionTarget(UavDetectionTarget uavDetectionTarget)
    {
        return uavDetectionTargetMapper.updateUavDetectionTarget(uavDetectionTarget);
    }

    /**
     * 批量删除检测目标
     * 
     * @param targetIds 需要删除的检测目标 ID
     * @return 结果
     */
    @Override
    public int deleteUavDetectionTargetByIds(Long[] targetIds)
    {
        return uavDetectionTargetMapper.deleteUavDetectionTargetByIds(targetIds);
    }

    /**
     * 删除检测目标信息
     * 
     * @param targetId 检测目标 ID
     * @return 结果
     */
    @Override
    public int deleteUavDetectionTargetById(Long targetId)
    {
        return uavDetectionTargetMapper.deleteUavDetectionTargetById(targetId);
    }

    /**
     * 确认检测目标
     * 
     * @param targetId 目标 ID
     * @param confirmed 确认状态 (1 确认 2 否定)
     * @param qwenResult Qwen 推理结果
     * @return 结果
     */
    @Override
    public int confirmTarget(Long targetId, String confirmed, String qwenResult)
    {
        UavDetectionTarget target = uavDetectionTargetMapper.selectUavDetectionTargetById(targetId);
        if (target == null)
        {
            throw new RuntimeException("目标不存在");
        }
        target.setQwenConfirm(confirmed);
        target.setQwenResult(qwenResult);
        return uavDetectionTargetMapper.updateUavDetectionTarget(target);
    }

    /**
     * 处理告警
     * 
     * @param targetId 目标 ID
     * @param alertStatus 告警状态
     * @param handleResult 处理结果
     * @return 结果
     */
    @Override
    public int handleAlert(Long targetId, String alertStatus, String handleResult)
    {
        UavDetectionTarget target = uavDetectionTargetMapper.selectUavDetectionTargetById(targetId);
        if (target == null)
        {
            throw new RuntimeException("目标不存在");
        }
        target.setAlertStatus(alertStatus);
        target.setHandleResult(handleResult);
        target.setHandleTime(new Date());
        return uavDetectionTargetMapper.updateUavDetectionTarget(target);
    }
}
