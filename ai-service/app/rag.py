"""RAG 检索引擎。

当前实现：基于 TF-IDF 的内存向量检索（无外部依赖）。
接口设计（chunk / index / search）与真实向量库一致，
后续可替换为 Chroma/Qdrant 而无需改业务代码。
"""
from __future__ import annotations

import math
import re
from dataclasses import dataclass, field
from typing import Dict, List, Set

from app.config import get_settings

# 简易中文分词：中文按字切，英文按词切
_TOKEN_RE = re.compile(r"[a-zA-Z0-9]+|[\u4e00-\u9fa5]")


def tokenize(text: str) -> List[str]:
    toks: List[str] = []
    buf = ""
    for ch in text:
        if "\u4e00" <= ch <= "\u9fa5":
            if buf:
                toks.append(buf)
                buf = ""
            toks.append(ch)
        elif ch.isalnum():
            buf += ch.lower()
        else:
            if buf:
                toks.append(buf)
                buf = ""
    if buf:
        toks.append(buf)
    return toks


@dataclass
class Chunk:
    doc_id: int
    title: str
    text: str
    tf: Dict[str, float] = field(default_factory=dict)
    norm: float = 0.0


class VectorStore:
    """内存 TF-IDF 向量库。"""

    def __init__(self) -> None:
        self.chunks: List[Chunk] = []
        self.df: Dict[str, int] = {}  # 文档频率
        self.idf: Dict[str, float] = {}

    # ---- 文档处理 ----
    def add_document(self, doc_id: int, title: str, content: str) -> None:
        s = get_settings()
        for piece in self._chunk_text(content, s.chunk_size, s.chunk_overlap):
            self._add_chunk(doc_id, title, piece)
        self._recompute_idf()

    def clear(self) -> None:
        self.chunks.clear()
        self.df.clear()
        self.idf.clear()

    def _add_chunk(self, doc_id: int, title: str, text: str) -> None:
        toks = tokenize(text)
        tf: Dict[str, float] = {}
        for t in toks:
            tf[t] = tf.get(t, 0) + 1
        if not tf:
            return
        # 文档频率统计（按 chunk）
        seen: Set[str] = set(toks)
        for t in seen:
            self.df[t] = self.df.get(t, 0) + 1
        self.chunks.append(Chunk(doc_id=doc_id, title=title, text=text, tf=tf))

    def _recompute_idf(self) -> None:
        n = max(len(self.chunks), 1)
        self.idf = {t: math.log((n + 1) / (c + 1)) + 1 for t, c in self.df.items()}
        # 更新每个 chunk 的 tf-idf 向量与范数
        for ch in self.chunks:
            vec = {t: f * self.idf.get(t, 0) for t, f in ch.tf.items()}
            ch.norm = math.sqrt(sum(v * v for v in vec.values())) or 1.0

    # ---- 分块 ----
    @staticmethod
    def _chunk_text(text: str, size: int, overlap: int) -> List[str]:
        text = text.strip()
        if len(text) <= size:
            return [text]
        pieces: List[str] = []
        i = 0
        while i < len(text):
            pieces.append(text[i : i + size])
            i += size - overlap
        return pieces

    # ---- 检索 ----
    def search(self, query: str, top_k: int = 3) -> List[dict]:
        if not self.chunks:
            return []
        q_toks = tokenize(query)
        q_tf: Dict[str, float] = {}
        for t in q_toks:
            q_tf[t] = q_tf.get(t, 0) + 1
        q_vec = {t: f * self.idf.get(t, 0) for t, f in q_tf.items()}
        q_norm = math.sqrt(sum(v * v for v in q_vec.values())) or 1.0

        scored = []
        for ch in self.chunks:
            dot = sum(q_vec.get(t, 0) * (ch.tf.get(t, 0) * self.idf.get(t, 0)) for t in q_vec)
            sim = dot / (q_norm * ch.norm)
            scored.append((sim, ch))
        scored.sort(key=lambda x: x[0], reverse=True)
        return [
            {"doc_id": ch.doc_id, "title": ch.title, "text": ch.text, "score": round(sim, 4)}
            for sim, ch in scored[:top_k]
            if sim > 0
        ]


# 全局单例（进程内共享，重启即重建）
store = VectorStore()
