package com.ruoyi.uav.service;

import java.util.List;
import com.ruoyi.uav.domain.UavInspectionTask;

/**
 * 巡检任务 Service 接口
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
public interface IUavInspectionTaskService 
{
    /**
     * 查询巡检任务
     * 
     * @param taskId 巡检任务 ID
     * @return 巡检任务
     */
    public UavInspectionTask selectUavInspectionTaskById(Long taskId);

    /**
     * 查询巡检任务列表
     * 
     * @param uavInspectionTask 巡检任务
     * @return 巡检任务集合
     */
    public List<UavInspectionTask> selectUavInspectionTaskList(UavInspectionTask uavInspectionTask);

    /**
     * 新增巡检任务
     * 
     * @param uavInspectionTask 巡检任务
     * @return 结果
     */
    public int insertUavInspectionTask(UavInspectionTask uavInspectionTask);

    /**
     * 修改巡检任务
     * 
     * @param uavInspectionTask 巡检任务
     * @return 结果
     */
    public int updateUavInspectionTask(UavInspectionTask uavInspectionTask);

    /**
     * 批量删除巡检任务
     * 
     * @param taskIds 需要删除的巡检任务 ID
     * @return 结果
     */
    public int deleteUavInspectionTaskByIds(Long[] taskIds);

    /**
     * 删除巡检任务信息
     * 
     * @param taskId 巡检任务 ID
     * @return 结果
     */
    public int deleteUavInspectionTaskById(Long taskId);

    /**
     * 启动巡检任务
     * 
     * @param taskId 任务 ID
     * @return 结果
     */
    public int startTask(Long taskId);

    /**
     * 暂停巡检任务
     * 
     * @param taskId 任务 ID
     * @return 结果
     */
    public int pauseTask(Long taskId);

    /**
     * 取消巡检任务
     * 
     * @param taskId 任务 ID
     * @return 结果
     */
    public int cancelTask(Long taskId);
}
