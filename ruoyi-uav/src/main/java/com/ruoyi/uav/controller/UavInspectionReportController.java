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
import com.ruoyi.uav.domain.UavInspectionReport;
import com.ruoyi.uav.service.IUavInspectionReportService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 巡检报告 Controller
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@RestController
@RequestMapping("/uav/report")
public class UavInspectionReportController extends BaseController
{
    @Autowired
    private IUavInspectionReportService uavInspectionReportService;

    /**
     * 查询巡检报告列表
     */
    @PreAuthorize("@ss.hasPermi('uav:report:list')")
    @GetMapping("/list")
    public TableDataInfo list(UavInspectionReport uavInspectionReport)
    {
        startPage();
        List<UavInspectionReport> list = uavInspectionReportService.selectUavInspectionReportList(uavInspectionReport);
        return getDataTable(list);
    }

    /**
     * 导出巡检报告列表
     */
    @PreAuthorize("@ss.hasPermi('uav:report:export')")
    @Log(title = "巡检报告", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UavInspectionReport uavInspectionReport)
    {
        List<UavInspectionReport> list = uavInspectionReportService.selectUavInspectionReportList(uavInspectionReport);
        ExcelUtil<UavInspectionReport> util = new ExcelUtil<UavInspectionReport>(UavInspectionReport.class);
        util.exportExcel(response, list, "巡检报告数据");
    }

    /**
     * 获取巡检报告详细信息
     */
    @PreAuthorize("@ss.hasPermi('uav:report:query')")
    @GetMapping(value = "/{reportId}")
    public AjaxResult getInfo(@PathVariable("reportId") Long reportId)
    {
        return success(uavInspectionReportService.selectUavInspectionReportById(reportId));
    }

    /**
     * 新增巡检报告
     */
    @PreAuthorize("@ss.hasPermi('uav:report:add')")
    @Log(title = "巡检报告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UavInspectionReport uavInspectionReport)
    {
        return toAjax(uavInspectionReportService.insertUavInspectionReport(uavInspectionReport));
    }

    /**
     * 修改巡检报告
     */
    @PreAuthorize("@ss.hasPermi('uav:report:edit')")
    @Log(title = "巡检报告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UavInspectionReport uavInspectionReport)
    {
        return toAjax(uavInspectionReportService.updateUavInspectionReport(uavInspectionReport));
    }

    /**
     * 删除巡检报告
     */
    @PreAuthorize("@ss.hasPermi('uav:report:remove')")
    @Log(title = "巡检报告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{reportIds}")
    public AjaxResult remove(@PathVariable Long[] reportIds)
    {
        return toAjax(uavInspectionReportService.deleteUavInspectionReportByIds(reportIds));
    }

    /**
     * 生成巡检报告
     */
    @PreAuthorize("@ss.hasPermi('uav:report:generate')")
    @Log(title = "生成巡检报告", businessType = BusinessType.INSERT)
    @PostMapping("/generate/{taskId}")
    public AjaxResult generateReport(@PathVariable("taskId") Long taskId)
    {
        Long reportId = uavInspectionReportService.generateReport(taskId);
        return success(reportId);
    }

    /**
     * 发布巡检报告
     */
    @PreAuthorize("@ss.hasPermi('uav:report:publish')")
    @Log(title = "发布巡检报告", businessType = BusinessType.UPDATE)
    @PostMapping("/publish/{reportId}")
    public AjaxResult publishReport(@PathVariable("reportId") Long reportId)
    {
        return toAjax(uavInspectionReportService.publishReport(reportId));
    }
}
