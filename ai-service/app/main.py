"""FastAPI AI 微服务入口。

提供 5 组能力：
    POST /ai/copy        商品文案生成
    POST /ai/marketing   营销话术 + 获客策略
    POST /ai/sentiment   评价情感分析
    POST /ai/knowledge   知识库文档索引（RAG）
    POST /ai/chat        经营对话问答（RAG 增强）
    GET  /health         健康检查
"""
from __future__ import annotations

import json
import logging

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import get_settings
from app.providers import get_provider
from app.rag import store
from app.schemas import (
    ChatRequest,
    DocAddRequest,
    MarketingRequest,
    ProductInfo,
    SentimentRequest,
    SimpleResponse,
)

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger("ai-service")

app = FastAPI(title="电商经营 AI 微服务", version="1.0.0")

# 允许所有来源（演示用）；生产环境请收紧
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
def health():
    return {"status": "ok", "provider": get_settings().ai_provider, "docs": len(store.chunks)}


# ------------------------------------------------------------------
# 1. 商品文案生成
# ------------------------------------------------------------------
@app.post("/ai/copy", response_model=SimpleResponse)
def gen_copy(p: ProductInfo):
    system = "你是一位资深电商文案策划，擅长撰写高转化商品文案，输出标题、卖点、详情文案。"
    feature_str = "；".join(p.features) if p.features else "（未提供）"
    user = (
        f"请为以下商品撰写电商文案：\n名称：{p.name}\n类目：{p.category or '未指定'}\n"
        f"价格：{p.price or '未指定'}\n核心卖点：{feature_str}\n描述：{p.description or '无'}\n"
        "请输出：标题、3-4 个卖点、详情文案。"
    )
    text = get_provider().chat(system, user, temperature=0.8)
    logger.info("copy generated for %s", p.name)
    return SimpleResponse(data={"content": text})


# ------------------------------------------------------------------
# 2. 营销话术 & 获客策略
# ------------------------------------------------------------------
@app.post("/ai/marketing", response_model=SimpleResponse)
def gen_marketing(req: MarketingRequest):
    system = "你是电商营销专家，擅长策划场景化营销话术与获客策略，输出可直接落地的话术与渠道建议。"
    user = f"营销场景：{req.scenario}\n商品：{req.product_name or '全店商品'}\n请输出营销话术与获客策略。"
    text = get_provider().chat(system, user, temperature=0.8)
    return SimpleResponse(data={"content": text})


# ------------------------------------------------------------------
# 3. 评价情感分析
# ------------------------------------------------------------------
@app.post("/ai/sentiment", response_model=SimpleResponse)
def sentiment(req: SentimentRequest):
    system = "你是电商评价分析助手。对评价做情感分类（正面/负面/中性）、置信度评分与关键词提取，输出 JSON。"
    user = f"评价内容：{req.text}\n请以 JSON 输出：label、score(0-1)、keywords、summary。"
    raw = get_provider().chat(system, user, temperature=0.3)
    data = _safe_json(raw)
    return SimpleResponse(data=data)


# ------------------------------------------------------------------
# 4. 知识库索引（RAG）
# ------------------------------------------------------------------
@app.post("/ai/knowledge", response_model=SimpleResponse)
def add_knowledge(doc: DocAddRequest):
    store.add_document(doc.doc_id, doc.title, doc.content)
    logger.info("indexed doc %s, total chunks=%d", doc.doc_id, len(store.chunks))
    return SimpleResponse(data={"doc_id": doc.doc_id, "chunks": len(store.chunks)})


@app.delete("/ai/knowledge", response_model=SimpleResponse)
def clear_knowledge():
    store.clear()
    return SimpleResponse(data={"chunks": 0})


# ------------------------------------------------------------------
# 5. 经营对话问答（RAG 增强）
# ------------------------------------------------------------------
@app.post("/ai/chat", response_model=SimpleResponse)
def chat(req: ChatRequest):
    s = get_settings()
    # 检索相关知识
    retrieved = store.search(req.question, top_k=s.top_k)
    context = "\n---\n".join(f"【{r['title']}】{r['text']}" for r in retrieved) or "（无相关知识库内容）"

    system = (
        "你是电商经营顾问助手。请基于以下知识库内容回答用户的经营问题，"
        "给出具体、可落地的优化建议。若知识库不足以回答，请结合通用经验作答并说明。\n\n"
        f"【知识库参考】\n{context}"
    )
    # 简单拼接近期历史（最多 6 条）
    hist = "\n".join(f"{h['role']}: {h['content']}" for h in (req.history or [])[-6:])
    user = f"{hist}\n用户问题：{req.question}" if hist else req.question

    answer = get_provider().chat(system, user, temperature=0.6)
    logger.info("chat answered, retrieved=%d", len(retrieved))
    return SimpleResponse(data={"answer": answer, "sources": retrieved})


# ------------------------------------------------------------------
def _safe_json(raw: str) -> dict:
    """容错解析模型返回的 JSON（可能带 markdown 包裹）。"""
    try:
        # 去掉可能的 ```json 包裹
        m = raw.strip()
        if m.startswith("```"):
            m = m.strip("`")
            m = m.split("\n", 1)[-1] if m.lower().startswith("json") else m
        return json.loads(m)
    except Exception:
        return {"label": "未知", "score": 0.0, "keywords": [], "summary": raw[:200]}
