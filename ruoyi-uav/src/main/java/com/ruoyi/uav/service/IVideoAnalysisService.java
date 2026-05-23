package com.ruoyi.uav.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.uav.domain.VideoAnalysisTask;
import org.springframework.web.multipart.MultipartFile;

/**
 * 视频AI分析 Service接口
 *
 * @author uav
 * @date 2026-05-05
 */
public interface IVideoAnalysisService
{
    /**
     * 上传视频并开始分析
     */
    VideoAnalysisTask uploadAndAnalyze(MultipartFile video, String prompt, Integer interval, String scene);

    /**
     * 查询任务状态
     */
    VideoAnalysisTask getTaskStatus(Long taskId);

    /**
     * 查询任务列表
     */
    List<VideoAnalysisTask> getTaskList(VideoAnalysisTask query);

    /**
     * 删除任务
     */
    int deleteTask(Long[] taskIds);
}
