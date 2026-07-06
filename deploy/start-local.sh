#!/bin/bash
# ====================================================================
# 本地开发 - 一键启动脚本（Windows Git Bash / Linux / Mac）
# ====================================================================

echo "🚀 启动克比超市管理系统..."
echo ""

# 检查 Java
if ! command -v java &> /dev/null; then
    echo "❌ 错误: 未找到 Java，请先安装 JDK 8+"
    exit 1
fi

# 检查 Node.js
if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未找到 Node.js，请先安装 Node.js 16+"
    exit 1
fi

echo "✅ 环境检查通过"
echo ""

# 启动后端
echo "📦 启动后端服务..."
cd "$(dirname "$0")/../backend"
echo "  - 后端端口: 8787"
echo "  - 访问地址: http://localhost:8787"
java -jar target/kebi-supermarket-1.0.0.jar --spring.profiles.active=dev --server.port=8787 > backend.log 2>&1 &
BACKEND_PID=$!
echo "  - 后端PID: $BACKEND_PID"
echo "  - 日志文件: backend.log"
echo ""

# 等待后端启动
echo "⏳ 等待后端启动..."
for i in {1..30}; do
    if curl -s http://localhost:8787/api/auth/login > /dev/null 2>&1; then
        echo "✅ 后端启动成功!"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ 后端启动超时，请检查日志: tail -f backend.log"
        exit 1
    fi
    sleep 1
done
echo ""

# 启动前端
echo "📦 启动前端服务..."
cd "$(dirname "$0")/../frontend"
echo "  - 前端端口: 5176"
echo "  - 访问地址: http://localhost:5176"
npm run dev > frontend.log 2>&1 &
FRONTEND_PID=$!
echo "  - 前端PID: $FRONTEND_PID"
echo "  - 日志文件: frontend.log"
echo ""

# 等待前端启动
echo "⏳ 等待前端启动..."
for i in {1..30}; do
    if curl -s http://localhost:5176 > /dev/null 2>&1; then
        echo "✅ 前端启动成功!"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "⚠️  前端启动超时，请检查日志: tail -f frontend.log"
    fi
    sleep 1
done
echo ""

echo "=========================================="
echo "✅ 启动完成!"
echo "=========================================="
echo ""
echo "🌐 访问地址:"
echo "   前端: http://localhost:5176"
echo "   后端: http://localhost:8787"
echo ""
echo "👤 默认账号:"
echo "   管理员: admin / 123456"
echo "   顾客:   guest / 123456"
echo ""
echo "📝 查看日志:"
echo "   后端: tail -f backend/backend.log"
echo "   前端: tail -f frontend/frontend.log"
echo ""
echo "🛑 停止服务:"
echo "   kill $BACKEND_PID $FRONTEND_PID"
echo ""
echo "按 Ctrl+C 停止所有服务"
echo ""

# 等待用户按 Ctrl+C
trap "echo ''; echo '🛑 停止所有服务...'; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; exit 0" INT TERM

# 保持脚本运行
wait
