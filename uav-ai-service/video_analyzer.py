#!/usr/bin/env python3
"""
视频AI分析Demo服务
基于现有UAV AI Service的QwenVL能力，支持视频上传+逐帧分析+报告生成

技术栈：
  - FastAPI + uvicorn（与现有AI服务一致）
  - ffmpeg 抽帧
  - DashScope QwenVL API（复用现有配置）
  - 纯HTML前端（无需Node构建）

使用方法：
  cd /root/projects/uav-gis-inspection/uav-ai-service
  export DASHSCOPE_API_KEY="你的key"
  python3 video_analyzer.py
  访问 http://43.139.73.145:8001
"""

import os
import sys
import json
import time
import uuid
import shutil
import logging
import subprocess
import tempfile
import base64
import traceback
from datetime import datetime
from pathlib import Path
from typing import Optional

import uvicorn
from fastapi import FastAPI, UploadFile, File, HTTPException, Form, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import HTMLResponse, JSONResponse, FileResponse
from fastapi.staticfiles import StaticFiles
import httpx

# ==================== 配置 ====================

UPLOAD_DIR = Path(tempfile.gettempdir()) / "video-analyzer-uploads"
FRAMES_DIR = Path(tempfile.gettempdir()) / "video-analyzer-frames"
UPLOAD_DIR.mkdir(exist_ok=True)
FRAMES_DIR.mkdir(exist_ok=True)

DASHSCOPE_API_KEY = os.getenv("DASHSCOPE_API_KEY", os.getenv("QWENCODE_API_KEY", ""))
DASHSCOPE_BASE_URL = os.getenv("QWENCODE_BASE_URL", "https://coding.dashscope.aliyuncs.com/v1")
QWEN_MODEL = "qwen-vl-max"

# 抽帧间隔（秒），1=每秒1帧
FRAME_INTERVAL = 1
# 最大分析帧数（防止超长视频）
MAX_FRAMES = 30
# 最大视频大小 200MB
MAX_VIDEO_SIZE = 200 * 1024 * 1024
# 允许的视频格式
ALLOWED_EXTENSIONS = {".mp4", ".avi", ".mov", ".mkv", ".webm", ".flv", ".wmv"}

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger(__name__)

# 任务状态存储（内存中，重启丢失）
tasks: dict = {}

# ==================== FastAPI ====================

app = FastAPI(title="视频AI分析Demo", version="1.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ==================== 前端页面 ====================

HTML_PAGE = r"""<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>视频AI分析Demo</title>
<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; background: #f0f2f5; color: #1a1a2e; min-height: 100vh; }
.container { max-width: 1200px; margin: 0 auto; padding: 20px; }
h1 { text-align: center; color: #1a56db; margin: 20px 0 10px; font-size: 28px; }
.subtitle { text-align: center; color: #64748b; margin-bottom: 30px; font-size: 14px; }

.card { background: white; border-radius: 12px; padding: 24px; margin-bottom: 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }

/* 上传区域 */
.upload-zone { border: 2px dashed #cbd5e1; border-radius: 12px; padding: 40px; text-align: center; cursor: pointer; transition: all 0.3s; }
.upload-zone:hover, .upload-zone.dragover { border-color: #1a56db; background: #eff6ff; }
.upload-zone input { display: none; }
.upload-icon { font-size: 48px; margin-bottom: 10px; }
.upload-text { color: #64748b; font-size: 14px; }
.upload-hint { color: #94a3b8; font-size: 12px; margin-top: 5px; }

/* 分析配置 */
.config-row { display: flex; gap: 15px; margin: 15px 0; flex-wrap: wrap; }
.config-item { flex: 1; min-width: 200px; }
.config-item label { display: block; font-size: 13px; color: #64748b; margin-bottom: 5px; font-weight: 500; }
.config-item input, .config-item textarea { width: 100%; padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 14px; }
.config-item textarea { resize: vertical; min-height: 60px; font-family: inherit; }
.config-item select { width: 100%; padding: 8px 12px; border: 1px solid #e2e8f0; border-radius: 8px; font-size: 14px; background: white; }

/* 按钮 */
.btn { display: inline-flex; align-items: center; gap: 8px; padding: 10px 24px; border: none; border-radius: 8px; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.btn-primary { background: #1a56db; color: white; }
.btn-primary:hover { background: #1444a8; }
.btn-primary:disabled { background: #94a3b8; cursor: not-allowed; }
.btn-secondary { background: #f1f5f9; color: #475569; }
.btn-secondary:hover { background: #e2e8f0; }

/* 进度条 */
.progress-wrap { margin: 15px 0; display: none; }
.progress-bar { height: 8px; background: #e2e8f0; border-radius: 4px; overflow: hidden; }
.progress-fill { height: 100%; background: linear-gradient(90deg, #1a56db, #3b82f6); border-radius: 4px; transition: width 0.3s; width: 0%; }
.progress-text { font-size: 12px; color: #64748b; margin-top: 5px; }

/* 分析结果 */
.result-section { display: none; }
.result-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.result-header h2 { font-size: 20px; color: #1a1a2e; }

.frame-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(350px, 1fr)); gap: 15px; margin-bottom: 20px; }
.frame-card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 10px; overflow: hidden; transition: box-shadow 0.2s; }
.frame-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.frame-img { width: 100%; height: 200px; object-fit: cover; background: #e2e8f0; }
.frame-content { padding: 12px; }
.frame-time { font-size: 12px; color: #1a56db; font-weight: 600; margin-bottom: 6px; }
.frame-analysis { font-size: 13px; color: #334155; line-height: 1.6; white-space: pre-wrap; }

.summary-box { background: #eff6ff; border-left: 4px solid #1a56db; padding: 16px 20px; border-radius: 0 8px 8px 0; margin-bottom: 20px; }
.summary-box h3 { color: #1a56db; margin-bottom: 8px; font-size: 16px; }
.summary-box p { color: #334155; font-size: 14px; line-height: 1.8; white-space: pre-wrap; }

.video-info { display: flex; gap: 20px; flex-wrap: wrap; margin-bottom: 15px; }
.video-info-item { font-size: 13px; color: #64748b; }
.video-info-item span { color: #1a1a2e; font-weight: 600; }

.badge { display: inline-block; padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; }
.badge-success { background: #dcfce7; color: #166534; }
.badge-processing { background: #fef3c7; color: #92400e; }
.badge-error { background: #fee2e2; color: #991b1b; }

.empty-state { text-align: center; padding: 60px 20px; color: #94a3b8; }
.empty-state .icon { font-size: 64px; margin-bottom: 15px; }
</style>
</head>
<body>
<div class="container">
  <h1>🎬 视频AI分析Demo</h1>
  <p class="subtitle">上传视频文件，AI自动逐帧分析并生成结构化报告</p>

  <!-- 上传卡片 -->
  <div class="card">
    <div class="upload-zone" id="uploadZone" onclick="document.getElementById('fileInput').click()">
      <input type="file" id="fileInput" accept="video/*" onchange="handleFile(this.files[0])">
      <div class="upload-icon">📁</div>
      <div class="upload-text" id="uploadText">点击或拖拽视频文件到此处</div>
      <div class="upload-hint">支持 MP4/AVI/MOV/MKV/WebM，最大 200MB</div>
    </div>

    <div class="config-row">
      <div class="config-item">
        <label>分析提示词（告诉AI关注什么）</label>
        <textarea id="prompt" placeholder="例如：请分析这个视频画面中是否有安全隐患，包括人员是否佩戴安全帽、是否有违规操作等">请分析这个视频画面，描述你看到的内容，重点关注：1)人员和活动 2)设备状态 3)安全隐患</textarea>
      </div>
      <div class="config-item">
        <label>分析场景</label>
        <select id="scene">
          <option value="inspection">🔧 燃气巡检</option>
          <option value="safety">🦺 安全检查</option>
          <option value="construction">🏗️ 施工监控</option>
          <option value="general">📊 通用分析</option>
        </select>
        <label style="margin-top:10px">抽帧间隔（秒）</label>
        <input type="number" id="interval" value="3" min="1" max="30">
      </div>
    </div>

    <div style="text-align:center">
      <button class="btn btn-primary" id="analyzeBtn" onclick="startAnalysis()" disabled>🚀 开始分析</button>
    </div>

    <div class="progress-wrap" id="progressWrap">
      <div class="progress-bar"><div class="progress-fill" id="progressFill"></div></div>
      <div class="progress-text" id="progressText">准备中...</div>
    </div>
  </div>

  <!-- 视频信息 -->
  <div class="card video-info" id="videoInfo" style="display:none"></div>

  <!-- 结果区域 -->
  <div class="result-section" id="resultSection">
    <div class="card">
      <div class="result-header">
        <h2>📋 分析结果</h2>
        <span class="badge badge-success" id="resultBadge">完成</span>
      </div>
      <div id="summaryBox" class="summary-box" style="display:none">
        <h3>📌 AI总结</h3>
        <p id="summaryText"></p>
      </div>
      <div class="frame-grid" id="frameGrid"></div>
    </div>
  </div>

  <div class="empty-state" id="emptyState">
    <div class="icon">🎥</div>
    <p>上传一个视频文件开始体验AI视频分析</p>
  </div>
</div>

<script>
let selectedFile = null;
let currentTaskId = null;
let pollTimer = null;

// 拖拽上传
const uploadZone = document.getElementById('uploadZone');
uploadZone.addEventListener('dragover', e => { e.preventDefault(); uploadZone.classList.add('dragover'); });
uploadZone.addEventListener('dragleave', () => uploadZone.classList.remove('dragover'));
uploadZone.addEventListener('drop', e => { e.preventDefault(); uploadZone.classList.remove('dragover'); if(e.dataTransfer.files.length) handleFile(e.dataTransfer.files[0]); });

function handleFile(file) {
  if (!file) return;
  if (file.size > 200*1024*1024) { alert('文件大小不能超过200MB'); return; }
  if (!file.name.match(/\.(mp4|avi|mov|mkv|webm|flv|wmv)$/i)) { alert('不支持的文件格式'); return; }
  selectedFile = file;
  document.getElementById('uploadText').textContent = '✅ ' + file.name + ' (' + (file.size/1024/1024).toFixed(1) + 'MB)';
  document.getElementById('analyzeBtn').disabled = false;
}

async function startAnalysis() {
  if (!selectedFile) return;
  const btn = document.getElementById('analyzeBtn');
  btn.disabled = true;
  document.getElementById('progressWrap').style.display = 'block';
  document.getElementById('resultSection').style.display = 'none';
  document.getElementById('emptyState').style.display = 'none';
  document.getElementById('videoInfo').style.display = 'none';

  const formData = new FormData();
  formData.append('video', selectedFile);
  formData.append('prompt', document.getElementById('prompt').value);
  formData.append('interval', document.getElementById('interval').value);
  formData.append('scene', document.getElementById('scene').value);

  try {
    const res = await fetch('/api/upload', { method: 'POST', body: formData });
    const data = await res.json();
    if (data.status !== 'success') throw new Error(data.detail || '上传失败');
    currentTaskId = data.task_id;
    updateProgress(0, '正在抽帧...');
    pollTimer = setInterval(pollResult, 2000);
  } catch(e) {
    alert('上传失败: ' + e.message);
    btn.disabled = false;
    document.getElementById('progressWrap').style.display = 'none';
  }
}

async function pollResult() {
  try {
    const res = await fetch('/api/task/' + currentTaskId);
    const data = await res.json();
    if (data.status === 'error') {
      clearInterval(pollTimer);
      alert('分析失败: ' + (data.error || '未知错误'));
      document.getElementById('analyzeBtn').disabled = false;
      document.getElementById('progressWrap').style.display = 'none';
      return;
    }
    const pct = Math.round((data.analyzed_frames / data.total_frames) * 100) || 0;
    updateProgress(pct, `分析中... ${data.analyzed_frames}/${data.total_frames} 帧`);
    if (data.status === 'completed') {
      clearInterval(pollTimer);
      showResults(data);
    }
  } catch(e) { console.error(e); }
}

function updateProgress(pct, text) {
  document.getElementById('progressFill').style.width = pct + '%';
  document.getElementById('progressText').textContent = text;
}

function showResults(data) {
  document.getElementById('progressWrap').style.display = 'none';
  document.getElementById('analyzeBtn').disabled = false;
  document.getElementById('resultSection').style.display = 'block';
  document.getElementById('resultBadge').textContent = '完成';

  // 视频信息
  if (data.video_info) {
    const info = data.video_info;
    document.getElementById('videoInfo').style.display = 'flex';
    document.getElementById('videoInfo').innerHTML =
      '<div class="video-info-item">时长: <span>' + info.duration + '</span></div>' +
      '<div class="video-info-item">分辨率: <span>' + info.width + 'x' + info.height + '</span></div>' +
      '<div class="video-info-item">分析帧数: <span>' + data.total_frames + '</span></div>' +
      '<div class="video-info-item">耗时: <span>' + data.processing_time + 's</span></div>';
  }

  // 总结
  if (data.summary) {
    document.getElementById('summaryBox').style.display = 'block';
    document.getElementById('summaryText').textContent = data.summary;
  }

  // 逐帧结果
  const grid = document.getElementById('frameGrid');
  grid.innerHTML = '';
  (data.frames || []).forEach(f => {
    const card = document.createElement('div');
    card.className = 'frame-card';
    card.innerHTML =
      '<img class="frame-img" src="/api/frame/' + currentTaskId + '/' + f.filename + '" alt="帧">' +
      '<div class="frame-content">' +
        '<div class="frame-time">⏱️ ' + f.timestamp + ' (第' + f.index + '帧)</div>' +
        '<div class="frame-analysis">' + escapeHtml(f.analysis) + '</div>' +
      '</div>';
    grid.appendChild(card);
  });
}

function escapeHtml(text) {
  const d = document.createElement('div');
  d.textContent = text;
  return d.innerHTML;
}
</script>
</body>
</html>
"""


# ==================== 核心逻辑 ====================

def extract_frames(video_path: str, interval: int = 3) -> list:
    """用ffmpeg从视频中抽取关键帧"""
    output_dir = FRAMES_DIR / f"frames_{uuid.uuid4().hex[:8]}"
    output_dir.mkdir(exist_ok=True)

    cmd = [
        "ffmpeg", "-i", video_path,
        "-vf", f"fps=1/{interval}",
        "-q:v", "2",  # 高质量JPEG
        "-loglevel", "error",
        os.path.join(output_dir, "frame_%04d.jpg"),
    ]

    logger.info(f"抽帧命令: {' '.join(cmd)}")
    result = subprocess.run(cmd, capture_output=True, text=True, timeout=120)

    if result.returncode != 0:
        raise Exception(f"ffmpeg抽帧失败: {result.stderr}")

    frames = sorted(output_dir.glob("frame_*.jpg"))
    logger.info(f"抽取了 {len(frames)} 帧 → {output_dir}")
    return [(str(f), f.name) for f in frames]


def get_video_info(video_path: str) -> dict:
    """获取视频信息"""
    cmd = [
        "ffprobe", "-v", "quiet", "-print_format", "json",
        "-show_format", "-show_streams",
        video_path,
    ]
    result = subprocess.run(cmd, capture_output=True, text=True, timeout=10)
    info = json.loads(result.stdout)

    duration = float(info.get("format", {}).get("duration", 0))
    video_stream = next((s for s in info.get("streams", []) if s.get("codec_type") == "video"), {})

    return {
        "duration": f"{int(duration//60)}分{int(duration%60)}秒",
        "width": video_stream.get("width", 0),
        "height": video_stream.get("height", 0),
        "fps": video_stream.get("r_frame_rate", "unknown"),
        "codec": video_stream.get("codec_name", "unknown"),
    }


async def analyze_frame(image_path: str, prompt: str, client: httpx.AsyncClient) -> str:
    """用QwenVL分析单帧图片"""
    with open(image_path, "rb") as f:
        img_base64 = base64.b64encode(f.read()).decode()

    messages = [{
        "role": "user",
        "content": [
            {"image": f"data:image/jpeg;base64,{img_base64}"},
            {"text": prompt},
        ],
    }]

    payload = {
        "model": QWEN_MODEL,
        "messages": messages,
        "temperature": 0.1,
        "max_tokens": 500,
    }

    headers = {
        "Authorization": f"Bearer {DASHSCOPE_API_KEY}",
        "Content-Type": "application/json",
    }

    for attempt in range(3):
        try:
            resp = await client.post(
                f"{DASHSCOPE_BASE_URL}/chat/completions",
                json=payload,
                headers=headers,
                timeout=60.0,
            )
            if resp.status_code == 200:
                data = resp.json()
                return data["choices"][0]["message"]["content"]
            else:
                logger.warning(f"API返回 {resp.status_code}: {resp.text[:200]}")
                if attempt < 2:
                    await asyncio.sleep(2 ** attempt)
        except Exception as e:
            logger.warning(f"API调用失败 (尝试{attempt+1}): {e}")
            if attempt < 2:
                await asyncio.sleep(2 ** attempt)

    return f"[分析失败] API调用异常"


async def generate_summary(all_analyses: list, client: httpx.AsyncClient) -> str:
    """汇总所有帧分析结果生成总结报告"""
    combined = "\n".join([f"[{a['timestamp']}] {a['analysis']}" for a in all_analyses])

    if len(combined) > 6000:
        combined = combined[:6000] + "\n...(内容截断)"

    messages = [{
        "role": "system",
        "content": "你是一个专业的视频分析助手。请根据逐帧分析结果，生成一份结构化的视频分析总结报告。",
    }, {
        "role": "user",
        "content": f"""以下是对一段视频逐帧分析的结果：

{combined}

请生成一份简洁的分析总结，包含：
1. 视频主要内容概述（2-3句话）
2. 发现的关键问题或异常（如果有）
3. 建议或注意事项（如果有）

请用中文回答，控制在200字以内。""",
    }]

    payload = {
        "model": QWEN_MODEL,
        "messages": messages,
        "temperature": 0.3,
        "max_tokens": 500,
    }

    headers = {
        "Authorization": f"Bearer {DASHSCOPE_API_KEY}",
        "Content-Type": "application/json",
    }

    try:
        resp = await client.post(
            f"{DASHSCOPE_BASE_URL}/chat/completions",
            json=payload,
            headers=headers,
            timeout=60.0,
        )
        if resp.status_code == 200:
            return resp.json()["choices"][0]["message"]["content"]
    except Exception as e:
        logger.error(f"总结生成失败: {e}")

    return "总结生成失败，请参考逐帧分析结果。"


async def process_video(task_id: str, video_path: str, prompt: str, interval: int):
    """后台处理视频：抽帧 → 逐帧分析 → 生成总结"""
    import asyncio
    start_time = time.time()

    try:
        tasks[task_id]["status"] = "extracting"
        tasks[task_id]["video_info"] = get_video_info(video_path)

        # 抽帧
        frames = extract_frames(video_path, interval)
        # 限制最大帧数
        if len(frames) > MAX_FRAMES:
            frames = frames[:MAX_FRAMES]
            logger.info(f"限制分析帧数: {MAX_FRAMES}帧")

        tasks[task_id]["total_frames"] = len(frames)
        tasks[task_id]["status"] = "analyzing"
        tasks[task_id]["frames"] = []

        # 逐帧分析
        async with httpx.AsyncClient() as client:
            for i, (frame_path, frame_name) in enumerate(frames):
                logger.info(f"[{task_id}] 分析第 {i+1}/{len(frames)} 帧: {frame_name}")

                analysis = await analyze_frame(frame_path, prompt, client)

                # 获取帧时间戳
                timestamp = f"{i * interval // 60:02d}:{i * interval % 60:02d}"

                tasks[task_id]["frames"].append({
                    "index": i + 1,
                    "filename": frame_name,
                    "filepath": frame_path,
                    "timestamp": timestamp,
                    "analysis": analysis,
                })
                tasks[task_id]["analyzed_frames"] = i + 1

        # 生成总结
        tasks[task_id]["status"] = "summarizing"
        async with httpx.AsyncClient() as client:
            summary = await generate_summary(tasks[task_id]["frames"], client)

        tasks[task_id]["status"] = "completed"
        tasks[task_id]["summary"] = summary
        tasks[task_id]["processing_time"] = round(time.time() - start_time, 1)

        logger.info(f"[{task_id}] 分析完成！总耗时: {tasks[task_id]['processing_time']}s")

    except Exception as e:
        logger.error(f"[{task_id}] 处理失败: {e}")
        tasks[task_id]["status"] = "error"
        tasks[task_id]["error"] = str(e)
        traceback.print_exc()


# ==================== API 接口 ====================

@app.get("/", response_class=HTMLResponse)
async def index():
    return HTML_PAGE


@app.post("/api/upload")
async def upload_video(
    video: UploadFile = File(...),
    prompt: str = Form("请分析这个视频画面，描述你看到的内容"),
    interval: str = Form("3"),
    scene: str = Form("general"),
):
    """上传视频并开始分析"""
    if not DASHSCOPE_API_KEY:
        raise HTTPException(status_code=500, detail="DASHSCOPE_API_KEY 未配置，请设置环境变量")

    # 校验文件
    suffix = Path(video.filename).suffix.lower()
    if suffix not in ALLOWED_EXTENSIONS:
        raise HTTPException(status_code=400, detail=f"不支持的文件格式: {suffix}")

    # 保存文件
    task_id = uuid.uuid4().hex[:12]
    save_path = UPLOAD_DIR / f"{task_id}{suffix}"

    content = await video.read()
    if len(content) > MAX_VIDEO_SIZE:
        raise HTTPException(status_code=400, detail="文件大小超过200MB限制")

    with open(save_path, "wb") as f:
        f.write(content)

    logger.info(f"视频已保存: {save_path} ({len(content)/1024/1024:.1f}MB)")

    # 场景化提示词
    scene_prompts = {
        "inspection": "请分析这个燃气巡检视频画面，描述你看到的内容，重点关注：1)管道和设备状态 2)是否有泄漏迹象 3)巡检人员操作是否规范 4)环境安全隐患",
        "safety": "请分析这个安全检查视频画面，描述你看到的内容，重点关注：1)人员是否佩戴安全帽/工装/反光衣 2)是否有违规操作 3)消防安全设施是否到位 4)现场是否存在危险源",
        "construction": "请分析这个施工现场视频画面，描述你看到的内容，重点关注：1)施工人员安全防护 2)施工设备和材料 3)围挡和安全标识 4)是否存在违规操作",
        "general": prompt,
    }
    effective_prompt = scene_prompts.get(scene, prompt)

    # 创建任务
    tasks[task_id] = {
        "task_id": task_id,
        "status": "uploaded",
        "filename": video.filename,
        "total_frames": 0,
        "analyzed_frames": 0,
        "frames": [],
        "summary": "",
        "video_info": {},
        "processing_time": 0,
        "created_at": datetime.now().isoformat(),
    }

    # 后台处理
    import asyncio
    asyncio.create_task(process_video(task_id, str(save_path), effective_prompt, int(interval)))

    return {"status": "success", "task_id": task_id}


@app.get("/api/task/{task_id}")
async def get_task_status(task_id: str):
    """获取任务状态和结果"""
    if task_id not in tasks:
        raise HTTPException(status_code=404, detail="任务不存在")

    task = tasks[task_id]
    return {
        "status": task["status"],
        "task_id": task["task_id"],
        "filename": task["filename"],
        "total_frames": task["total_frames"],
        "analyzed_frames": task["analyzed_frames"],
        "frames": [
            {
                "index": f["index"],
                "timestamp": f["timestamp"],
                "filename": f["filename"],
                "analysis": f["analysis"],
            }
            for f in task["frames"]
        ],
        "summary": task["summary"],
        "video_info": task["video_info"],
        "processing_time": task["processing_time"],
        "error": task.get("error"),
    }


@app.get("/api/frame/{task_id}/{filename}")
async def get_frame_image(task_id: str, filename: str):
    """获取分析帧图片"""
    if task_id not in tasks:
        raise HTTPException(status_code=404, detail="任务不存在")

    for f in tasks[task_id]["frames"]:
        if f["filename"] == filename:
            return FileResponse(f["filepath"], media_type="image/jpeg")

    raise HTTPException(status_code=404, detail="帧图片不存在")


@app.get("/api/health")
async def health():
    return {
        "status": "ok",
        "api_key_configured": bool(DASHSCOPE_API_KEY),
        "ffmpeg": shutil.which("ffmpeg") is not None,
        "tasks_count": len(tasks),
    }


if __name__ == "__main__":
    logger.info("=" * 50)
    logger.info("视频AI分析Demo服务启动")
    logger.info(f"API Key: {'已配置 ✅' if DASHSCOPE_API_KEY else '未配置 ❌'}")
    logger.info(f"ffmpeg: {'已安装 ✅' if shutil.which('ffmpeg') else '未安装 ❌'}")
    logger.info(f"上传目录: {UPLOAD_DIR}")
    logger.info(f"访问地址: http://0.0.0.0:8001")
    logger.info("=" * 50)
    uvicorn.run(app, host="0.0.0.0", port=8001)
