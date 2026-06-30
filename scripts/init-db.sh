#!/bin/bash
# 初始化 MySQL 数据库（Linux/Mac）
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
ROOT_DIR="$(dirname "$SCRIPT_DIR")"

echo "========================================"
echo " 初始化 MySQL 数据库"
echo "========================================"

read -p "请输入 MySQL 用户名（默认 root）：" MYSQL_USER
MYSQL_USER=${MYSQL_USER:-root}
read -sp "请输入 MySQL 密码：" MYSQL_PASS
echo ""

echo "正在创建数据库和表..."
mysql -u"$MYSQL_USER" -p"$MYSQL_PASS" < "$ROOT_DIR/sql/schema.sql"
if [ $? -ne 0 ]; then
    echo "建表失败！请检查 MySQL 连接信息。"
    exit 1
fi

echo "正在导入种子数据..."
mysql -u"$MYSQL_USER" -p"$MYSQL_PASS" < "$ROOT_DIR/sql/data.sql"
if [ $? -ne 0 ]; then
    echo "导入数据失败！"
    exit 1
fi

echo "========================================"
echo " 数据库初始化完成！"
echo " 默认账号：admin / 123456"
echo "========================================"
