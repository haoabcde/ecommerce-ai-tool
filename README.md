# 电商经营 AI 工具

> 基于《AI赋能工具开发项目实施计划》（2024 级）— **课题①：电商行业 AI 赋能工具开发**

基于 Web 技术与大模型 AI 技术，开发具备电商经营辅助功能的 Web 系统，实现订单、流量、评价等业务数据智能分析；同时利用对话式 AI 技术，自动生成商品文案、营销话术与获客策略，支持自然对话查询经营问题并给出优化建议。

## 技术栈

| 层 | 技术 | 说明 |
|----|------|------|
| 前端 | Vue 3 + Vite + Element Plus + ECharts | 单页应用，响应式 |
| 后端（业务） | Java 17 + Spring Boot 3 | REST API、JWT 鉴权、AI 网关 |
| 后端（AI） | Python + FastAPI | Prompt 工程、RAG、文案/营销/对话/情感 |
| 数据库 | MySQL 8 | 业务数据 |
| 向量检索 | 内存 Mock（TF-IDF） | 预留 Chroma/Qdrant 接口 |
| AI 模型 | Mock 优先，预留 智谱 GLM / OpenAI 兼容接口 | 切换仅需配置 Key |

## 三层调用链

```
Vue 前端 ──HTTP──> Spring Boot（业务 + AI 网关）──HTTP──> FastAPI（Python AI 微服务）
```

Spring Boot 不直接拼 Prompt，而是转发到 Python 微服务，严格符合文档"Python 负责大模型 / Prompt / RAG"的分工。

## 功能模块

1. **数据智能分析**：订单（销售趋势/热销商品）、流量（PV/UV/转化漏斗）、评价（情感分析/关键词）
2. **AI 内容生成**：商品文案、营销话术、获客策略
3. **经营对话问答（RAG）**：知识库管理 + 自然语言查询经营问题 → 优化建议
4. **系统支撑**：JWT 登录、店铺/商品管理、种子数据

## 目录结构

```
项目2/
├── backend/      # Spring Boot 后端
├── ai-service/   # FastAPI AI 微服务
├── frontend/     # Vue 3 前端
├── sql/          # 建表 + 种子数据
├── docs/         # 需求/设计/部署/答辩文档
├── scripts/      # 启动脚本
└── docker-compose.yml
```

## 快速开始

详见 [docs/部署说明.md](docs/部署说明.md)。简要步骤：

```bash
# 1. 启动 MySQL 并导入数据
mysql -uroot -p < sql/schema.sql
mysql -uroot -p ecommerce_ai < sql/data.sql

# 2. 启动 AI 微服务（端口 8001）
cd ai-service
pip install -r requirements.txt
python -m app.main

# 3. 启动后端（端口 8080）
cd backend
./mvnw spring-boot:run

# 4. 启动前端（端口 5173）
cd frontend
npm install
npm run dev
```

默认账号：`admin / 123456`

## 开发状态

- [x] 仓库骨架
- [x] SQL 与种子数据（8 张表 + 存储过程 + 种子数据）
- [x] FastAPI AI 微服务（5 个端点 + Mock Provider + RAG 引擎）
- [x] Spring Boot 后端（7 实体 + 4 控制器 + JWT 鉴权 + AI 网关）
- [x] Vue 3 前端（9 个页面 + ECharts 图表 + 对话 UI）
- [x] 聊天记录持久化（chat_history 表 + 自动保存/查询/清空）
- [x] 启动脚本（scripts/ 目录，Windows + Linux）
- [x] 项目文档（需求设计 + 部署说明 + 答辩大纲）
- [x] Docker Compose 部署支持
