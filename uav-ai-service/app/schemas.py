"""
UAV AI Service Schemas
Pydantic 数据模型定义

版本：v1.0
日期：2026-04-21
"""

from datetime import datetime
from enum import Enum
from typing import List, Optional, Dict, Any
from pydantic import BaseModel, Field


# ==================== 枚举类型 ====================

class TargetType(str, Enum):
    """目标类型枚举 (VisDrone 类别)"""
    PEDESTRIAN = "pedestrian"       # 行人
    PEOPLE = "people"               # 人 (骑行等)
    BICYCLE = "bicycle"             # 自行车
    CAR = "car"                     # 汽车
    VAN = "van"                     # 面包车
    TRUCK = "truck"                 # 卡车
    TRICYCLE = "tricycle"           # 三轮车
    AWNING_TRICYCLE = "awning-tricycle"  # 带篷三轮车
    BUS = "bus"                     # 公交车
    MOTOR = "motor"                 # 摩托车


class DetectionStatus(str, Enum):
    """检测状态枚举"""
    PENDING = "pending"         # 待处理
    PROCESSING = "processing"   # 处理中
    COMPLETED = "completed"     # 已完成
    FAILED = "failed"           # 失败
    CONFIRMED = "confirmed"     # 已确认 (QwenVL)
    REJECTED = "rejected"       # 已拒绝 (QwenVL)


class TaskPriority(str, Enum):
    """任务优先级"""
    LOW = "low"
    NORMAL = "normal"
    HIGH = "high"
    URGENT = "urgent"


# ==================== 请求模型 ====================

class DetectionRequest(BaseModel):
    """检测请求"""
    image_url: str = Field(..., description="图片 URL")
    task_id: int = Field(..., description="任务 ID")
    device_id: int = Field(..., description="设备 ID")
    confidence_threshold: float = Field(default=0.5, ge=0.0, le=1.0, description="置信度阈值")
    target_classes: Optional[List[str]] = Field(default=None, description="目标类别列表")
    priority: TaskPriority = Field(default=TaskPriority.NORMAL, description="任务优先级")
    
    class Config:
        json_schema_extra = {
            "example": {
                "image_url": "http://example.com/image.jpg",
                "task_id": 1001,
                "device_id": 1,
                "confidence_threshold": 0.5,
                "target_classes": ["pedestrian", "car", "truck"],
                "priority": "normal"
            }
        }


class QwenConfirmRequest(BaseModel):
    """QwenVL 确认请求"""
    image_url: str = Field(..., description="图片 URL")
    prompt: str = Field(..., description="提示词")
    target_type: str = Field(..., description="目标类型")
    bbox: Optional[List[float]] = Field(default=None, description="边界框 [x1, y1, x2, y2]")
    context: Optional[Dict[str, Any]] = Field(default=None, description="上下文信息")
    
    class Config:
        json_schema_extra = {
            "example": {
                "image_url": "http://example.com/image.jpg",
                "prompt": "请确认图中是否有头戴安全帽的工人",
                "target_type": "pedestrian",
                "bbox": [100, 100, 200, 300],
                "context": {"task_id": 1001, "device_id": 1}
            }
        }


class BatchDetectionRequest(BaseModel):
    """批量检测请求"""
    requests: List[DetectionRequest] = Field(..., description="检测请求列表")
    
    class Config:
        json_schema_extra = {
            "example": {
                "requests": [
                    {
                        "image_url": "http://example.com/image1.jpg",
                        "task_id": 1001,
                        "device_id": 1
                    },
                    {
                        "image_url": "http://example.com/image2.jpg",
                        "task_id": 1002,
                        "device_id": 1
                    }
                ]
            }
        }


# ==================== 响应模型 ====================

class BoundingBox(BaseModel):
    """边界框"""
    x1: float = Field(..., description="左上角 X 坐标")
    y1: float = Field(..., description="左上角 Y 坐标")
    x2: float = Field(..., description="右下角 X 坐标")
    y2: float = Field(..., description="右下角 Y 坐标")
    
    @property
    def width(self) -> float:
        return self.x2 - self.x1
    
    @property
    def height(self) -> float:
        return self.y2 - self.y1
    
    @property
    def area(self) -> float:
        return self.width * self.height
    
    def to_list(self) -> List[float]:
        return [self.x1, self.y1, self.x2, self.y2]


class DetectionResult(BaseModel):
    """检测结果"""
    target_id: str = Field(..., description="目标 ID")
    target_type: str = Field(..., description="目标类型")
    confidence: float = Field(..., ge=0.0, le=1.0, description="置信度")
    bbox: BoundingBox = Field(..., description="边界框")
    timestamp: datetime = Field(default_factory=datetime.now, description="检测时间")
    task_id: Optional[int] = Field(default=None, description="任务 ID")
    device_id: Optional[int] = Field(default=None, description="设备 ID")
    
    class Config:
        json_schema_extra = {
            "example": {
                "target_id": "target_001",
                "target_type": "pedestrian",
                "confidence": 0.85,
                "bbox": {"x1": 100, "y1": 100, "x2": 200, "y2": 300},
                "timestamp": "2026-04-21T13:20:00Z",
                "task_id": 1001,
                "device_id": 1
            }
        }


class QwenConfirmResult(BaseModel):
    """QwenVL 确认结果"""
    confirmed: bool = Field(..., description="是否确认")
    result: str = Field(..., description="确认结果描述")
    confidence: float = Field(..., ge=0.0, le=1.0, description="置信度")
    reasoning: Optional[str] = Field(default=None, description="推理过程")
    timestamp: datetime = Field(default_factory=datetime.now, description="确认时间")
    
    class Config:
        json_schema_extra = {
            "example": {
                "confirmed": True,
                "result": "检测到头戴黄色安全头盔和身穿黄色安全背心的工人",
                "confidence": 0.92,
                "reasoning": "图像中可见明显的安全装备特征",
                "timestamp": "2026-04-21T13:20:00Z"
            }
        }


class DetectionResponse(BaseModel):
    """检测响应"""
    status: str = Field(..., description="状态")
    task_id: int = Field(..., description="任务 ID")
    results: List[DetectionResult] = Field(default_factory=list, description="检测结果列表")
    message: Optional[str] = Field(default=None, description="消息")
    processing_time: Optional[float] = Field(default=None, description="处理时间 (秒)")
    
    class Config:
        json_schema_extra = {
            "example": {
                "status": "success",
                "task_id": 1001,
                "results": [
                    {
                        "target_id": "target_001",
                        "target_type": "pedestrian",
                        "confidence": 0.85,
                        "bbox": {"x1": 100, "y1": 100, "x2": 200, "y2": 300},
                        "timestamp": "2026-04-21T13:20:00Z"
                    }
                ],
                "message": "检测完成",
                "processing_time": 0.523
            }
        }


# ==================== 队列相关模型 ====================

class QueueItem(BaseModel):
    """队列项"""
    task_id: int = Field(..., description="任务 ID")
    device_id: int = Field(..., description="设备 ID")
    image_url: str = Field(..., description="图片 URL")
    status: DetectionStatus = Field(default=DetectionStatus.PENDING, description="状态")
    priority: TaskPriority = Field(default=TaskPriority.NORMAL, description="优先级")
    created_at: datetime = Field(default_factory=datetime.now, description="创建时间")
    updated_at: Optional[datetime] = Field(default=None, description="更新时间")
    error_message: Optional[str] = Field(default=None, description="错误信息")


class QueueStatus(BaseModel):
    """队列状态"""
    pending_count: int = Field(..., description="待处理数量")
    processing_count: int = Field(..., description="处理中数量")
    result_count: int = Field(..., description="结果数量")
    last_updated: datetime = Field(default_factory=datetime.now, description="最后更新时间")
    
    class Config:
        json_schema_extra = {
            "example": {
                "pending_count": 5,
                "processing_count": 2,
                "result_count": 100,
                "last_updated": "2026-04-21T13:20:00Z"
            }
        }


# ==================== 模型管理模型 ====================

class ModelInfo(BaseModel):
    """模型信息"""
    yolo_model: str = Field(..., description="YOLO 模型名称")
    qwen_model: str = Field(..., description="Qwen 模型名称")
    yolo_version: str = Field(..., description="YOLO 版本")
    last_updated: datetime = Field(default_factory=datetime.now, description="最后更新时间")
    loaded: bool = Field(default=True, description="是否已加载")


class HealthStatus(BaseModel):
    """健康状态"""
    status: str = Field(..., description="状态")
    timestamp: datetime = Field(default_factory=datetime.now, description="时间戳")
    service: str = Field(..., description="服务名称")
    version: str = Field(default="1.0.0", description="版本号")
    redis_connected: bool = Field(default=False, description="Redis 连接状态")
    model_loaded: bool = Field(default=False, description="模型加载状态")
