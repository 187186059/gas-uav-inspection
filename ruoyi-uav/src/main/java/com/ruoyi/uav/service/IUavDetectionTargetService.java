package com.ruoyi.uav.service;

import java.util.List;
import com.ruoyi.uav.domain.UavDetectionTarget;

/**
 * 检测目标 Service 接口
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public interface IUavDetectionTargetService 
{
    /**
     * 查询检测目标
     * 
     * @param targetId 检测目标 ID
     * @return 检测目标
     */
    public UavDetectionTarget selectUavDetectionTargetById(Long targetId);

    /**
     * 查询检测目标列表
     * 
     * @param uavDetectionTarget 检测目标
     * @return 检测目标集合
     */
    public List<UavDetectionTarget> selectUavDetectionTargetList(UavDetectionTarget uavDetectionTarget);

    /**
     * 新增检测目标
     * 
     * @param uavDetectionTarget 检测目标
     * @return 结果
     */
    public int insertUavDetectionTarget(UavDetectionTarget uavDetectionTarget);

    /**
     * 修改检测目标
     * 
     * @param uavDetectionTarget 检测目标
     * @return 结果
     */
    public int updateUavDetectionTarget(UavDetectionTarget uavDetectionTarget);

    /**
     * 批量删除检测目标
     * 
     * @param targetIds 需要删除的检测目标 ID
     * @return 结果
     */
    public int deleteUavDetectionTargetByIds(Long[] targetIds);

    /**
     * 删除检测目标信息
     * 
     * @param targetId 检测目标 ID
     * @return 结果
     */
    public int deleteUavDetectionTargetById(Long targetId);

    /**
     * 确认检测目标
     * 
     * @param targetId 目标 ID
     * @param confirmed 确认状态 (1 确认 2 否定)
     * @param qwenResult Qwen 推理结果
     * @return 结果
     */
    public int confirmTarget(Long targetId, String confirmed, String qwenResult);

    /**
     * 处理告警
     * 
     * @param targetId 目标 ID
     * @param alertStatus 告警状态
     * @param handleResult 处理结果
     * @return 结果
     */
    public int handleAlert(Long targetId, String alertStatus, String handleResult);
}
