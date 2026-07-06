#!/bin/bash

# 克比超市后端启动脚本
# 用于阿里云生产环境部署

echo "=========================================="
echo "  克比超市 - 后端服务启动脚本"
echo "=========================================="

# 设置Java环境（如果需要）
# export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64
# export PATH=$JAVA_HOME/bin:$PATH

# ========== 数据库配置 ==========
export DB_HOST=your-rds-addr.mysql.rds.aliyuncs.com
export DB_PORT=3306
export DB_NAME=kebi_supermarket
export DB_USERNAME=your_db_username
export DB_PASSWORD=your_db_password

# ========== JWT安全配置 ==========
# 重要：生产环境必须修改此密钥！
export JWT_SECRET=change-this-to-your-secure-jwt-secret-key-in-production
export JWT_EXPIRATION=86400000

# ========== 服务器配置 ==========
export SERVER_PORT=8080

# ========== 支付宝配置（可选） ==========
# export ALIPAY_APP_ID=your_alipay_app_id
# export ALIPAY_PRIVATE_KEY=your_private_key
# export ALIPAY_PUBLIC_KEY=alipay_public_key
# export ALIPAY_GATEWAY=openapi.alipay.com
# export ALIPAY_SANDBOX=false
# export ALIPAY_NOTIFY_URL=https://your-domain.com/api/payment/alipay/notify

# ========== AI配置（可选） ==========
# export ZHIPU_API_KEY=your_zhipu_api_key

echo ""
echo "配置信息："
echo "  数据库地址: $DB_HOST:$DB_PORT/$DB_NAME"
echo "  服务端口: $SERVER_PORT"
echo ""

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "❌ 错误: 未找到Java环境，请先安装Java"
    exit 1
fi

echo "✅ Java环境检查通过: $(java -version 2>&1 | head -n 1)"

# 查找并停止旧的服务进程
echo ""
echo "正在查找旧的服务进程..."
OLD_PID=$(ps aux | grep "kebi-supermarket" | grep -v grep | awk '{print $2}')
if [ ! -z "$OLD_PID" ]; then
    echo "找到旧进程: $OLD_PID，正在停止..."
    kill -9 $OLD_PID
    sleep 2
fi

# 查找JAR文件
JAR_FILE=""
if [ -f "target/kebi-supermarket-0.0.1-SNAPSHOT.jar" ]; then
    JAR_FILE="target/kebi-supermarket-0.0.1-SNAPSHOT.jar"
elif [ -f "kebi-supermarket-0.0.1-SNAPSHOT.jar" ]; then
    JAR_FILE="kebi-supermarket-0.0.1-SNAPSHOT.jar"
fi

if [ -z "$JAR_FILE" ]; then
    echo "❌ 错误: 未找到JAR文件，请先构建项目"
    echo "   运行: mvn clean package -DskipTests"
    exit 1
fi

echo "✅ 找到JAR文件: $JAR_FILE"

# 准备日志目录
LOG_DIR="logs"
mkdir -p $LOG_DIR

# 生成时间戳
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
LOG_FILE="$LOG_DIR/app-$TIMESTAMP.log"

echo ""
echo "正在启动服务..."
echo "日志文件: $LOG_FILE"
echo ""

# 启动服务（使用生产环境配置）
nohup java -jar $JAR_FILE \
    --spring.profiles.active=prod \
    > $LOG_FILE 2>&1 &

NEW_PID=$!
echo $NEW_PID > app.pid

echo ""
echo "=========================================="
echo "  ✅ 后端服务启动成功！"
echo "=========================================="
echo "  进程ID: $NEW_PID"
echo "  访问地址: http://localhost:$SERVER_PORT"
echo "  日志文件: $LOG_FILE"
echo ""
echo "查看实时日志: tail -f $LOG_FILE"
echo "停止服务: kill -9 $NEW_PID"
echo "=========================================="
echo ""

# 等待几秒后检查服务状态
sleep 5
if ps -p $NEW_PID > /dev/null; then
    echo "✅ 服务运行正常"
else
    echo "⚠️  服务可能启动失败，请查看日志: cat $LOG_FILE"
fi
