"""
UAV AI Service - Qwen Detector
QwenVL 目标确认服务 - 调用 DashScope API

版本：v1.0
日期：2026-04-21
"""

import logging
import time
import json
import base64
from typing import Optional, Dict, Any, List
from datetime import datetime

import requests

from app.schemas import QwenConfirmResult, QwenConfirmRequest
from app.config import config as global_config, DashScopeConfig

logger = logging.getLogger(__name__)


class QwenDetector:
    """
    QwenVL 目标确认器
    
    使用 DashScope API 调用 QwenVL 模型进行目标确认
    
    API 文档:
    https://help.aliyun.com/zh/dashscope/developer-reference/qwen-vl-plus
    
    支持的功能:
    - 图像理解
    - 目标确认
    - 属性识别
    - 场景描述
    """
    
    def __init__(self, config: Optional[DashScopeConfig] = None):
        """
        初始化 QwenVL 检测器
        
        Args:
            config: DashScope 配置，使用默认配置如果为 None
        """
        self.config = config if config is not None else global_config.dashscope
        self._session = requests.Session()
        self._session.headers.update({
            "Authorization": f"Bearer {self.config.api_key}",
            "Content-Type": "application/json",
        })
        
        # 验证 API Key
        if not self.config.api_key:
            logger.warning("DashScope API Key 未配置，请设置 QWENCODE_API_KEY 环境变量")
        
        logger.info(f"QwenVL 检测器初始化完成，模型：{self.config.model}")
    
    def confirm(
        self,
        image_url: str,
        prompt: str,
        target_type: str,
        bbox: Optional[List[float]] = None,
        context: Optional[Dict[str, Any]] = None,
    ) -> QwenConfirmResult:
        """
        使用 QwenVL 确认目标
        
        Args:
            image_url: 图片 URL
            prompt: 提示词
            target_type: 目标类型
            bbox: 边界框 [x1, y1, x2, y2]
            context: 上下文信息
            
        Returns:
            QwenConfirmResult: 确认结果
        """
        start_time = time.time()
        
        # 构建消息
        messages = self._build_messages(image_url, prompt, bbox, context)
        
        # 调用 API
        response = self._call_api(messages)
        
        # 解析结果
        result = self._parse_response(response, target_type)
        result.timestamp = datetime.now()
        
        processing_time = time.time() - start_time
        logger.debug(
            f"QwenVL 确认完成，confirmed={result.confirmed}, "
            f"confidence={result.confidence}, 耗时：{processing_time:.2f}秒"
        )
        
        return result
    
    def confirm_from_request(self, request: QwenConfirmRequest) -> QwenConfirmResult:
        """
        从请求对象执行确认
        
        Args:
            request: QwenConfirmRequest 对象
            
        Returns:
            QwenConfirmResult: 确认结果
        """
        return self.confirm(
            image_url=request.image_url,
            prompt=request.prompt,
            target_type=request.target_type,
            bbox=request.bbox,
            context=request.context,
        )
    
    def _build_messages(
        self,
        image_url: str,
        prompt: str,
        bbox: Optional[List[float]] = None,
        context: Optional[Dict[str, Any]] = None,
    ) -> List[Dict[str, Any]]:
        """
        构建 API 请求消息
        
        Args:
            image_url: 图片 URL
            prompt: 提示词
            bbox: 边界框
            context: 上下文信息
            
        Returns:
            List[Dict]: 消息列表
        """
        # 构建图像内容
        image_content = {"image": image_url}
        
        # 如果有边界框，添加位置信息
        if bbox:
            # QwenVL 支持 box 格式：[[x1, y1, x2, y2]]
            image_content["box"] = [bbox]
        
        # 构建用户消息
        user_content = [image_content]
        
        # 添加文本提示
        enhanced_prompt = self._enhance_prompt(prompt, context)
        user_content.append({"text": enhanced_prompt})
        
        messages = [
            {
                "role": "user",
                "content": user_content,
            }
        ]
        
        return messages
    
    def _enhance_prompt(
        self,
        prompt: str,
        context: Optional[Dict[str, Any]] = None,
    ) -> str:
        """
        增强提示词
        
        Args:
            prompt: 原始提示词
            context: 上下文信息
            
        Returns:
            str: 增强后的提示词
        """
        # 添加上下文信息
        if context:
            context_str = ", ".join(f"{k}={v}" for k, v in context.items())
            prompt = f"{prompt} (上下文：{context_str})"
        
        # 添加输出格式要求
        format_instruction = (
            "\n请按照以下 JSON 格式回答：\n"
            "{\n"
            '  "confirmed": true/false,\n'
            '  "confidence": 0.0-1.0,\n'
            '  "reasoning": "推理过程说明"\n'
            "}"
        )
        
        return prompt + format_instruction
    
    def _call_api(self, messages: List[Dict[str, Any]]) -> Dict[str, Any]:
        """
        调用 DashScope API
        
        Args:
            messages: 消息列表
            
        Returns:
            Dict: API 响应
            
        Raises:
            Exception: API 调用失败
        """
        url = f"{self.config.base_url}/chat/completions"
        
        payload = {
            "model": self.config.model,
            "messages": messages,
            "temperature": 0.1,  # 降低温度使输出更确定
            "max_tokens": 500,
        }
        
        # 重试逻辑
        last_error = None
        for attempt in range(self.config.max_retries):
            try:
                logger.debug(f"调用 DashScope API (尝试 {attempt + 1}/{self.config.max_retries})")
                
                response = self._session.post(
                    url,
                    json=payload,
                    timeout=self.config.timeout,
                )
                
                if response.status_code != 200:
                    error_msg = f"API 返回错误：{response.status_code}, {response.text}"
                    logger.error(error_msg)
                    raise Exception(error_msg)
                
                return response.json()
                
            except requests.exceptions.Timeout as e:
                last_error = e
                logger.warning(f"API 调用超时 (尝试 {attempt + 1}/{self.config.max_retries})")
                time.sleep(2 ** attempt)  # 指数退避
                
            except requests.exceptions.RequestException as e:
                last_error = e
                logger.warning(f"API 调用失败 (尝试 {attempt + 1}/{self.config.max_retries}): {e}")
                time.sleep(2 ** attempt)
        
        raise Exception(f"API 调用失败，已重试 {self.config.max_retries} 次：{last_error}")
    
    def _parse_response(
        self,
        response: Dict[str, Any],
        target_type: str,
    ) -> QwenConfirmResult:
        """
        解析 API 响应
        
        Args:
            response: API 响应
            target_type: 目标类型
            
        Returns:
            QwenConfirmResult: 确认结果
        """
        try:
            # 获取回复内容
            content = response["choices"][0]["message"]["content"]
            
            # 尝试解析 JSON
            result_data = self._extract_json(content)
            
            if result_data:
                confirmed = result_data.get("confirmed", False)
                confidence = result_data.get("confidence", 0.5)
                reasoning = result_data.get("reasoning", content)
            else:
                # 无法解析 JSON，基于文本内容判断
                confirmed, confidence, reasoning = self._parse_text_response(content, target_type)
            
            return QwenConfirmResult(
                confirmed=confirmed,
                result=reasoning,
                confidence=confidence,
                reasoning=reasoning,
            )
            
        except Exception as e:
            logger.error(f"解析 API 响应失败：{e}")
            return QwenConfirmResult(
                confirmed=False,
                result=f"解析失败：{str(e)}",
                confidence=0.0,
                reasoning=str(e),
            )
    
    def _extract_json(self, content: str) -> Optional[Dict[str, Any]]:
        """
        从响应内容中提取 JSON
        
        Args:
            content: 响应内容
            
        Returns:
            Optional[Dict]: 解析的 JSON 对象，如果失败返回 None
        """
        # 尝试直接解析
        try:
            return json.loads(content)
        except json.JSONDecodeError:
            pass
        
        # 尝试提取 JSON 代码块
        import re
        json_pattern = r'```json\s*(.*?)\s*```'
        match = re.search(json_pattern, content, re.DOTALL)
        if match:
            try:
                return json.loads(match.group(1))
            except json.JSONDecodeError:
                pass
        
        # 尝试提取花括号内的内容
        json_pattern = r'\{.*?\}'
        match = re.search(json_pattern, content, re.DOTALL)
        if match:
            try:
                return json.loads(match.group(0))
            except json.JSONDecodeError:
                pass
        
        return None
    
    def _parse_text_response(
        self,
        content: str,
        target_type: str,
    ) -> tuple:
        """
        解析文本响应
        
        Args:
            content: 响应内容
            target_type: 目标类型
            
        Returns:
            tuple: (confirmed, confidence, reasoning)
        """
        content_lower = content.lower()
        
        # 判断是否确认
        positive_keywords = ["是", "yes", "确认", "检测到", "存在", "有", "true"]
        negative_keywords = ["否", "no", "未检测", "不存在", "没有", "false", "无法确认"]
        
        confirmed = False
        confidence = 0.5
        
        # 统计关键词
        positive_count = sum(1 for kw in positive_keywords if kw in content_lower)
        negative_count = sum(1 for kw in negative_keywords if kw in content_lower)
        
        if positive_count > negative_count:
            confirmed = True
            confidence = min(0.9, 0.5 + (positive_count - negative_count) * 0.1)
        elif negative_count > positive_count:
            confirmed = False
            confidence = min(0.9, 0.5 + (negative_count - positive_count) * 0.1)
        
        return confirmed, confidence, content
    
    def batch_confirm(
        self,
        requests: List[QwenConfirmRequest],
    ) -> List[QwenConfirmResult]:
        """
        批量确认
        
        Args:
            requests: 确认请求列表
            
        Returns:
            List[QwenConfirmResult]: 确认结果列表
        """
        results = []
        for req in requests:
            try:
                result = self.confirm_from_request(req)
                results.append(result)
            except Exception as e:
                logger.error(f"批量确认失败：{e}")
                results.append(QwenConfirmResult(
                    confirmed=False,
                    result=f"错误：{str(e)}",
                    confidence=0.0,
                ))
        return results
    
    def get_model_info(self) -> Dict[str, Any]:
        """
        获取模型信息
        
        Returns:
            Dict[str, Any]: 模型信息字典
        """
        return {
            "model": self.config.model,
            "base_url": self.config.base_url,
            "timeout": self.config.timeout,
            "max_retries": self.config.max_retries,
            "api_key_configured": bool(self.config.api_key),
        }


# 全局检测器实例
_detector: Optional[QwenDetector] = None


def get_detector() -> QwenDetector:
    """获取全局 QwenVL 检测器实例"""
    global _detector
    if _detector is None:
        _detector = QwenDetector()
    return _detector


def init_detector(api_key: Optional[str] = None, base_url: Optional[str] = None) -> QwenDetector:
    """
    初始化全局检测器
    
    Args:
        api_key: API Key
        base_url: Base URL
        
    Returns:
        QwenDetector: 检测器实例
    """
    global _detector
    
    cfg = DashScopeConfig()
    if api_key:
        cfg.api_key = api_key
    if base_url:
        cfg.base_url = base_url
    
    _detector = QwenDetector(cfg)
    return _detector
