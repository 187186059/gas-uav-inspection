"""
UAV AI Service Configuration
配置文件 - Redis/DashScope/YOLO 配置

版本：v1.0
日期：2026-04-21
"""

import os
from typing import List, Optional
from pydantic import BaseModel, Field


class RedisConfig(BaseModel):
    """Redis 配置"""
    host: str = Field(default="localhost", description="Redis 主机地址")
    port: int = Field(default=6379, description="Redis 端口")
    db: int = Field(default=0, description="Redis 数据库")
    password: Optional[str] = Field(default=None, description="Redis 密码")
    
    # 队列配置
    pending_stream: str = Field(default="uav:pending", description="待推理队列")
    processing_stream: str = Field(default="uav:processing", description="处理中队列")
    result_stream: str = Field(default="uav:result", description="结果队列")
    
    @property
    def url(self) -> str:
        """Redis 连接 URL"""
        if self.password:
            return f"redis://:{self.password}@{self.host}:{self.port}/{self.db}"
        return f"redis://{self.host}:{self.port}/{self.db}"


class DashScopeConfig(BaseModel):
    """DashScope (通义千问) 配置"""
    api_key: str = Field(default="", description="DashScope API Key")
    base_url: str = Field(default="https://coding.dashscope.aliyuncs.com/v1", description="API Base URL")
    model: str = Field(default="qwen-vl-max", description="QwenVL 模型名称")
    timeout: int = Field(default=60, description="API 超时时间 (秒)")
    max_retries: int = Field(default=3, description="最大重试次数")


class YOLOConfig(BaseModel):
    """YOLO 配置"""
    model_path: str = Field(default="yolov8m.pt", description="YOLO 模型路径")
    confidence_threshold: float = Field(default=0.5, description="置信度阈值", ge=0.0, le=1.0)
    iou_threshold: float = Field(default=0.45, description="NMS IoU 阈值", ge=0.0, le=1.0)
    img_size: int = Field(default=640, description="输入图像尺寸")
    device: str = Field(default="cpu", description="推理设备 (cpu/cuda)")
    
    # VisDrone 类别映射
    visdrone_classes: List[str] = Field(
        default=[
            "pedestrian",      # 行人
            "people",          # 人 (骑行等)
            "bicycle",         # 自行车
            "car",             # 汽车
            "van",             # 面包车
            "truck",           # 卡车
            "tricycle",        # 三轮车
            "awning-tricycle", # 带篷三轮车
            "bus",             # 公交车
            "motor",           # 摩托车
        ],
        description="VisDrone 目标类别"
    )
    
    # 感兴趣类别 (可根据项目需求配置)
    target_classes: List[str] = Field(
        default=["pedestrian", "people", "truck", "car", "van", "bus"],
        description="感兴趣的目标类别"
    )


class ServiceConfig(BaseModel):
    """服务配置"""
    host: str = Field(default="0.0.0.0", description="服务监听地址")
    port: int = Field(default=8000, description="服务端口")
    debug: bool = Field(default=False, description="调试模式")
    log_level: str = Field(default="INFO", description="日志级别")
    
    # 图像处理
    max_image_size: int = Field(default=10 * 1024 * 1024, description="最大图片大小 (10MB)")
    allowed_image_types: List[str] = Field(
        default=["image/jpeg", "image/png", "image/webp"],
        description="允许的图片类型"
    )
    
    # 批处理
    batch_size: int = Field(default=4, description="批处理大小")
    worker_count: int = Field(default=2, description="工作进程数")


class Config(BaseModel):
    """总配置"""
    redis: RedisConfig = Field(default_factory=RedisConfig)
    dashscope: DashScopeConfig = Field(default_factory=DashScopeConfig)
    yolo: YOLOConfig = Field(default_factory=YOLOConfig)
    service: ServiceConfig = Field(default_factory=ServiceConfig)
    
    class Config:
        env_prefix = "UAV_"
        case_sensitive = False


def load_config() -> Config:
    """
    加载配置
    
    优先级:
    1. 环境变量 (UAV_前缀)
    2. .env 文件
    3. 默认值
    """
    # 从环境变量加载 DashScope API Key
    api_key = os.getenv("DASHSCOPE_API_KEY", os.getenv("QWENCODE_API_KEY", ""))
    base_url = os.getenv("QWENCODE_BASE_URL", "https://coding.dashscope.aliyuncs.com/v1")
    
    # 从环境变量加载 Zhipu API Key (备用)
    zhipu_api_key = os.getenv("ZHIPU_API_KEY", "")
    
    # 从环境变量加载 Redis 配置
    redis_host = os.getenv("REDIS_HOST", "localhost")
    redis_port = int(os.getenv("REDIS_PORT", "6379"))
    redis_password = os.getenv("REDIS_PASSWORD", "ruoyi123")
    
    # 从环境变量加载 YOLO 配置
    yolo_model_path = os.getenv("YOLO_MODEL_PATH", "yolov8m.pt")
    yolo_device = os.getenv("YOLO_DEVICE", "cpu")
    yolo_confidence = float(os.getenv("YOLO_CONFIDENCE", "0.5"))
    
    # 从环境变量加载服务配置
    service_host = os.getenv("SERVICE_HOST", "0.0.0.0")
    service_port = int(os.getenv("SERVICE_PORT", "8000"))
    service_debug = os.getenv("SERVICE_DEBUG", "false").lower() == "true"
    service_log_level = os.getenv("SERVICE_LOG_LEVEL", "INFO")
    
    cfg = Config(
        redis=RedisConfig(
            host=redis_host,
            port=redis_port,
            password=redis_password,
        ),
        dashscope=DashScopeConfig(
            api_key=api_key,
            base_url=base_url,
        ),
        yolo=YOLOConfig(
            model_path=yolo_model_path,
            device=yolo_device,
            confidence_threshold=yolo_confidence,
        ),
        service=ServiceConfig(
            host=service_host,
            port=service_port,
            debug=service_debug,
            log_level=service_log_level,
        ),
    )
    
    # 如果 DashScope API Key 未配置，尝试使用 Zhipu API Key
    if not cfg.dashscope.api_key and zhipu_api_key:
        cfg.dashscope.api_key = zhipu_api_key
    
    return cfg


# 全局配置实例
config = load_config()
