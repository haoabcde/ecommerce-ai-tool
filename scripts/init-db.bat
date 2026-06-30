@echo off
chcp 65001 >nul
echo ========================================
echo  初始化 MySQL 数据库
echo ========================================
set /p MYSQL_USER="请输入 MySQL 用户名（默认 root）："
if "%MYSQL_USER%"=="" set MYSQL_USER=root
set /p MYSQL_PASS="请输入 MySQL 密码："

echo 正在创建数据库和表...
mysql -u%MYSQL_USER% -p%MYSQL_PASS% < "%~dp0..\sql\schema.sql"
if errorlevel 1 (
    echo 建表失败！请检查 MySQL 连接信息。
    pause
    exit /b 1
)

echo 正在导入种子数据...
mysql -u%MYSQL_USER% -p%MYSQL_PASS% < "%~dp0..\sql\data.sql"
if errorlevel 1 (
    echo 导入数据失败！
    pause
    exit /b 1
)

echo ========================================
echo  数据库初始化完成！
echo  默认账号：admin / 123456
echo ========================================
pause
