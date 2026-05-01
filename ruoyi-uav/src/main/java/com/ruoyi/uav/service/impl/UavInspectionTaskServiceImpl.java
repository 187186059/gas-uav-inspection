package com.ruoyi.uav.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.uav.domain.UavInspectionTask;
import com.ruoyi.uav.mapper.UavInspectionTaskMapper;
import com.ruoyi.uav.service.IUavInspectionTaskService;

/**
 * 巡检任务 Service 业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@Service
public class UavInspectionTaskServiceImpl implements IUavInspectionTaskService 
{
    @Autowired
    private UavInspectionTaskMapper uavInspectionTaskMapper;

    /**
     * 查询巡检任务
     * 
     * @param taskId 巡检任务 ID
     * @return 巡检任务
     */
    @Override
    public UavInspectionTask selectUavInspectionTaskById(Long taskId)
    {
        return uavInspectionTaskMapper.selectUavInspectionTaskById(taskId);
    }

    /**
     * 查询巡检任务列表
     * 
     * @param uavInspectionTask 巡检任务
     * @return 巡检任务
     */
    @Override
    public List<UavInspectionTask> selectUavInspectionTaskList(UavInspectionTask uavInspectionTask)
    {
        return uavInspectionTaskMapper.selectUavInspectionTaskList(uavInspectionTask);
    }

    /**
     * 新增巡检任务
     * 
     * @param uavInspectionTask 巡检任务
     * @return 结果
     */
    @Override
    public int insertUavInspectionTask(UavInspectionTask uavInspectionTask)
    {
        return uavInspectionTaskMapper.insertUavInspectionTask(uavInspectionTask);
    }

    /**
     * 修改巡检任务
     * 
     * @param uavInspectionTask 巡检任务
     * @return 结果
     */
    @Override
    public int updateUavInspectionTask(UavInspectionTask uavInspectionTask)
    {
        return uavInspectionTaskMapper.updateUavInspectionTask(uavInspectionTask);
    }

    /**
     * 批量删除巡检任务
     * 
     * @param taskIds 需要删除的巡检任务 ID
     * @return 结果
     */
    @Override
    public int deleteUavInspectionTaskByIds(Long[] taskIds)
    {
        return uavInspectionTaskMapper.deleteUavInspectionTaskByIds(taskIds);
    }

    /**
     * 删除巡检任务信息
     * 
     * @param taskId 巡检任务 ID
     * @return 结果
     */
    @Override
    public int deleteUavInspectionTaskById(Long taskId)
    {
        return uavInspectionTaskMapper.deleteUavInspectionTaskById(taskId);
    }

    /**
     * 启动巡检任务
     * 
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    public int startTask(Long taskId)
    {
        UavInspectionTask task = uavInspectionTaskMapper.selectUavInspectionTaskById(taskId);
        if (task == null)
        {
            throw new RuntimeException("任务不存在");
        }
        task.setTaskStatus("1"); // 执行中
        task.setActualStartTime(new Date());
        return uavInspectionTaskMapper.updateUavInspectionTask(task);
    }

    /**
     * 暂停巡检任务
     * 
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    public int pauseTask(Long taskId)
    {
        UavInspectionTask task = uavInspectionTaskMapper.selectUavInspectionTaskById(taskId);
        if (task == null)
        {
            throw new RuntimeException("任务不存在");
        }
        // 暂停时保持状态为执行中，但记录暂停时间（可通过扩展字段实现）
        // 这里简单处理，实际业务可能需要更复杂的状态管理
        return 0;
    }

    /**
     * 取消巡检任务
     * 
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    public int cancelTask(Long taskId)
    {
        UavInspectionTask task = uavInspectionTaskMapper.selectUavInspectionTaskById(taskId);
        if (task == null)
        {
            throw new RuntimeException("任务不存在");
        }
        task.setTaskStatus("3"); // 已取消
        task.setActualEndTime(new Date());
        return uavInspectionTaskMapper.updateUavInspectionTask(task);
    }
}
