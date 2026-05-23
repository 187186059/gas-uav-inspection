package com.ruoyi.uav.service.impl;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.uav.domain.VideoAnalysisTask;
import com.ruoyi.uav.service.IVideoAnalysisService;

/**
 * 视频AI分析 Service实现
 *
 * @author uav
 * @date 2026-05-05
 */
@Service
public class VideoAnalysisServiceImpl implements IVideoAnalysisService
{
    private static final Logger log = LoggerFactory.getLogger(VideoAnalysisServiceImpl.class);

    /** 视频文件存储根目录 */
    private static final String VIDEO_BASE_DIR = "/opt/gas-sales/files/video-analysis";

    /** 最大分析帧数 */
    private static final int MAX_FRAMES = 30;

    /** 最大视频大小 200MB */
    private static final long MAX_VIDEO_SIZE = 200 * 1024 * 1024;

    @Value("${ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    /** 内存存储任务 */
    private final ConcurrentHashMap<Long, VideoAnalysisTask> taskStore = new ConcurrentHashMap<>();

    @Override
    public VideoAnalysisTask uploadAndAnalyze(MultipartFile video, String prompt, Integer interval, String scene)
    {
        if (video == null || video.isEmpty())
        {
            throw new RuntimeException("请上传视频文件");
        }
        if (video.getSize() > MAX_VIDEO_SIZE)
        {
            throw new RuntimeException("视频文件大小不能超过200MB");
        }
        String originalName = video.getOriginalFilename();
        String suffix = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        if (!Set.of(".mp4", ".avi", ".mov", ".mkv", ".webm", ".flv", ".wmv").contains(suffix))
        {
            throw new RuntimeException("不支持的视频格式: " + suffix);
        }
        if (interval == null || interval < 1) interval = 3;

        // 创建任务
        Long taskId = IdUtil.getSnowflakeNextId();
        String dirPath = VIDEO_BASE_DIR + "/" + taskId;
        String framesDir = dirPath + "/frames";
        new File(dirPath).mkdirs();
        new File(framesDir).mkdirs();

        String videoPath = dirPath + "/" + taskId + suffix;

        // 保存视频
        try
        {
            video.transferTo(new File(videoPath));
        }
        catch (IOException e)
        {
            throw new RuntimeException("视频保存失败: " + e.getMessage());
        }

        // 获取视频信息
        String[] videoInfo = probeVideo(videoPath);

        // 场景化提示词
        String effectivePrompt = buildPrompt(prompt, scene);

        // 创建任务记录
        VideoAnalysisTask task = new VideoAnalysisTask();
        task.setTaskId(taskId);
        task.setTaskName(originalName);
        task.setVideoUrl(videoPath);
        task.setVideoName(originalName);
        task.setVideoDuration(videoInfo[0]);
        task.setVideoResolution(videoInfo[1]);
        task.setStatus("0"); // 待处理
        task.setFrameInterval(interval);
        task.setTotalFrames(0);
        task.setAnalyzedFrames(0);
        task.setPrompt(effectivePrompt);
        task.setScene(scene);
        task.setCreateTime(new Date());
        task.setUpdateTime(new Date());

        taskStore.put(taskId, task);

        // 异步启动分析
        analyzeVideoAsync(taskId, videoPath, framesDir, effectivePrompt, interval);

        return task;
    }

    @Override
    public VideoAnalysisTask getTaskStatus(Long taskId)
    {
        VideoAnalysisTask task = taskStore.get(taskId);
        if (task == null) return null;

        // 复制一份，补充展示字段
        VideoAnalysisTask result = new VideoAnalysisTask();
        result.setTaskId(task.getTaskId());
        result.setTaskName(task.getTaskName());
        result.setVideoName(task.getVideoName());
        result.setVideoDuration(task.getVideoDuration());
        result.setVideoResolution(task.getVideoResolution());
        result.setStatus(task.getStatus());
        result.setFrameInterval(task.getFrameInterval());
        result.setTotalFrames(task.getTotalFrames());
        result.setAnalyzedFrames(task.getAnalyzedFrames());
        result.setPrompt(task.getPrompt());
        result.setScene(task.getScene());
        result.setSummary(task.getSummary());
        result.setErrorMsg(task.getErrorMsg());
        result.setProcessingTime(task.getProcessingTime());
        result.setCreateTime(task.getCreateTime());
        result.setUpdateTime(task.getUpdateTime());

        // 状态文本
        result.setStatusText(getStatusText(task.getStatus()));

        // 帧结果
        if ("3".equals(task.getStatus()) && task.getFramesJson() != null)
        {
            try
            {
                result.setFrameList(JSONUtil.toList(task.getFramesJson()));
            }
            catch (Exception ignored) { }
        }

        return result;
    }

    @Override
    public List<VideoAnalysisTask> getTaskList(VideoAnalysisTask query)
    {
        List<VideoAnalysisTask> all = new ArrayList<>(taskStore.values());
        // 按创建时间倒序
        all.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        return all;
    }

    @Override
    public int deleteTask(Long[] taskIds)
    {
        int count = 0;
        for (Long id : taskIds)
        {
            VideoAnalysisTask task = taskStore.remove(id);
            if (task != null)
            {
                // 删除文件
                if (task.getVideoUrl() != null) FileUtil.del(task.getVideoUrl());
                String dir = VIDEO_BASE_DIR + "/" + id;
                FileUtil.del(dir);
                count++;
            }
        }
        return count;
    }

    // ==================== 异步分析 ====================

    @Async
    public void analyzeVideoAsync(Long taskId, String videoPath, String framesDir, String prompt, int interval)
    {
        long startTime = System.currentTimeMillis();

        try
        {
            VideoAnalysisTask task = taskStore.get(taskId);

            // 第一步：抽帧
            task.setStatus("1");
            task.setUpdateTime(new Date());

            String[] frameFiles = extractFrames(videoPath, framesDir, interval);
            if (frameFiles.length == 0)
            {
                task.setStatus("4");
                task.setErrorMsg("未抽取出任何帧，请检查视频文件");
                task.setUpdateTime(new Date());
                return;
            }
            // 限制帧数
            int frameCount = Math.min(frameFiles.length, MAX_FRAMES);
            task.setTotalFrames(frameCount);
            task.setUpdateTime(new Date());
            log.info("[视频分析] 任务{}: 抽帧完成, {}帧(总{}帧, 限制{})", taskId, frameCount, frameFiles.length, MAX_FRAMES);

            // 第二步：逐帧分析
            task.setStatus("2");
            task.setUpdateTime(new Date());

            List<Map<String, Object>> frameResults = new ArrayList<>();
            StringBuilder framesContent = new StringBuilder();

            for (int i = 0; i < frameCount; i++)
            {
                String framePath = framesDir + "/frame_" + String.format("%04d", i + 1) + ".jpg";
                if (!new File(framePath).exists())
                {
                    // 尝试其他命名格式
                    framePath = frameFiles[i];
                }

                log.info("[视频分析] 任务{}: 分析第{}/{}帧: {}", taskId, i + 1, frameCount, framePath);

                String analysis = callQwenVL(framePath, prompt);
                if (analysis == null || analysis.isEmpty()) analysis = "[分析失败]";

                int timestampSec = i * interval;
                String timestamp = String.format("%02d:%02d", timestampSec / 60, timestampSec % 60);

                Map<String, Object> frameData = new LinkedHashMap<>();
                frameData.put("index", i + 1);
                frameData.put("filename", new File(framePath).getName());
                frameData.put("timestamp", timestamp);
                frameData.put("analysis", analysis);
                frameResults.add(frameData);

                framesContent.append("[").append(timestamp).append("] ").append(analysis).append("\n\n");

                task.setAnalyzedFrames(i + 1);
                task.setUpdateTime(new Date());
            }

            // 第三步：生成总结
            String summary = generateSummary(framesContent.toString(), prompt);
            task.setSummary(summary);

            // 完成
            task.setStatus("3");
            task.setProcessingTime((int) ((System.currentTimeMillis() - startTime) / 1000));
            task.setFramesJson(JSONUtil.toJsonStr(frameResults));
            task.setUpdateTime(new Date());

            log.info("[视频分析] 任务{}: 分析完成! 耗时{}s", taskId, task.getProcessingTime());

        }
        catch (Exception e)
        {
            log.error("[视频分析] 任务{}: 分析失败", taskId, e);
            VideoAnalysisTask task = taskStore.get(taskId);
            if (task != null)
            {
                task.setStatus("4");
                task.setErrorMsg(e.getMessage());
                task.setProcessingTime((int) ((System.currentTimeMillis() - startTime) / 1000));
                task.setUpdateTime(new Date());
            }
        }
    }

    // ==================== 工具方法 ====================

    private String[] probeVideo(String videoPath)
    {
        try
        {
            ProcessBuilder pb = new ProcessBuilder(
                "ffprobe", "-v", "quiet", "-print_format", "json",
                "-show_format", "-show_streams", videoPath
            );
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String output = new String(p.getInputStream().readAllBytes());
            p.waitFor();

            JSONObject json = JSONUtil.parseObj(output);
            JSONObject fmt = json.getJSONObject("format");
            double duration = fmt.getDouble("duration", 0);

            JSONObject videoStream = null;
            for (int i = 0; i < json.getJSONArray("streams").size(); i++)
            {
                JSONObject s = json.getJSONArray("streams").getJSONObject(i);
                if ("video".equals(s.getStr("codec_type")))
                {
                    videoStream = s;
                    break;
                }
            }

            int width = videoStream != null ? videoStream.getInt("width", 0) : 0;
            int height = videoStream != null ? videoStream.getInt("height", 0) : 0;
            int minutes = (int) (duration / 60);
            int seconds = (int) (duration % 60);

            return new String[]{
                minutes + "分" + seconds + "秒",
                width + "x" + height
            };
        }
        catch (Exception e)
        {
            log.warn("获取视频信息失败: {}", e.getMessage());
            return new String[]{"未知", "未知"};
        }
    }

    private String[] extractFrames(String videoPath, String framesDir, int interval)
    {
        try
        {
            ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg", "-i", videoPath,
                "-vf", "fps=1/" + interval,
                "-q:v", "2",
                "-loglevel", "error",
                framesDir + "/frame_%04d.jpg"
            );
            pb.redirectErrorStream(true);
            Process p = pb.start();
            p.waitFor();

            // 收集生成的帧文件
            File dir = new File(framesDir);
            File[] files = dir.listFiles((d, name) -> name.startsWith("frame_") && name.endsWith(".jpg"));
            if (files == null) return new String[0];
            Arrays.sort(files);

            String[] paths = new String[files.length];
            for (int i = 0; i < files.length; i++) paths[i] = files[i].getAbsolutePath();
            return paths;
        }
        catch (Exception e)
        {
            log.error("ffmpeg抽帧失败: {}", e.getMessage());
            return new String[0];
        }
    }

    private String callQwenVL(String imagePath, String prompt)
    {
        try
        {
            // 读取图片并base64编码
            byte[] imageBytes = FileUtil.readBytes(imagePath);
            String base64 = Base64.getEncoder().encodeToString(imageBytes);

            JSONObject messageContent = new JSONObject();
            messageContent.set("image", "data:image/jpeg;base64," + base64);
            messageContent.set("text", prompt);

            JSONObject message = new JSONObject();
            message.set("role", "user");
            message.set("content", new JSONArray().put(messageContent));

            JSONObject payload = new JSONObject();
            payload.set("model", "qwen-vl-max");
            payload.set("messages", new JSONArray().put(message));
            payload.set("temperature", 0.1);
            payload.set("max_tokens", 500);

            HttpResponse resp = HttpRequest.post(aiServiceUrl + "/api/v1/detect/qwen")
                .header("Content-Type", "application/json")
                .timeout(60000)
                .body(payload.toString())
                .execute();

            if (resp.getStatus() == 200)
            {
                JSONObject result = JSONUtil.parseObj(resp.body());
                String content = result.getByPath("choices[0].message.content").toString();
                return content != null ? content : "[空结果]";
            }
            else
            {
                log.warn("QwenVL API返回 {}: {}", resp.getStatus(), resp.body());
                return "[API调用失败: HTTP " + resp.getStatus() + "]";
            }
        }
        catch (Exception e)
        {
            log.error("QwenVL分析失败: {}", e.getMessage());
            return "[分析异常: " + e.getMessage() + "]";
        }
    }

    private String generateSummary(String framesContent, String prompt)
    {
        try
        {
            if (framesContent.length() > 6000)
            {
                framesContent = framesContent.substring(0, 6000) + "\n...(内容截断)";
            }

            JSONObject sysMsg = new JSONObject();
            sysMsg.set("role", "system");
            sysMsg.set("content", "你是一个专业的视频分析助手。请根据逐帧分析结果，生成一份结构化的视频分析总结报告。");

            JSONObject userMsg = new JSONObject();
            userMsg.set("role", "user");
            userMsg.set("content", "以下是对一段视频逐帧分析的结果：\n\n" + framesContent + "\n\n请生成一份简洁的分析总结，包含：1. 视频主要内容概述（2-3句话）2. 发现的关键问题或异常（如果有）3. 建议或注意事项（如果有）。请用中文回答，控制在200字以内。");

            JSONObject payload = new JSONObject();
            payload.set("model", "qwen-vl-max");
            payload.set("messages", new JSONArray().put(sysMsg).put(userMsg));
            payload.set("temperature", 0.3);
            payload.set("max_tokens", 500);

            HttpResponse resp = HttpRequest.post(aiServiceUrl + "/api/v1/detect/qwen")
                .header("Content-Type", "application/json")
                .timeout(60000)
                .body(payload.toString())
                .execute();

            if (resp.getStatus() == 200)
            {
                JSONObject result = JSONUtil.parseObj(resp.body());
                return result.getByPath("choices[0].message.content").toString();
            }
            return "总结生成失败，请参考逐帧分析结果。";
        }
        catch (Exception e)
        {
            log.error("总结生成失败: {}", e.getMessage());
            return "总结生成失败，请参考逐帧分析结果。";
        }
    }

    private String buildPrompt(String userPrompt, String scene)
    {
        if (userPrompt != null && !userPrompt.isEmpty() && "general".equals(scene))
        {
            return userPrompt;
        }
        switch (scene != null ? scene : "general")
        {
            case "inspection":
                return "请分析这个燃气巡检视频画面，描述你看到的内容，重点关注：1)管道和设备状态 2)是否有泄漏迹象 3)巡检人员操作是否规范 4)环境安全隐患";
            case "safety":
                return "请分析这个安全检查视频画面，描述你看到的内容，重点关注：1)人员是否佩戴安全帽/工装/反光衣 2)是否有违规操作 3)消防安全设施是否到位 4)现场是否存在危险源";
            case "construction":
                return "请分析这个施工现场视频画面，描述你看到的内容，重点关注：1)施工人员安全防护 2)施工设备和材料 3)围挡和安全标识 4)是否存在违规操作";
            default:
                return userPrompt != null && !userPrompt.isEmpty()
                    ? userPrompt
                    : "请分析这个视频画面，描述你看到的内容，重点关注：1)人员和活动 2)设备状态 3)安全隐患";
        }
    }

    private String getStatusText(String status)
    {
        if (status == null) return "未知";
        switch (status)
        {
            case "0": return "待处理";
            case "1": return "抽帧中";
            case "2": return "分析中";
            case "3": return "已完成";
            case "4": return "失败";
            default: return "未知";
        }
    }
}
