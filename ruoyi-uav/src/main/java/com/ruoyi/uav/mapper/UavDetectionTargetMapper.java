package com.ruoyi.uav.mapper;

import java.util.List;
import com.ruoyi.uav.domain.UavDetectionTarget;

/**
 * 检测目标Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public interface UavDetectionTargetMapper 
{
    /**
     * 查询检测目标
     * 
     * @param targetId 检测目标ID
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
     * 删除检测目标
     * 
     * @param targetId 检测目标ID
     * @return 结果
     */
    public int deleteUavDetectionTargetById(Long targetId);

    /**
     * 批量删除检测目标
     * 
     * @param targetIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteUavDetectionTargetByIds(Long[] targetIds);
    
    /**
     * 根据任务ID查询检测目标列表
     * 
     * @param taskId 任务ID
     * @return 检测目标集合
     */
    public List<UavDetectionTarget> selectUavDetectionTargetByTaskId(Long taskId);
}