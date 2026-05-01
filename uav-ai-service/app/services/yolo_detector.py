"""
UAV AI Service - YOLO Detector
YOLO 目标检测服务

版本：v1.0
日期：2026-04-21
"""

import logging
import time
from pathlib import Path
from typing import List, Optional, Dict, Any
from datetime import datetime

import cv2
import numpy as np
from ultralytics import YOLO

from app.schemas import DetectionResult, BoundingBox, DetectionRequest
from app.config import config as global_config, YOLOConfig

logger = logging.getLogger(__name__)


class YOLODetector:
    """
    YOLO 目标检测器
    
    支持 VisDrone 数据集类别：
    - pedestrian: 行人
    - people: 人 (骑行等)
    - bicycle: 自行车
    - car: 汽车
    - van: 面包车
    - truck: 卡车
    - tricycle: 三轮车
    - awning-tricycle: 带篷三轮车
    - bus: 公交车
    - motor: 摩托车
    """
    
    # VisDrone 类别索引映射 (YOLO 默认输出)
    VISDRONE_CLASS_MAP = {
        0: "pedestrian",
        1: "people",
        2: "bicycle",
        3: "car",
        4: "van",
        5: "truck",
        6: "tricycle",
        7: "awning-tricycle",
        8: "bus",
        9: "motor",
    }
    
    def __init__(self, config: Optional[YOLOConfig] = None):
        """
        初始化 YOLO 检测器
        
        Args:
            config: YOLO 配置，使用默认配置如果为 None
        """
        self.config = config if config is not None else global_config.yolo
        self.model: Optional[YOLO] = None
        self._model_loaded = False
        self._last_load_time: Optional[datetime] = None
        
        logger.info(f"YOLO 检测器初始化完成，设备：{self.config.device}")
    
    def load_model(self, model_path: Optional[str] = None) -> bool:
        """
        加载 YOLO 模型
        
        Args:
            model_path: 模型路径，使用配置中的路径如果为 None
            
        Returns:
            bool: 加载是否成功
        """
        try:
            path = model_path or self.config.model_path
            
            # 检查模型文件是否存在
            model_file = Path(path)
            if not model_file.exists():
                # 尝试从 ultralytics 自动下载
                logger.info(f"模型文件不存在，尝试自动下载：{path}")
            
            logger.info(f"加载 YOLO 模型：{path}")
            start_time = time.time()
            
            self.model = YOLO(path)
            self.model.to(self.config.device)
            
            load_time = time.time() - start_time
            self._model_loaded = True
            self._last_load_time = datetime.now()
            
            logger.info(f"YOLO 模型加载完成，耗时：{load_time:.2f}秒")
            return True
            
        except Exception as e:
            logger.error(f"加载 YOLO 模型失败：{e}")
            self._model_loaded = False
            return False
    
    def unload_model(self):
        """卸载模型，释放内存"""
        self.model = None
        self._model_loaded = False
        logger.info("YOLO 模型已卸载")
    
    @property
    def is_loaded(self) -> bool:
        """检查模型是否已加载"""
        return self._model_loaded and self.model is not None
    
    def detect(
        self,
        image: np.ndarray,
        confidence_threshold: Optional[float] = None,
        target_classes: Optional[List[str]] = None,
    ) -> List[DetectionResult]:
        """
        执行目标检测
        
        Args:
            image: OpenCV 图像数组 (BGR 格式)
            confidence_threshold: 置信度阈值，使用配置中的值如果为 None
            target_classes: 目标类别列表，使用配置中的值如果为 None
            
        Returns:
            List[DetectionResult]: 检测结果列表
        """
        if not self.is_loaded:
            raise RuntimeError("YOLO 模型未加载，请先调用 load_model()")
        
        start_time = time.time()
        
        # 使用配置的阈值
        conf = confidence_threshold or self.config.confidence_threshold
        classes = target_classes or self.config.target_classes
        
        # 执行推理
        results = self.model.predict(
            source=image,
            conf=conf,
            iou=self.config.iou_threshold,
            imgsz=self.config.img_size,
            device=self.config.device,
            verbose=False,
        )
        
        # 解析结果
        detections = self._parse_results(
            results[0],
            conf,
            classes,
        )
        
        processing_time = time.time() - start_time
        logger.debug(f"YOLO 检测完成，检测到 {len(detections)} 个目标，耗时：{processing_time:.3f}秒")
        
        return detections
    
    def detect_from_url(
        self,
        image_url: str,
        confidence_threshold: Optional[float] = None,
        target_classes: Optional[List[str]] = None,
    ) -> List[DetectionResult]:
        """
        从 URL 加载图片并执行检测
        
        Args:
            image_url: 图片 URL
            confidence_threshold: 置信度阈值
            target_classes: 目标类别列表
            
        Returns:
            List[DetectionResult]: 检测结果列表
        """
        import requests
        
        # 下载图片
        logger.debug(f"下载图片：{image_url}")
        response = requests.get(image_url, timeout=30)
        response.raise_for_status()
        
        # 解码图片
        image_array = np.frombuffer(response.content, dtype=np.uint8)
        image = cv2.imdecode(image_array, cv2.IMREAD_COLOR)
        
        if image is None:
            raise ValueError("无法解码图片")
        
        return self.detect(image, confidence_threshold, target_classes)
    
    def detect_from_file(
        self,
        image_path: str,
        confidence_threshold: Optional[float] = None,
        target_classes: Optional[List[str]] = None,
    ) -> List[DetectionResult]:
        """
        从文件加载图片并执行检测
        
        Args:
            image_path: 图片文件路径
            confidence_threshold: 置信度阈值
            target_classes: 目标类别列表
            
        Returns:
            List[DetectionResult]: 检测结果列表
        """
        # 加载图片
        image = cv2.imread(image_path)
        
        if image is None:
            raise ValueError(f"无法加载图片：{image_path}")
        
        return self.detect(image, confidence_threshold, target_classes)
    
    def _parse_results(
        self,
        result,
        confidence_threshold: float,
        target_classes: Optional[List[str]] = None,
    ) -> List[DetectionResult]:
        """
        解析 YOLO 检测结果
        
        Args:
            result: YOLO 推理结果
            confidence_threshold: 置信度阈值
            target_classes: 目标类别列表
            
        Returns:
            List[DetectionResult]: 检测结果列表
        """
        detections = []
        
        # 获取边界框和置信度
        boxes = result.boxes
        
        if boxes is None or len(boxes) == 0:
            return detections
        
        for i in range(len(boxes)):
            # 获取置信度
            conf = float(boxes.conf[i])
            
            # 过滤低置信度
            if conf < confidence_threshold:
                continue
            
            # 获取类别
            class_id = int(boxes.cls[i])
            class_name = self.VISDRONE_CLASS_MAP.get(class_id, f"class_{class_id}")
            
            # 过滤非目标类别
            if target_classes and class_name not in target_classes:
                continue
            
            # 获取边界框
            bbox_coords = boxes.xyxy[i].cpu().numpy()
            x1, y1, x2, y2 = bbox_coords.tolist()
            
            # 创建检测结果
            detection = DetectionResult(
                target_id=f"target_{datetime.now().strftime('%Y%m%d%H%M%S')}_{i}",
                target_type=class_name,
                confidence=round(conf, 4),
                bbox=BoundingBox(
                    x1=round(x1, 2),
                    y1=round(y1, 2),
                    x2=round(x2, 2),
                    y2=round(y2, 2),
                ),
                timestamp=datetime.now(),
            )
            
            detections.append(detection)
        
        # 按置信度排序
        detections.sort(key=lambda x: x.confidence, reverse=True)
        
        return detections
    
    def get_model_info(self) -> Dict[str, Any]:
        """
        获取模型信息
        
        Returns:
            Dict[str, Any]: 模型信息字典
        """
        return {
            "model_path": self.config.model_path,
            "device": self.config.device,
            "img_size": self.config.img_size,
            "confidence_threshold": self.config.confidence_threshold,
            "iou_threshold": self.config.iou_threshold,
            "target_classes": self.config.target_classes,
            "visdrone_classes": self.config.visdrone_classes,
            "loaded": self.is_loaded,
            "last_load_time": self._last_load_time.isoformat() if self._last_load_time else None,
        }


# 全局检测器实例
_detector: Optional[YOLODetector] = None


def get_detector() -> YOLODetector:
    """获取全局 YOLO 检测器实例"""
    global _detector
    if _detector is None:
        _detector = YOLODetector()
    return _detector


def init_detector(model_path: Optional[str] = None) -> bool:
    """
    初始化全局检测器
    
    Args:
        model_path: 模型路径
        
    Returns:
        bool: 初始化是否成功
    """
    global _detector
    _detector = YOLODetector()
    return _detector.load_model(model_path)
