@echo off
chcp 65001 >nul
echo ========================================
echo  启动 Vue 前端（端口 5173）
echo ========================================
cd /d "%~dp0..\frontend"
npm install
npm run dev
pause
