#!/bin/bash
# 一键启动所有服务（Linux/Mac）
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT_DIR="$(dirname "$SCRIPT_DIR")"

echo "========================================"
echo " 电商经营 AI 工具 - 一键启动"
echo "========================================"

# 1. 启动 AI 微服务
echo "[1/3] 启动 AI 微服务（端口 8001）..."
cd "$ROOT_DIR/ai-service"
pip install -r requirements.txt -q
python -m app.main &
AI_PID=$!

# 2. 启动后端
echo "[2/3] 启动 Spring Boot 后端（端口 8080）..."
cd "$ROOT_DIR/backend"
mvn spring-boot:run &
BACKEND_PID=$!

# 3. 启动前端
echo "[3/3] 启动 Vue 前端（端口 5173）..."
cd "$ROOT_DIR/frontend"
npm install
npm run dev &
FRONTEND_PID=$!

echo ""
echo "========================================"
echo " 所有服务已启动！"
echo " 前端：http://localhost:5173"
echo " 后端：http://localhost:8080"
echo " AI：  http://localhost:8001/docs"
echo " 默认账号：admin / 123456"
echo " 按 Ctrl+C 停止所有服务"
echo "========================================"

trap "kill $AI_PID $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit" INT TERM
wait
