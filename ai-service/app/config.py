"""AI 微服务全局配置。

通过环境变量切换 LLM 供应商：
    AI_PROVIDER = mock | zhipu | openai   （默认 mock）
    LLM_API_KEY = 你的密钥
    LLM_MODEL   = 模型名
"""
from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    # 供应商：mock / zhipu / openai
    ai_provider: str = "mock"
    llm_api_key: str = ""
    llm_model: str = "glm-4-flash"
    # 智谱/兼容接口地址
    zhipu_base_url: str = "https://open.bigmodel.cn/api/paas/v4"
    openai_base_url: str = "https://api.openai.com/v1"

    # RAG 参数
    chunk_size: int = 200          # 分块字符数
    chunk_overlap: int = 40
    top_k: int = 3                 # 检索返回条数

    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")


@lru_cache
def get_settings() -> Settings:
    return Settings()
