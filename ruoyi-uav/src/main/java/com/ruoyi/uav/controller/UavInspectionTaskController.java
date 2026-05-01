package com.ruoyi.uav.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.uav.domain.UavInspectionTask;
import com.ruoyi.uav.service.IUavInspectionTaskService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 巡检任务 Controller
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@RestController
@RequestMapping("/uav/task")
public class UavInspectionTaskController extends BaseController
{
    @Autowired
    private IUavInspectionTaskService uavInspectionTaskService;

    /**
     * 查询巡检任务列表
     */
    @PreAuthorize("@ss.hasPermi('uav:task:list')")
    @GetMapping("/list")
    public TableDataInfo list(UavInspectionTask uavInspectionTask)
    {
        startPage();
        List<UavInspectionTask> list = uavInspectionTaskService.selectUavInspectionTaskList(uavInspectionTask);
        return getDataTable(list);
    }

    /**
     * 导出巡检任务列表
     */
    @PreAuthorize("@ss.hasPermi('uav:task:export')")
    @Log(title = "巡检任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UavInspectionTask uavInspectionTask)
    {
        List<UavInspectionTask> list = uavInspectionTaskService.selectUavInspectionTaskList(uavInspectionTask);
        ExcelUtil<UavInspectionTask> util = new ExcelUtil<UavInspectionTask>(UavInspectionTask.class);
        util.exportExcel(response, list, "巡检任务数据");
    }

    /**
     * 获取巡检任务详细信息
     */
    @PreAuthorize("@ss.hasPermi('uav:task:query')")
    @GetMapping(value = "/{taskId}")
    public AjaxResult getInfo(@PathVariable("taskId") Long taskId)
    {
        return success(uavInspectionTaskService.selectUavInspectionTaskById(taskId));
    }

    /**
     * 新增巡检任务
     */
    @PreAuthorize("@ss.hasPermi('uav:task:add')")
    @Log(title = "巡检任务", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UavInspectionTask uavInspectionTask)
    {
        return toAjax(uavInspectionTaskService.insertUavInspectionTask(uavInspectionTask));
    }

    /**
     * 修改巡检任务
     */
    @PreAuthorize("@ss.hasPermi('uav:task:edit')")
    @Log(title = "巡检任务", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UavInspectionTask uavInspectionTask)
    {
        return toAjax(uavInspectionTaskService.updateUavInspectionTask(uavInspectionTask));
    }

    /**
     * 删除巡检任务
     */
    @PreAuthorize("@ss.hasPermi('uav:task:remove')")
    @Log(title = "巡检任务", businessType = BusinessType.DELETE)
	@DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(uavInspectionTaskService.deleteUavInspectionTaskByIds(taskIds));
    }

    /**
     * 启动巡检任务
     */
    @PreAuthorize("@ss.hasPermi('uav:task:start')")
    @Log(title = "巡检任务", businessType = BusinessType.OTHER)
    @PostMapping("/start/{taskId}")
    public AjaxResult startTask(@PathVariable("taskId") Long taskId)
    {
        return toAjax(uavInspectionTaskService.startTask(taskId));
    }

    /**
     * 暂停巡检任务
     */
    @PreAuthorize("@ss.hasPermi('uav:task:pause')")
    @Log(title = "巡检任务", businessType = BusinessType.OTHER)
    @PostMapping("/pause/{taskId}")
    public AjaxResult pauseTask(@PathVariable("taskId") Long taskId)
    {
        return toAjax(uavInspectionTaskService.pauseTask(taskId));
    }

    /**
     * 取消巡检任务
     */
    @PreAuthorize("@ss.hasPermi('uav:task:cancel')")
    @Log(title = "巡检任务", businessType = BusinessType.OTHER)
    @PostMapping("/cancel/{taskId}")
    public AjaxResult cancelTask(@PathVariable("taskId") Long taskId)
    {
        return toAjax(uavInspectionTaskService.cancelTask(taskId));
    }
}
