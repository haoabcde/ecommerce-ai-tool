"""LLM 供应商抽象与适配器。

所有供应商实现统一的 `chat(system, user) -> str` 接口，
切换供应商只需修改 `AI_PROVIDER` 环境变量，业务代码无需改动。
"""
from __future__ import annotations

import json
import re
from abc import ABC, abstractmethod
from typing import Optional

import httpx

from app.config import get_settings


class BaseProvider(ABC):
    """供应商统一接口。"""

    name: str = "base"

    @abstractmethod
    def chat(self, system: str, user: str, *, temperature: float = 0.7) -> str:
        """单轮对话：给定 system 指令与 user 输入，返回文本。"""


# ------------------------------------------------------------------
# Mock 供应商：不依赖外部 API，返回结构化假数据，保证全流程可演示。
# ------------------------------------------------------------------
class MockProvider(BaseProvider):
    name = "mock"

    def chat(self, system: str, user: str, *, temperature: float = 0.7) -> str:
        # Mock 不真正调用模型，而是根据 system 中的任务标记返回模板化结果，
        # 使各端点都能演示。真实供应商接入后无需改动业务层。
        s = system.lower()
        u = user or ""

        if "文案" in system or "商品文案" in system:
            return self._mock_copy(u)
        if "营销" in system or "话术" in system:
            return self._mock_marketing(u)
        if "情感" in system or "情绪" in system:
            return self._mock_sentiment(u)
        if "经营" in system or "优化建议" in system or "对话" in system:
            return self._mock_chat(u)
        # 兜底
        return f"（Mock 模式）已收到你的请求：{u[:50]}。这是一条模拟回复，配置真实 LLM Key 后将接入大模型。"

    # ---- 各任务 Mock 模板 ----
    @staticmethod
    def _mock_copy(raw: str) -> str:
        # 尝试从 user 中提取商品名
        name = "该商品"
        m = re.search(r"名称[:：]?\s*([^\n,，。]+)", raw)
        if m:
            name = m.group(1).strip()
        return (
            f"【商品文案 · {name}】\n\n"
            f"📌 标题：{name}｜高颜值 实力派 一用就爱上\n\n"
            f"💡 卖点：\n"
            f"1. 精选材质，质感在线，细节经得起推敲；\n"
            f"2. 贴合使用场景，解决日常小烦恼；\n"
            f"3. 性价比突出，同价位难逢敌手；\n"
            f"4. 包装精美，自用送礼两相宜。\n\n"
            f"📝 详情文案：\n"
            f"还在为选择 {name} 而纠结吗？这款产品凭借出色的做工与人性化的设计，"
            f"已成为众多买家的回购之选。从开箱的那一刻起，你会感受到它的用心。"
            f"现在下单享专属优惠，限时限量，手慢无！\n\n"
            f"#电商文案 #好物推荐"
        )

    @staticmethod
    def _mock_marketing(raw: str) -> str:
        return (
            "【营销话术 & 获客策略】\n\n"
            "🎯 场景化话术：\n"
            "• 引流钩子：「加购立减 10 元，仅限今日」\n"
            "• 信任建立：「已售 10万+，好评率 97%，放心拍」\n"
            "• 促单转化：「库存告急，最后 50 件，错过等下批」\n"
            "• 复购召回：「老客专享 8 折券已到账，速来」\n\n"
            "📈 获客策略：\n"
            "1. 站内：优化标题关键词 + 参与平台活动获取自然流量；\n"
            "2. 付费：信息流广告定向「家居/数码兴趣人群」，ROI<1.2 调整；\n"
            "3. 私域：包裹卡引流企微，沉淀复购池；\n"
            "4. 内容：短视频种草，突出使用场景与对比；\n"
            "5. 裂变：老带新拼团，0 成本拉新。\n\n"
            "💡 建议本周优先落地「老客召回券 + 短视频种草」组合。"
        )

    @staticmethod
    def _mock_sentiment(raw: str) -> str:
        # 基于关键词的简易情感判定
        neg_words = ["差", "失望", "漏水", "慢", "断连", "硌", "胀", "裂纹", "贵", "一般", "气味", "简陋"]
        pos_words = ["好", "满意", "推荐", "回购", "惊艳", "舒服", "稳定", "超值", "好看", "一流"]
        neg = sum(raw.count(w) for w in neg_words)
        pos = sum(raw.count(w) for w in pos_words)
        if neg > pos:
            label, score, kw = "负面", round(0.65 + neg * 0.05, 2), ["质量", "售后", "体验"]
        elif pos > neg:
            label, score, kw = "正面", round(0.75 + pos * 0.03, 2), ["品质", "性价比", "推荐"]
        else:
            label, score, kw = "中性", 0.5, ["功能", "外观", "一般"]
        result = {
            "label": label,
            "score": min(score, 0.99),
            "keywords": kw,
            "summary": f"该评价整体偏{label}，关键词：{'、'.join(kw)}。",
        }
        return json.dumps(result, ensure_ascii=False)

    @staticmethod
    def _mock_chat(raw: str) -> str:
        # 根据问题关键词给出经营建议
        if "转化" in raw or "下单" in raw:
            return (
                "针对转化率，建议从三方面入手：\n"
                "1. 优化主图与详情页前 3 张，突出核心卖点；\n"
                "2. 设置限时优惠营造紧迫感；\n"
                "3. 主动引导老客好评，提升评价区可信度。\n"
                "健康店铺转化率应在 3%-8%。"
            )
        if "流量" in raw or "访客" in raw:
            return (
                "提升流量的关键渠道：\n"
                "• 自然搜索：优化标题关键词与 SEO；\n"
                "• 付费广告：监控 ROI，低于 1.2 调整素材；\n"
                "• 社交分享：低成本但波动大，适合造爆款；\n"
                "• 推荐位：保持点击率与转化率高于类目均值。"
            )
        if "评价" in raw or "差评" in raw:
            return (
                "评价管理建议：\n"
                "1. 好评率维持在 95% 以上；\n"
                "2. 差评 2 小时内响应，先道歉再给方案；\n"
                "3. 监控「质量差/售后慢」等关键词并改进；\n"
                "4. 问题解决后引导买家追加评价。"
            )
        return (
            "根据店铺当前经营状况，建议：\n"
            "1. 关注订单与流量趋势，识别下滑拐点；\n"
            "2. 提升 AI 生成的商品文案质量，带动转化；\n"
            "3. 用知识库中的策略做月度复盘。\n"
            "（接入真实大模型后，此回答将基于检索到的知识库内容生成更精准建议。）"
        )


# ------------------------------------------------------------------
# 智谱 GLM 适配器（OpenAI 兼容的 /chat/completions 接口）
# ------------------------------------------------------------------
class ZhipuProvider(BaseProvider):
    name = "zhipu"

    def chat(self, system: str, user: str, *, temperature: float = 0.7) -> str:
        s = get_settings()
        url = f"{s.zhipu_base_url}/chat/completions"
        return self._call(url, s.llm_api_key, s.llm_model, system, user, temperature)

    @staticmethod
    def _call(url, key, model, system, user, temperature) -> str:
        headers = {"Authorization": f"Bearer {key}", "Content-Type": "application/json"}
        payload = {
            "model": model,
            "messages": [{"role": "system", "content": system}, {"role": "user", "content": user}],
            "temperature": temperature,
        }
        try:
            r = httpx.post(url, headers=headers, json=payload, timeout=60)
            r.raise_for_status()
            data = r.json()
            return data["choices"][0]["message"]["content"]
        except Exception as e:  # 真实调用失败时降级为 Mock，保证可用
            return f"（LLM 调用失败，已降级 Mock）{e}"


# ------------------------------------------------------------------
# OpenAI / 兼容接口（DeepSeek/Moonshot/Ollama 等均可复用）
# ------------------------------------------------------------------
class OpenAIProvider(ZhipuProvider):
    name = "openai"

    def chat(self, system: str, user: str, *, temperature: float = 0.7) -> str:
        s = get_settings()
        url = f"{s.openai_base_url}/chat/completions"
        return self._call(url, s.llm_api_key, s.llm_model, system, user, temperature)


# ------------------------------------------------------------------
# 工厂
# ------------------------------------------------------------------
def get_provider() -> BaseProvider:
    name = get_settings().ai_provider.strip().lower()
    mapping = {"mock": MockProvider, "zhipu": ZhipuProvider, "openai": OpenAIProvider}
    cls = mapping.get(name, MockProvider)
    return cls()
