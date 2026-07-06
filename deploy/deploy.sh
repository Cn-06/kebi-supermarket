#!/bin/bash
# ====================================================================
# 克比超市管理系统 - 一键部署脚本
# ====================================================================

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 项目路径
PROJECT_ROOT="/home/project"
FRONTEND_DIR="$PROJECT_ROOT/frontend"
BACKEND_DIR="$PROJECT_ROOT/backend"
JAR_FILE="kebi-supermarket-1.0.0.jar"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  克比超市管理系统 - 一键部署脚本${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# ------------------------------------------------------------------------------
# 1. 检查是否以root运行
# ------------------------------------------------------------------------------
if [ "$EUID" -ne 0 ]; then
    echo -e "${RED}❌ 请使用 root 用户运行此脚本${NC}"
    echo "提示: sudo bash deploy.sh"
    exit 1
fi

# ------------------------------------------------------------------------------
# 2. 创建目录
# ------------------------------------------------------------------------------
echo -e "${YELLOW}📁 创建项目目录...${NC}"
mkdir -p $FRONTEND_DIR
mkdir -p $BACKEND_DIR
echo -e "${GREEN}✅ 目录创建完成${NC}"
echo ""

# ------------------------------------------------------------------------------
# 3. 停止旧进程
# ------------------------------------------------------------------------------
echo -e "${YELLOW}🛑 停止旧进程...${NC}"

# 停止旧的后端进程
if pgrep -f "$JAR_FILE" > /dev/null; then
    echo "  - 停止旧的后端进程..."
    pkill -f "$JAR_FILE"
    sleep 2
    echo -e "${GREEN}  ✅ 后端进程已停止${NC}"
else
    echo "  - 后端未运行，跳过"
fi

# 停止Nginx（如果有特殊配置）
if systemctl is-active --quiet nginx; then
    echo "  - 停止Nginx..."
    systemctl stop nginx
    echo -e "${GREEN}  ✅ Nginx已停止${NC}"
else
    echo "  - Nginx未运行，跳过"
fi

echo ""

# ------------------------------------------------------------------------------
# 4. 部署前端
# ------------------------------------------------------------------------------
echo -e "${YELLOW}📦 部署前端...${NC}"

if [ !d "$PROJECT_ROOT/dist" ]; then
    echo -e "${RED}❌ 错误: 请先在前端项目执行 'npm run build'，然后上传 dist 目录到 $PROJECT_ROOT/dist${NC}"
    exit 1
fi

# 备份旧版本
if [ -d "$FRONTEND_DIR" ] && [ "$(ls -A $FRONTEND_DIR)" ]; then
    echo "  - 备份旧版本..."
    backup_time=$(date +%Y%m%d_%H%M%S)
    tar -czpf "$PROJECT_ROOT/frontend_backup_$backup_time.tar.gz" -C "$PROJECT_ROOT" frontend 2>/dev/null || true
    rm -rf $FRONTEND_DIR/*
fi

# 复制新版本
cp -r $PROJECT_ROOT/dist/* $FRONTEND_DIR/
echo -e "${GREEN}  ✅ 前端部署完成${NC}"
echo ""

# ------------------------------------------------------------------------------
# 5. 部署后端
# ------------------------------------------------------------------------------
echo -e "${YELLOW}📦 部署后端...${NC}"

if [ !f "$PROJECT_ROOT/$JAR_FILE" ]; then
    echo -e "${RED}❌ 错误: 请先上传 jar 包到 $PROJECT_ROOT/$JAR_FILE${NC}"
    exit 1
fi

# 复制jar包
cp $PROJECT_ROOT/$JAR_FILE $BACKEND_DIR/
echo -e "${GREEN}  ✅ 后端部署完成${NC}"
echo ""

# ------------------------------------------------------------------------------
# 6. 配置Nginx
# ------------------------------------------------------------------------------
echo -e "${YELLOW}⚙️  配置Nginx...${NC}"

cat > /etc/nginx/conf.d/kebi-supermarket.conf << 'EOF'
# 克比超市管理系统 - Nginx 配置文件

server {
    listen 80;
    server_name localhost;

    # 前端静态文件根目录
    root /home/project/frontend;
    index index.html;

    # Gzip压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/x-javascript application/xml application/javascript application/json;

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }

    # 前端路由 - Vue History模式支持
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API接口代理到后端
    location /api/ {
        proxy_pass http://127.0.0.1:8787/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # 错误页面
    error_page 500 502 503 504 /50x.html;
    location = /50x.html {
        root /usr/share/nginx/html;
    }
}
EOF

echo -e "${GREEN}  ✅ Nginx配置完成${NC}"
echo ""

# ------------------------------------------------------------------------------
# 7. 启动服务
# ------------------------------------------------------------------------------
echo -e "${YELLOW}🚀 启动服务...${NC}"

# 启动Nginx
echo "  - 启动Nginx..."
nginx -t && systemctl restart nginx
echo -e "${GREEN}  ✅ Nginx启动成功${NC}"

# 启动后端
echo "  - 启动后端..."
cd $BACKEND_DIR
nohup java -jar $JAR_FILE \
    --spring.profiles.active=dev \
    --server.port=8787 \
    --spring.datasource.url="jdbc:mysql://localhost:3306/kebi_supermarket?useSSL=false&serverTimezone=Asia/Shanghai" \
    --spring.datasource.username=root \
    --spring.datasource.password="${DB_PASSWORD:-your_password}" \
    > $BACKEND_DIR/app.log 2>&1 &

echo "  - 后端PID: $!"
echo -e "${GREEN}  ✅ 后端启动成功${NC}"
echo ""

# ------------------------------------------------------------------------------
# 8. 等待服务启动
# ------------------------------------------------------------------------------
echo -e "${YELLOW}⏳ 等待服务启动...${NC}"
sleep 10

# 检查服务状态
echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  服务状态检查${NC}"
echo -e "${BLUE}========================================${NC}"

# 检查后端
if curl -s http://localhost:8787/api/auth/login > /dev/null 2>&1 || [ $? -eq 0 ] || [ $? -eq 52 ]; then
    echo -e "${GREEN}✅ 后端服务: 运行中 (端口 8787)${NC}"
else
    echo -e "${YELLOW}⚠️  后端服务: 启动中，请稍后...${NC}"
fi

# 检查Nginx
if systemctl is-active --quiet nginx; then
    echo -e "${GREEN}✅ Nginx服务: 运行中${NC}"
else
    echo -e "${RED}❌ Nginx服务: 未运行${NC}"
fi

# 检查端口
echo ""
echo -e "${BLUE}端口监听状态:${NC}"
netstat -tlnp | grep -E '8787|80' || ss -tlnp | grep -E '8787|80'

echo ""
echo -e "${BLUE}========================================${NC}"
echo -e "${GREEN}✅ 部署完成！${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "${GREEN}访问地址: http://你的服务器IP/${NC}"
echo -e "${GREEN}默认账号: admin / 123456${NC}"
echo ""
echo -e "${YELLOW}查看日志:${NC}"
echo "  - 后端日志: tail -f $BACKEND_DIR/app.log"
echo "  - Nginx日志: tail -f /var/log/nginx/error.log"
echo ""
echo -e "${YELLOW}重启服务:${NC}"
echo "  - 重启后端: kill \$(pgrep -f $JAR_FILE) && cd $BACKEND_DIR && nohup java -jar $JAR_FILE --spring.profiles.active=dev > app.log 2>&1 &"
echo "  - 重启Nginx: systemctl restart nginx"
echo ""
