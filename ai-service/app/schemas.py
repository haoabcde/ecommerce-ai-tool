"""请求 / 响应数据模型。"""
from typing import List, Optional

from pydantic import BaseModel, Field


class ProductInfo(BaseModel):
    name: str = Field(..., description="商品名称")
    category: Optional[str] = None
    price: Optional[float] = None
    features: Optional[List[str]] = None
    description: Optional[str] = None


class MarketingRequest(BaseModel):
    scenario: str = Field("通用", description="营销场景，如 大促/日常/新品")
    product_name: Optional[str] = None


class SentimentRequest(BaseModel):
    text: str = Field(..., description="待分析的评价文本")


class DocAddRequest(BaseModel):
    doc_id: int
    title: str
    content: str


class ChatRequest(BaseModel):
    question: str
    history: Optional[List[dict]] = Field(default_factory=list, description="历史对话 [{role,content}]")


# 响应模型
class SimpleResponse(BaseModel):
    code: int = 0
    message: str = "ok"
    data: dict
