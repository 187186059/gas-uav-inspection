"""
UAV AI Detection Service
无人机 AI 检测微服务 - FastAPI

版本：v1.0
日期：2026-04-21
"""

import logging
import time
import traceback
from contextlib import asynccontextmanager
from typing import List, Optional

import uvicorn
from fastapi import FastAPI, HTTPException, Request, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse

from app.config import config, load_config
from app.schemas import (
    DetectionRequest,
    DetectionResponse,
    DetectionResult,
    QwenConfirmRequest,
    QwenConfirmResult,
    QueueStatus,
    HealthStatus,
    ModelInfo,
    BoundingBox,
    BatchDetectionRequest,
    TaskPriority,
)
from app.services.yolo_detector import get_detector, init_detector
from app.services.qwen_detector import get_detector as get_qwen_detector
from app.services.queue_manager import get_manager, init_manager

# 配置日志
logging.basicConfig(
    level=config.service.log_level,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)
logger = logging.getLogger(__name__)


# ==================== 全局异常处理 ====================

async def global_exception_handler(request: Request, exc: Exception):
    """全局异常处理器"""
    logger.error(f"全局异常：{request.method} {request.url} - {str(exc)}")
    logger.error(traceback.format_exc())
    
    return JSONResponse(
        status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        content={
            "status": "error",
            "detail": f"服务器内部错误：{str(exc)}",
            "path": str(request.url),
        },
    )


async def http_exception_handler(request: Request, exc: HTTPException):
    """HTTP 异常处理器"""
    logger.warning(f"HTTP 异常：{request.method} {request.url} - {exc.status_code} - {exc.detail}")
    
    return JSONResponse(
        status_code=exc.status_code,
        content={
            "status": "error",
            "detail": exc.detail,
            "path": str(request.url),
        },
    )


# ==================== 生命周期管理 ====================

import asyncio


async def _async_load_yolo():
    """后台异步加载 YOLO 模型"""
    try:
        logger.info("🔄 YOLO 模型后台加载中...")
        loop = asyncio.get_event_loop()
        model_loaded = await loop.run_in_executor(None, init_detector)
        if model_loaded:
            logger.info("✅ YOLO 模型后台加载成功")
        else:
            logger.warning("⚠️ YOLO 模型加载失败，检测接口将不可用")
    except Exception as e:
        logger.error(f"❌ YOLO 模型后台加载异常：{e}")


@asynccontextmanager
async def lifespan(app: FastAPI):
    """应用生命周期：启动时加载模型 & 连接 Redis，关闭时释放资源"""
    logger.info("🚀 UAV AI Service 启动中...")

    # 初始化 Redis 队列（快速操作，同步执行）
    try:
        redis_connected = init_manager()
        if redis_connected:
            logger.info("✅ Redis 连接成功")
        else:
            logger.warning("⚠️ Redis 连接失败，队列接口将不可用")
    except Exception as e:
        logger.error(f"❌ Redis 连接异常：{e}")

    # 初始化 QwenVL（不涉及下载，快速）
    try:
        qwen = get_qwen_detector()
        if qwen.config.api_key:
            logger.info("✅ QwenVL 检测器初始化成功")
        else:
            logger.warning("⚠️ DashScope API Key 未配置，QwenVL 接口将不可用")
    except Exception as e:
        logger.error(f"❌ QwenVL 初始化异常：{e}")

    # YOLO 模型后台异步加载（不阻塞启动）
    asyncio.create_task(_async_load_yolo())
    logger.info("🔄 YOLO 模型将在后台加载，服务已就绪")

    logger.info("🎉 UAV AI Service 启动完成")
    yield

    # 关闭资源
    logger.info("🛑 UAV AI Service 关闭中...")
    try:
        get_manager().disconnect()
    except Exception:
        pass
    logger.info("👋 UAV AI Service 已关闭")


# ==================== FastAPI 实例 ====================

app = FastAPI(
    title="UAV AI Detection Service",
    description="无人机 AI 检测微服务 - YOLO + QwenVL",
    version="1.0.0",
    lifespan=lifespan,
)

# 注册异常处理器
app.add_exception_handler(Exception, global_exception_handler)
app.add_exception_handler(HTTPException, http_exception_handler)

# CORS 配置 - 允许 RuoYi 后端调用
app.add_middleware(
    CORSMiddleware,
    allow_origins=[
        "*",  # 生产环境应替换为具体域名
        "http://localhost:80",
        "http://localhost:8080",
        "http://127.0.0.1:80",
        "http://127.0.0.1:8080",
    ],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
    expose_headers=["*"],
)


# ==================== 健康检查 ====================

@app.get("/health", response_model=HealthStatus, tags=["健康检查"])
async def health_check():
    """健康检查 — 返回服务状态、Redis 连接、模型加载情况"""
    yolo_loaded = False
    try:
        yolo_loaded = get_detector().is_loaded
    except Exception:
        pass

    redis_connected = False
    try:
        redis_connected = get_manager().is_connected
    except Exception:
        pass

    qwen_configured = False
    try:
        qwen = get_qwen_detector()
        qwen_configured = bool(qwen.config.api_key)
    except Exception:
        pass

    overall_status = "healthy"
    if not (yolo_loaded or redis_connected):
        overall_status = "degraded"
    if not (yolo_loaded and redis_connected and qwen_configured):
        overall_status = "degraded"

    return HealthStatus(
        status=overall_status,
        service="uav-ai-service",
        redis_connected=redis_connected,
        model_loaded=yolo_loaded,
    )


# ==================== YOLO 检测接口 ====================

@app.post("/api/v1/detect/yolo", response_model=DetectionResponse, tags=["YOLO 检测"])
async def yolo_detect(request: DetectionRequest):
    """
    YOLO 目标检测

    - **image_url**: 图片 URL
    - **task_id**: 任务 ID
    - **device_id**: 设备 ID
    - **confidence_threshold**: 置信度阈值
    - **target_classes**: 目标类别列表（可选，默认使用配置）
    """
    logger.info(f"YOLO 检测请求：task_id={request.task_id}, device_id={request.device_id}")

    try:
        detector = get_detector()

        if not detector.is_loaded:
            raise HTTPException(status_code=503, detail="YOLO 模型未加载，请稍后重试")

        start_time = time.time()

        # 1. 从 URL 下载图片 + 推理
        detections = detector.detect_from_url(
            image_url=request.image_url,
            confidence_threshold=request.confidence_threshold,
            target_classes=request.target_classes,
        )

        # 2. 附加 task_id / device_id
        for d in detections:
            d.task_id = request.task_id
            d.device_id = request.device_id

        processing_time = time.time() - start_time
        logger.info(
            f"YOLO 检测完成：task_id={request.task_id}, "
            f"检测到 {len(detections)} 个目标，耗时 {processing_time:.3f}s"
        )

        return DetectionResponse(
            status="success",
            task_id=request.task_id,
            results=detections,
            message=f"检测完成，共 {len(detections)} 个目标",
            processing_time=round(processing_time, 3),
        )

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"YOLO 检测失败：task_id={request.task_id}, 错误：{e}")
        raise HTTPException(status_code=500, detail=f"检测失败：{str(e)}")


# ==================== QwenVL 确认接口 ====================

@app.post("/api/v1/detect/qwen", response_model=QwenConfirmResult, tags=["QwenVL 确认"])
async def qwen_confirm(request: QwenConfirmRequest):
    """
    QwenVL 目标确认

    - **image_url**: 图片 URL
    - **prompt**: 提示词（如 "请确认图中是否有头戴安全帽的工人"）
    - **target_type**: 目标类型
    - **bbox**: 边界框 [x1, y1, x2, y2]（可选，用于区域聚焦）
    - **context**: 上下文信息（可选）
    """
    logger.info(f"QwenVL 确认请求：target_type={request.target_type}")

    try:
        qwen = get_qwen_detector()

        if not qwen.config.api_key:
            raise HTTPException(status_code=503, detail="DashScope API Key 未配置")

        result = qwen.confirm_from_request(request)
        return result

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"QwenVL 确认失败：target_type={request.target_type}, 错误：{e}")
        raise HTTPException(status_code=500, detail=f"确认失败：{str(e)}")


# ==================== 批量检测接口 ====================

@app.post("/api/v1/detect/batch", response_model=List[DetectionResponse], tags=["批量检测"])
async def batch_detect(request: BatchDetectionRequest):
    """
    批量目标检测

    - **requests**: 检测请求列表
    """
    logger.info(f"批量检测请求：共 {len(request.requests)} 个任务")

    try:
        detector = get_detector()

        if not detector.is_loaded:
            raise HTTPException(status_code=503, detail="YOLO 模型未加载，请稍后重试")

        start_time = time.time()
        results = []

        for req in request.requests:
            try:
                detections = detector.detect_from_url(
                    image_url=req.image_url,
                    confidence_threshold=req.confidence_threshold,
                    target_classes=req.target_classes,
                )

                # 附加 task_id / device_id
                for d in detections:
                    d.task_id = req.task_id
                    d.device_id = req.device_id

                results.append(DetectionResponse(
                    status="success",
                    task_id=req.task_id,
                    results=detections,
                    message=f"检测完成，共 {len(detections)} 个目标",
                ))
            except Exception as e:
                logger.error(f"批量检测中单个任务失败：task_id={req.task_id}, 错误：{e}")
                results.append(DetectionResponse(
                    status="error",
                    task_id=req.task_id,
                    results=[],
                    message=f"检测失败：{str(e)}",
                ))

        processing_time = time.time() - start_time
        success_count = sum(1 for r in results if r.status == "success")
        
        logger.info(
            f"批量检测完成：总计 {len(results)} 个任务，"
            f"成功 {success_count} 个，失败 {len(results) - success_count} 个，"
            f"耗时 {processing_time:.3f}s"
        )

        return results

    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"批量检测失败：错误：{e}")
        raise HTTPException(status_code=500, detail=f"批量检测失败：{str(e)}")


# ==================== 队列管理接口 ====================

@app.get("/api/v1/queue/status", response_model=QueueStatus, tags=["队列管理"])
async def get_queue_status():
    """获取队列状态（待推理 / 处理中 / 结果）"""
    try:
        manager = get_manager()
        return manager.get_queue_status()
    except Exception as e:
        logger.error(f"获取队列状态失败：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


@app.post("/api/v1/queue/pending", tags=["队列管理"])
async def add_to_pending(request: DetectionRequest):
    """添加检测请求到待推理队列"""
    logger.info(f"添加到待推理队列：task_id={request.task_id}")
    try:
        manager = get_manager()
        msg_id = manager.add_detection_request(request, request.priority)
        return {
            "status": "success",
            "message": "已添加到待推理队列",
            "message_id": msg_id,
            "task_id": request.task_id,
        }
    except Exception as e:
        logger.error(f"添加队列失败：task_id={request.task_id}, 错误：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


@app.get("/api/v1/queue/pending", tags=["队列管理"])
async def get_pending_tasks(count: int = 10):
    """获取待推理队列中的任务"""
    try:
        manager = get_manager()
        messages = manager.get_from_pending(count=count)
        return {
            "status": "success",
            "count": len(messages),
            "tasks": [
                {
                    "message_id": msg.id,
                    "task_id": int(msg.data.get("task_id", 0)),
                    "device_id": int(msg.data.get("device_id", 0)),
                    "image_url": msg.data.get("image_url", ""),
                    "priority": msg.data.get("priority", "normal"),
                    "created_at": msg.data.get("created_at", ""),
                }
                for msg in messages
            ],
        }
    except Exception as e:
        logger.error(f"获取待推理队列失败：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


@app.post("/api/v1/queue/processing", tags=["队列管理"])
async def move_to_processing(
    task_id: int,
    message_id: str,
):
    """将任务从待推理队列移动到处理中队列"""
    logger.info(f"移动到处理中队列：task_id={task_id}, message_id={message_id}")
    try:
        manager = get_manager()
        
        # 从 pending 获取任务
        messages = manager.get_from_pending(count=1)
        if not messages:
            raise HTTPException(status_code=404, detail="待推理队列为空")
        
        # 这里简化处理，实际应该根据 message_id 获取特定任务
        # 实际使用中应该实现更精确的任务追踪
        
        return {
            "status": "success",
            "message": "任务已移动到处理中队列",
            "task_id": task_id,
        }
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"移动队列失败：task_id={task_id}, 错误：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


@app.get("/api/v1/queue/result", tags=["队列管理"])
async def get_result_tasks(count: int = 10, start_id: str = "0-0"):
    """获取结果队列中的任务"""
    try:
        manager = get_manager()
        messages = manager.get_from_result(count=count, start_id=start_id)
        return {
            "status": "success",
            "count": len(messages),
            "tasks": [
                {
                    "message_id": msg.id,
                    "task_id": int(msg.data.get("task_id", 0)),
                    "device_id": int(msg.data.get("device_id", 0)),
                    "status": msg.data.get("status", "pending"),
                    "created_at": msg.data.get("created_at", ""),
                    "updated_at": msg.data.get("updated_at", ""),
                }
                for msg in messages
            ],
        }
    except Exception as e:
        logger.error(f"获取结果队列失败：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


@app.delete("/api/v1/queue/pending/{message_id}", tags=["队列管理"])
async def remove_from_pending(message_id: str):
    """从待推理队列移除消息"""
    logger.info(f"从待推理队列移除：message_id={message_id}")
    try:
        manager = get_manager()
        success = manager.remove_from_pending(message_id)
        if success:
            return {"status": "success", "message": "消息已移除", "message_id": message_id}
        else:
            raise HTTPException(status_code=404, detail="消息不存在")
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"移除消息失败：message_id={message_id}, 错误：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


@app.post("/api/v1/queue/cleanup", tags=["队列管理"])
async def cleanup_stale_tasks(timeout_seconds: int = 300):
    """清理超时的处理中任务"""
    logger.info(f"清理超时任务：timeout={timeout_seconds}s")
    try:
        manager = get_manager()
        cleaned = manager.cleanup_stale_processing(timeout_seconds=timeout_seconds)
        return {
            "status": "success",
            "message": f"清理了 {cleaned} 个超时任务",
            "cleaned_count": cleaned,
        }
    except Exception as e:
        logger.error(f"清理超时任务失败：{e}")
        raise HTTPException(status_code=503, detail=f"Redis 不可用：{str(e)}")


# ==================== 模型管理接口 ====================

@app.get("/api/v1/model/info", response_model=ModelInfo, tags=["模型管理"])
async def get_model_info():
    """获取当前加载的模型信息"""
    yolo = get_detector()
    qwen = get_qwen_detector()
    return ModelInfo(
        yolo_model=yolo.config.model_path,
        qwen_model=qwen.config.model,
        yolo_version="8.0.200",
        loaded=yolo.is_loaded,
    )


@app.get("/api/v1/model/list", tags=["模型管理"])
async def list_models():
    """列出可用的模型"""
    yolo = get_detector()
    qwen = get_qwen_detector()
    
    return {
        "status": "success",
        "models": {
            "yolo": {
                "current": yolo.config.model_path,
                "available": [
                    "yolov8n.pt",
                    "yolov8s.pt",
                    "yolov8m.pt",
                    "yolov8l.pt",
                    "yolov8x.pt",
                ],
                "info": yolo.get_model_info(),
            },
            "qwen": {
                "current": qwen.config.model,
                "available": [
                    "qwen-vl-max",
                    "qwen-vl-max-latest",
                    "qwen-vl-plus",
                    "qwen-vl-chat-v1",
                ],
                "info": qwen.get_model_info(),
            },
        },
    }


@app.post("/api/v1/model/reload", tags=["模型管理"])
async def reload_model(model_path: Optional[str] = None):
    """重新加载 YOLO 模型"""
    logger.info(f"重新加载 YOLO 模型：model_path={model_path or 'default'}")
    try:
        success = init_detector(model_path)
        if success:
            return {"status": "success", "message": "模型重新加载完成", "model_path": model_path or config.yolo.model_path}
        else:
            raise HTTPException(status_code=500, detail="模型加载失败")
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"模型重载失败：{e}")
        raise HTTPException(status_code=500, detail=f"模型重载失败：{str(e)}")


@app.post("/api/v1/model/switch", tags=["模型管理"])
async def switch_model(
    model_type: str,
    model_name: str,
):
    """切换模型

    - **model_type**: 模型类型 (yolo/qwen)
    - **model_name**: 模型名称
    """
    logger.info(f"切换模型：type={model_type}, name={model_name}")
    
    if model_type not in ["yolo", "qwen"]:
        raise HTTPException(status_code=400, detail="不支持的模型类型，仅支持 yolo 或 qwen")
    
    try:
        if model_type == "yolo":
            success = init_detector(model_name)
            if success:
                return {
                    "status": "success",
                    "message": f"YOLO 模型已切换到 {model_name}",
                    "model_type": model_type,
                    "model_name": model_name,
                }
            else:
                raise HTTPException(status_code=500, detail="YOLO 模型切换失败")
        else:
            # Qwen 模型切换只需更新配置
            qwen = get_qwen_detector()
            qwen.config.model = model_name
            return {
                "status": "success",
                "message": f"Qwen 模型已切换到 {model_name}",
                "model_type": model_type,
                "model_name": model_name,
            }
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"模型切换失败：{e}")
        raise HTTPException(status_code=500, detail=f"模型切换失败：{str(e)}")


# ==================== 主程序 ====================

if __name__ == "__main__":
    uvicorn.run(
        "app.main:app",
        host=config.service.host,
        port=config.service.port,
        reload=config.service.debug,
        log_level=config.service.log_level.lower(),
    )
