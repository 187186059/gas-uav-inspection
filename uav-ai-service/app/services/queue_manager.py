"""
UAV AI Service - Queue Manager
Redis Stream 队列管理服务

版本：v1.0
日期：2026-04-21
"""

import json
import logging
import time
from datetime import datetime
from typing import Optional, Dict, Any, List, Tuple
from dataclasses import dataclass, asdict

import redis
from redis.exceptions import RedisError

from app.schemas import QueueItem, QueueStatus, DetectionStatus, TaskPriority, DetectionRequest
from app.config import config as global_config, RedisConfig

logger = logging.getLogger(__name__)


@dataclass
class StreamMessage:
    """Stream 消息数据类"""
    id: str
    data: Dict[str, Any]
    timestamp: datetime


class QueueManager:
    """
    Redis Stream 队列管理器
    
    管理三个队列:
    - pending: 待推理队列
    - processing: 处理中队列
    - result: 结果队列
    
    使用 Redis Stream 数据结构，支持:
    - 生产者 - 消费者模式
    - 消息确认机制
    - 消息持久化
    """
    
    def __init__(self, config: Optional[RedisConfig] = None):
        """
        初始化队列管理器
        
        Args:
            config: Redis 配置，使用默认配置如果为 None
        """
        self.config = config if config is not None else global_config.redis
        self._redis: Optional[redis.Redis] = None
        self._connected = False
        
        logger.info(f"队列管理器初始化完成，Redis: {self.config.host}:{self.config.port}")
    
    def connect(self) -> bool:
        """
        连接 Redis
        
        Returns:
            bool: 连接是否成功
        """
        try:
            self._redis = redis.Redis(
                host=self.config.host,
                port=self.config.port,
                db=self.config.db,
                password=self.config.password,
                decode_responses=True,
                socket_connect_timeout=5,
                socket_timeout=5,
            )
            
            # 测试连接
            self._redis.ping()
            self._connected = True
            
            logger.info(f"Redis 连接成功：{self.config.host}:{self.config.port}")
            return True
            
        except RedisError as e:
            logger.error(f"Redis 连接失败：{e}")
            self._connected = False
            return False
    
    def disconnect(self):
        """断开 Redis 连接"""
        if self._redis:
            self._redis.close()
            self._redis = None
        self._connected = False
        logger.info("Redis 连接已断开")
    
    @property
    def is_connected(self) -> bool:
        """检查是否已连接"""
        if not self._connected or not self._redis:
            # 尝试自动重连
            return self.connect()
        try:
            self._redis.ping()
            return True
        except RedisError:
            self._connected = False
            return False
    
    def _ensure_connection(self):
        """确保连接存在"""
        if not self.is_connected:
            raise RedisError("Redis 未连接")
    
    # ==================== 待推理队列操作 ====================
    
    def add_to_pending(self, item: QueueItem) -> str:
        """
        添加到待推理队列
        
        Args:
            item: 队列项
            
        Returns:
            str: 消息 ID
        """
        self._ensure_connection()
        
        data = self._serialize_item(item)
        message_id = self._redis.xadd(
            self.config.pending_stream,
            data,
            maxlen=10000,  # 保留最近 10000 条消息
        )
        
        logger.debug(f"添加到待推理队列：task_id={item.task_id}, message_id={message_id}")
        return message_id
    
    def add_detection_request(self, request: DetectionRequest, priority: TaskPriority = TaskPriority.NORMAL) -> str:
        """
        添加检测请求到待推理队列
        
        Args:
            request: 检测请求
            priority: 优先级
            
        Returns:
            str: 消息 ID
        """
        item = QueueItem(
            task_id=request.task_id,
            device_id=request.device_id,
            image_url=request.image_url,
            status=DetectionStatus.PENDING,
            priority=priority,
        )
        return self.add_to_pending(item)
    
    def get_from_pending(self, count: int = 1, block_ms: int = 0) -> List[StreamMessage]:
        """
        从待推理队列获取消息
        
        Args:
            count: 获取消息数量
            block_ms: 阻塞时间 (毫秒)，0 表示不阻塞
            
        Returns:
            List[StreamMessage]: 消息列表
        """
        self._ensure_connection()
        
        # 使用 XREADGROUP 需要消费者组，这里使用 XREAD 简化
        if block_ms > 0:
            messages = self._redis.xread(
                {self.config.pending_stream: "0-0"},
                count=count,
                block=block_ms,
            )
        else:
            messages = self._redis.xread(
                {self.config.pending_stream: "0-0"},
                count=count,
            )
        
        if not messages:
            return []
        
        result = []
        for stream_name, stream_messages in messages:
            for msg_id, msg_data in stream_messages:
                result.append(StreamMessage(
                    id=msg_id,
                    data=msg_data,
                    timestamp=datetime.now(),
                ))
        
        return result
    
    def remove_from_pending(self, message_id: str) -> bool:
        """
        从待推理队列移除消息
        
        Args:
            message_id: 消息 ID
            
        Returns:
            bool: 是否成功
        """
        self._ensure_connection()
        
        try:
            self._redis.xdel(self.config.pending_stream, message_id)
            logger.debug(f"从待推理队列移除：message_id={message_id}")
            return True
        except RedisError as e:
            logger.error(f"移除消息失败：{e}")
            return False
    
    # ==================== 处理中队列操作 ====================
    
    def add_to_processing(self, item: QueueItem, message_id: Optional[str] = None) -> str:
        """
        添加到处理中队列
        
        Args:
            item: 队列项
            message_id: 原始消息 ID (用于追踪)
            
        Returns:
            str: 消息 ID
        """
        self._ensure_connection()
        
        item.status = DetectionStatus.PROCESSING
        item.updated_at = datetime.now()
        
        data = self._serialize_item(item)
        if message_id:
            data["original_message_id"] = message_id
        
        new_message_id = self._redis.xadd(
            self.config.processing_stream,
            data,
            maxlen=1000,  # 保留最近 1000 条消息
        )
        
        logger.debug(f"添加到处理中队列：task_id={item.task_id}, message_id={new_message_id}")
        return new_message_id
    
    def get_from_processing(self, count: int = 1) -> List[StreamMessage]:
        """
        从处理中队列获取消息
        
        Args:
            count: 获取消息数量
            
        Returns:
            List[StreamMessage]: 消息列表
        """
        self._ensure_connection()
        
        messages = self._redis.xread(
            {self.config.processing_stream: "0-0"},
            count=count,
        )
        
        if not messages:
            return []
        
        result = []
        for stream_name, stream_messages in messages:
            for msg_id, msg_data in stream_messages:
                result.append(StreamMessage(
                    id=msg_id,
                    data=msg_data,
                    timestamp=datetime.now(),
                ))
        
        return result
    
    def remove_from_processing(self, message_id: str) -> bool:
        """
        从处理中队列移除消息
        
        Args:
            message_id: 消息 ID
            
        Returns:
            bool: 是否成功
        """
        self._ensure_connection()
        
        try:
            self._redis.xdel(self.config.processing_stream, message_id)
            return True
        except RedisError as e:
            logger.error(f"移除消息失败：{e}")
            return False
    
    # ==================== 结果队列操作 ====================
    
    def add_to_result(self, item: QueueItem, results: Optional[Dict[str, Any]] = None) -> str:
        """
        添加到结果队列
        
        Args:
            item: 队列项
            results: 检测结果
            
        Returns:
            str: 消息 ID
        """
        self._ensure_connection()
        
        item.status = DetectionStatus.COMPLETED
        item.updated_at = datetime.now()
        
        data = self._serialize_item(item)
        if results:
            data["results"] = json.dumps(results)
        
        message_id = self._redis.xadd(
            self.config.result_stream,
            data,
            maxlen=100000,  # 保留最近 100000 条消息
        )
        
        logger.debug(f"添加到结果队列：task_id={item.task_id}, message_id={message_id}")
        return message_id
    
    def get_from_result(self, count: int = 1, start_id: str = "0-0") -> List[StreamMessage]:
        """
        从结果队列获取消息
        
        Args:
            count: 获取消息数量
            start_id: 起始消息 ID
            
        Returns:
            List[StreamMessage]: 消息列表
        """
        self._ensure_connection()
        
        messages = self._redis.xread(
            {self.config.result_stream: start_id},
            count=count,
        )
        
        if not messages:
            return []
        
        result = []
        for stream_name, stream_messages in messages:
            for msg_id, msg_data in stream_messages:
                result.append(StreamMessage(
                    id=msg_id,
                    data=msg_data,
                    timestamp=datetime.now(),
                ))
        
        return result
    
    def remove_from_result(self, message_id: str) -> bool:
        """
        从结果队列移除消息
        
        Args:
            message_id: 消息 ID
            
        Returns:
            bool: 是否成功
        """
        self._ensure_connection()
        
        try:
            self._redis.xdel(self.config.result_stream, message_id)
            return True
        except RedisError as e:
            logger.error(f"移除消息失败：{e}")
            return False
    
    # ==================== 队列状态 ====================
    
    def get_queue_status(self) -> QueueStatus:
        """
        获取队列状态
        
        Returns:
            QueueStatus: 队列状态
        """
        self._ensure_connection()
        
        pending_count = self._redis.xlen(self.config.pending_stream)
        processing_count = self._redis.xlen(self.config.processing_stream)
        result_count = self._redis.xlen(self.config.result_stream)
        
        return QueueStatus(
            pending_count=pending_count,
            processing_count=processing_count,
            result_count=result_count,
            last_updated=datetime.now(),
        )
    
    def get_pending_count(self) -> int:
        """获取待处理队列长度"""
        self._ensure_connection()
        return self._redis.xlen(self.config.pending_stream)
    
    def get_processing_count(self) -> int:
        """获取处理中队列长度"""
        self._ensure_connection()
        return self._redis.xlen(self.config.processing_stream)
    
    def get_result_count(self) -> int:
        """获取结果队列长度"""
        self._ensure_connection()
        return self._redis.xlen(self.config.result_stream)
    
    # ==================== 工具方法 ====================
    
    def _serialize_item(self, item: QueueItem) -> Dict[str, str]:
        """
        序列化队列项
        
        Args:
            item: 队列项
            
        Returns:
            Dict[str, str]: 序列化后的数据
        """
        data = {
            "task_id": str(item.task_id),
            "device_id": str(item.device_id),
            "image_url": item.image_url,
            "status": item.status.value,
            "priority": item.priority.value,
            "created_at": item.created_at.isoformat(),
        }
        
        if item.updated_at:
            data["updated_at"] = item.updated_at.isoformat()
        
        if item.error_message:
            data["error_message"] = item.error_message
        
        return data
    
    def _deserialize_item(self, data: Dict[str, str]) -> QueueItem:
        """
        反序列化队列项
        
        Args:
            data: 序列化数据
            
        Returns:
            QueueItem: 队列项
        """
        return QueueItem(
            task_id=int(data["task_id"]),
            device_id=int(data["device_id"]),
            image_url=data["image_url"],
            status=DetectionStatus(data["status"]),
            priority=TaskPriority(data.get("priority", "normal")),
            created_at=datetime.fromisoformat(data["created_at"]),
            updated_at=datetime.fromisoformat(data["updated_at"]) if data.get("updated_at") else None,
            error_message=data.get("error_message"),
        )
    
    def clear_all_queues(self) -> bool:
        """
        清空所有队列
        
        Returns:
            bool: 是否成功
        """
        self._ensure_connection()
        
        try:
            self._redis.delete(
                self.config.pending_stream,
                self.config.processing_stream,
                self.config.result_stream,
            )
            logger.info("所有队列已清空")
            return True
        except RedisError as e:
            logger.error(f"清空队列失败：{e}")
            return False
    
    def cleanup_stale_processing(self, timeout_seconds: int = 300) -> int:
        """
        清理超时的处理中任务
        
        Args:
            timeout_seconds: 超时时间 (秒)
            
        Returns:
            int: 清理的任务数量
        """
        self._ensure_connection()
        
        messages = self.get_from_processing(count=1000)
        cleaned = 0
        now = datetime.now()
        
        for msg in messages:
            try:
                item = self._deserialize_item(msg.data)
                if item.updated_at:
                    age = (now - item.updated_at).total_seconds()
                    if age > timeout_seconds:
                        # 标记为失败
                        item.status = DetectionStatus.FAILED
                        item.error_message = f"处理超时 ({age:.0f}秒)"
                        self.add_to_result(item)
                        self.remove_from_processing(msg.id)
                        cleaned += 1
                        logger.warning(f"清理超时任务：task_id={item.task_id}, 超时={age:.0f}秒")
            except Exception as e:
                logger.error(f"清理任务失败：{e}")
        
        return cleaned


# 全局队列管理器实例
_manager: Optional[QueueManager] = None


def get_manager() -> QueueManager:
    """获取全局队列管理器实例"""
    global _manager
    if _manager is None:
        _manager = QueueManager()
    return _manager


def init_manager() -> bool:
    """
    初始化全局队列管理器
    
    Returns:
        bool: 初始化是否成功
    """
    global _manager
    _manager = QueueManager()
    return _manager.connect()
