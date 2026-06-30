@echo off
chcp 65001 >nul
echo ========================================
echo  启动 AI 微服务（端口 8001）
echo ========================================
cd /d "%~dp0..\ai-service"
pip install -r requirements.txt -q
python -m app.main
pause
