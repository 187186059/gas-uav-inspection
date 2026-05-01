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
import com.ruoyi.uav.domain.UavDevice;
import com.ruoyi.uav.service.IUavDeviceService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 无人机设备Controller
 * 
 * @author ruoyi
 * @date 2026-04-21
 */
@RestController
@RequestMapping("/uav/device")
public class UavDeviceController extends BaseController
{
    @Autowired
    private IUavDeviceService uavDeviceService;

    /**
     * 查询无人机设备列表
     */
    @PreAuthorize("@ss.hasPermi('uav:device:list')")
    @GetMapping("/list")
    public TableDataInfo list(UavDevice uavDevice)
    {
        startPage();
        List<UavDevice> list = uavDeviceService.selectUavDeviceList(uavDevice);
        return getDataTable(list);
    }

    /**
     * 导出无人机设备列表
     */
    @PreAuthorize("@ss.hasPermi('uav:device:export')")
    @Log(title = "无人机设备", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UavDevice uavDevice)
    {
        List<UavDevice> list = uavDeviceService.selectUavDeviceList(uavDevice);
        ExcelUtil<UavDevice> util = new ExcelUtil<UavDevice>(UavDevice.class);
        util.exportExcel(response, list, "无人机设备数据");
    }

    /**
     * 获取无人机设备详细信息
     */
    @PreAuthorize("@ss.hasPermi('uav:device:query')")
    @GetMapping(value = "/{deviceId}")
    public AjaxResult getInfo(@PathVariable("deviceId") Long deviceId)
    {
        return success(uavDeviceService.selectUavDeviceById(deviceId));
    }

    /**
     * 新增无人机设备
     */
    @PreAuthorize("@ss.hasPermi('uav:device:add')")
    @Log(title = "无人机设备", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UavDevice uavDevice)
    {
        return toAjax(uavDeviceService.insertUavDevice(uavDevice));
    }

    /**
     * 修改无人机设备
     */
    @PreAuthorize("@ss.hasPermi('uav:device:edit')")
    @Log(title = "无人机设备", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UavDevice uavDevice)
    {
        return toAjax(uavDeviceService.updateUavDevice(uavDevice));
    }

    /**
     * 删除无人机设备
     */
    @PreAuthorize("@ss.hasPermi('uav:device:remove')")
    @Log(title = "无人机设备", businessType = BusinessType.DELETE)
	@DeleteMapping("/{deviceIds}")
    public AjaxResult remove(@PathVariable Long[] deviceIds)
    {
        return toAjax(uavDeviceService.deleteUavDeviceByIds(deviceIds));
    }
}
