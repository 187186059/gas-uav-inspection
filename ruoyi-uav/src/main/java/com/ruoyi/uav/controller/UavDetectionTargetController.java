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
import com.ruoyi.uav.domain.UavDetectionTarget;
import com.ruoyi.uav.service.IUavDetectionTargetService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 检测目标 Controller
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@RestController
@RequestMapping("/uav/target")
public class UavDetectionTargetController extends BaseController
{
    @Autowired
    private IUavDetectionTargetService uavDetectionTargetService;

    /**
     * 查询检测目标列表
     */
    @PreAuthorize("@ss.hasPermi('uav:target:list')")
    @GetMapping("/list")
    public TableDataInfo list(UavDetectionTarget uavDetectionTarget)
    {
        startPage();
        List<UavDetectionTarget> list = uavDetectionTargetService.selectUavDetectionTargetList(uavDetectionTarget);
        return getDataTable(list);
    }

    /**
     * 导出检测目标列表
     */
    @PreAuthorize("@ss.hasPermi('uav:target:export')")
    @Log(title = "检测目标", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UavDetectionTarget uavDetectionTarget)
    {
        List<UavDetectionTarget> list = uavDetectionTargetService.selectUavDetectionTargetList(uavDetectionTarget);
        ExcelUtil<UavDetectionTarget> util = new ExcelUtil<UavDetectionTarget>(UavDetectionTarget.class);
        util.exportExcel(response, list, "检测目标数据");
    }

    /**
     * 获取检测目标详细信息
     */
    @PreAuthorize("@ss.hasPermi('uav:target:query')")
    @GetMapping(value = "/{targetId}")
    public AjaxResult getInfo(@PathVariable("targetId") Long targetId)
    {
        return success(uavDetectionTargetService.selectUavDetectionTargetById(targetId));
    }

    /**
     * 新增检测目标
     */
    @PreAuthorize("@ss.hasPermi('uav:target:add')")
    @Log(title = "检测目标", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UavDetectionTarget uavDetectionTarget)
    {
        return toAjax(uavDetectionTargetService.insertUavDetectionTarget(uavDetectionTarget));
    }

    /**
     * 修改检测目标
     */
    @PreAuthorize("@ss.hasPermi('uav:target:edit')")
    @Log(title = "检测目标", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UavDetectionTarget uavDetectionTarget)
    {
        return toAjax(uavDetectionTargetService.updateUavDetectionTarget(uavDetectionTarget));
    }

    /**
     * 删除检测目标
     */
    @PreAuthorize("@ss.hasPermi('uav:target:remove')")
    @Log(title = "检测目标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{targetIds}")
    public AjaxResult remove(@PathVariable Long[] targetIds)
    {
        return toAjax(uavDetectionTargetService.deleteUavDetectionTargetByIds(targetIds));
    }

    /**
     * 确认检测目标（AI 确认 / 人工确认）
     */
    @PreAuthorize("@ss.hasPermi('uav:target:confirm')")
    @Log(title = "确认检测目标", businessType = BusinessType.UPDATE)
    @PutMapping("/confirm/{targetId}")
    public AjaxResult confirm(@PathVariable("targetId") Long targetId, @RequestBody UavDetectionTarget target)
    {
        return toAjax(uavDetectionTargetService.confirmTarget(targetId, target.getQwenConfirm(), target.getQwenResult()));
    }

    /**
     * 处理告警
     */
    @PreAuthorize("@ss.hasPermi('uav:target:handleAlert')")
    @Log(title = "处理告警", businessType = BusinessType.UPDATE)
    @PutMapping("/handleAlert/{targetId}")
    public AjaxResult handleAlert(@PathVariable("targetId") Long targetId, @RequestBody UavDetectionTarget target)
    {
        return toAjax(uavDetectionTargetService.handleAlert(targetId, target.getAlertStatus(), target.getHandleResult()));
    }
}
