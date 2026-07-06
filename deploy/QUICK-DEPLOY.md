# 🚀 一键上线 - 极简版

## 本地操作

### 1. 修改配置（已完成）

前端: `frontend/src/api/axios.js` → `baseURL: '/api'`
前端: `frontend/vite.config.js` → 代理到 `http://127.0.0.1:8787`
后端: `backend/src/main/resources/application.yml` → 端口 8787，关闭 SSL，激活 dev

### 2. 打包前端

```bash
cd frontend
npm install
npm run build
```

上传 `frontend/dist/*` 到服务器 `/home/project/frontend/`

### 3. 打包后端

```bash
cd backend
mvn clean package -DskipTests
```

上传 `backend/target/kebi-supermarket-1.0.0.jar` 到服务器 `/home/project/`

---

## 服务器操作（一条命令搞定）

```bash
# 一键部署（推荐）
chmod +x deploy.sh && ./deploy.sh

# 或者手动部署：

# 1. 安装依赖
yum install -y nginx java-1.8.0-openjdk mysql-server

# 2. 配置 Nginx
cat > /etc/nginx/conf.d/kebi-supermarket.conf << 'EOF'
server {
    listen 80;
    server_name localhost;
    root /home/project/frontend;
    index index.html;

    gzip on;
    gzip_types text/plain text/css application/json application/javascript;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8787/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
EOF

# 3. 启动服务
systemctl restart nginx

cd /home/project
nohup java -jar kebi-supermarket-1.0.0.jar \
    --spring.profiles.active=dev \
    --server.port=8787 \
    > app.log 2>&1 &

# 4. 验证
curl http://localhost/api/auth/login
```

---

## 访问

🌐 **http://你的服务器IP/**

👤 **admin / 123456**

---

## 服务管理

```bash
# 查看状态
netstat -tlnp | grep -E '8787|80'

# 重启后端
pkill -f kebi-supermarket-1.0.0.jar
cd /home/project && nohup java -jar kebi-supermarket-1.0.0.jar --spring.profiles.active=dev > app.log 2>&1 &

# 重启 Nginx
systemctl restart nginx

# 查看日志
tail -f /home/project/app.log
```

---

## 故障排查

**502 Bad Gateway?**
```bash
# 检查后端
ps aux | grep kebi-supermarket

# 重启后端
cd /home/project && java -jar kebi-supermarket-1.0.0.jar --spring.profiles.active=dev
```

**前端404?**
```bash
# 检查文件
ls -la /home/project/frontend/

# 重载 Nginx
nginx -s reload
```

**后端启动失败?**
```bash
# 查看详细日志
cat /home/project/app.log

# 检查端口占用
netstat -tlnp | grep 8787
```

---

✅ **部署完成！**
