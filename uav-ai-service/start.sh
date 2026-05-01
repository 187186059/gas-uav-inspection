#!/bin/bash

# UAV AI Service 启动脚本
# 无人机 AI 检测微服务

set -e

echo "======================================"
echo "  UAV AI Detection Service"
echo "  无人机 AI 检测微服务"
echo "======================================"

# 切换到项目目录
cd /root/projects/uav-gis-inspection/uav-ai-service

# 设置环境变量
export DASHSCOPE_API_KEY=sk-sp-5d3f0961b7284a4196f63b0f28c4772f
export ZHIPU_API_KEY=18899f8ac1174143a28fa4d1f712e9e1.OebjOy7csjhd6gmu

# 可选：设置其他环境变量
# export REDIS_HOST=localhost
# export REDIS_PORT=6379
# export YOLO_MODEL_PATH=yolov8m.pt
# export YOLO_DEVICE=cpu
# export SERVICE_LOG_LEVEL=INFO

echo "✅ 环境变量已设置"
echo "📁 工作目录：$(pwd)"
echo "🚀 启动服务..."
echo ""

# 启动 FastAPI 服务
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
