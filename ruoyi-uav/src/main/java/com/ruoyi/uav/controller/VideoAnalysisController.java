package com.ruoyi.uav.controller;

import java.io.File;
import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.uav.domain.VideoAnalysisTask;
import com.ruoyi.uav.service.IVideoAnalysisService;

/**
 * 视频AI分析 Controller
 *
 * @author uav
 * @date 2026-05-05
 */
@RestController
@RequestMapping("/uav/video")
public class VideoAnalysisController extends BaseController
{
    @Autowired
    private IVideoAnalysisService videoAnalysisService;

    /**
     * 上传视频并开始分析
     */
    @PreAuthorize("@ss.hasPermi('uav:video:upload')")
    @Log(title = "视频分析", businessType = BusinessType.INSERT)
    @PostMapping("/upload")
    public AjaxResult upload(
            @RequestParam("video") org.springframework.web.multipart.MultipartFile video,
            @RequestParam(value = "prompt", required = false, defaultValue = "") String prompt,
            @RequestParam(value = "interval", required = false, defaultValue = "3") Integer interval,
            @RequestParam(value = "scene", required = false, defaultValue = "general") String scene)
    {
        try
        {
            VideoAnalysisTask task = videoAnalysisService.uploadAndAnalyze(video, prompt, interval, scene);
            return success(task);
        }
        catch (Exception e)
        {
            return error(e.getMessage());
        }
    }

    /**
     * 查询任务状态
     */
    @PreAuthorize("@ss.hasPermi('uav:video:query')")
    @GetMapping("/status/{taskId}")
    public AjaxResult status(@PathVariable Long taskId)
    {
        VideoAnalysisTask task = videoAnalysisService.getTaskStatus(taskId);
        if (task == null)
        {
            return error("任务不存在");
        }
        return success(task);
    }

    /**
     * 查询任务列表
     */
    @PreAuthorize("@ss.hasPermi('uav:video:list')")
    @GetMapping("/list")
    public AjaxResult list(VideoAnalysisTask query)
    {
        List<VideoAnalysisTask> list = videoAnalysisService.getTaskList(query);
        return success(list);
    }

    /**
     * 删除任务
     */
    @PreAuthorize("@ss.hasPermi('uav:video:remove')")
    @Log(title = "视频分析", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds)
    {
        return toAjax(videoAnalysisService.deleteTask(taskIds));
    }

    /**
     * 获取帧图片
     */
    @GetMapping("/frame/{taskId}/{filename}")
    public ResponseEntity<Resource> getFrame(@PathVariable Long taskId, @PathVariable String filename)
    {
        File file = new File("/opt/gas-sales/files/video-analysis/" + taskId + "/frames/" + filename);
        if (!file.exists())
        {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}
