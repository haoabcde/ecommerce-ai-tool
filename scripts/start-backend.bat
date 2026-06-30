@echo off
chcp 65001 >nul
echo ========================================
echo  启动 Spring Boot 后端（端口 8080）
echo ========================================
cd /d "%~dp0..\backend"
mvn spring-boot:run
pause
