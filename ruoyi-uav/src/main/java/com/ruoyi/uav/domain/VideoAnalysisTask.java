package com.ruoyi.uav.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 视频分析任务对象 video_analysis_task
 *
 * @author uav
 * @date 2026-05-05
 */
public class VideoAnalysisTask
{
    private static final long serialVersionUID = 1L;

    /** 任务 ID */
    private Long taskId;

    /** 任务名称 */
    @Excel(name = "任务名称")
    private String taskName;

    /** 视频文件路径 */
    private String videoUrl;

    /** 视频文件名 */
    private String videoName;

    /** 视频时长 */
    @Excel(name = "视频时长")
    private String videoDuration;

    /** 视频分辨率 */
    @Excel(name = "分辨率")
    private String videoResolution;

    /** 状态 (0=待处理 1=抽帧中 2=分析中 3=已完成 4=失败) */
    @Excel(name = "状态")
    private String status;

    /** 抽帧间隔（秒） */
    private Integer frameInterval;

    /** 总帧数 */
    private Integer totalFrames;

    /** 已分析帧数 */
    private Integer analyzedFrames;

    /** 分析提示词 */
    private String prompt;

    /** 分析场景 */
    private String scene;

    /** AI总结报告 */
    private String summary;

    /** 错误信息 */
    private String errorMsg;

    /** 处理耗时（秒） */
    private Integer processingTime;

    /** 帧分析结果JSON */
    private String framesJson;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // ========== 非持久化字段 ==========

    /** 状态文本（前端展示） */
    private String statusText;

    /** 帧结果列表（前端展示） */
    private java.util.List<java.util.Map<String, Object>> frameList;

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getVideoName() { return videoName; }
    public void setVideoName(String videoName) { this.videoName = videoName; }

    public String getVideoDuration() { return videoDuration; }
    public void setVideoDuration(String videoDuration) { this.videoDuration = videoDuration; }

    public String getVideoResolution() { return videoResolution; }
    public void setVideoResolution(String videoResolution) { this.videoResolution = videoResolution; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getFrameInterval() { return frameInterval; }
    public void setFrameInterval(Integer frameInterval) { this.frameInterval = frameInterval; }

    public Integer getTotalFrames() { return totalFrames; }
    public void setTotalFrames(Integer totalFrames) { this.totalFrames = totalFrames; }

    public Integer getAnalyzedFrames() { return analyzedFrames; }
    public void setAnalyzedFrames(Integer analyzedFrames) { this.analyzedFrames = analyzedFrames; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getScene() { return scene; }
    public void setScene(String scene) { this.scene = scene; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }

    public Integer getProcessingTime() { return processingTime; }
    public void setProcessingTime(Integer processingTime) { this.processingTime = processingTime; }

    public String getFramesJson() { return framesJson; }
    public void setFramesJson(String framesJson) { this.framesJson = framesJson; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public String getStatusText() { return statusText; }
    public void setStatusText(String statusText) { this.statusText = statusText; }

    public java.util.List<java.util.Map<String, Object>> getFrameList() { return frameList; }
    public void setFrameList(java.util.List<java.util.Map<String, Object>> frameList) { this.frameList = frameList; }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
            .append("taskId", taskId)
            .append("taskName", taskName)
            .append("status", status)
            .append("totalFrames", totalFrames)
            .append("analyzedFrames", analyzedFrames)
            .toString();
    }
}
