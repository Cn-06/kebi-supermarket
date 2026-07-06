# 克比超市管理系统 - 一键上线指南

## 📋 目录

1. [本地配置修改](#1-本地配置修改)
2. [前端打包](#2-前端打包)
3. [上传文件到服务器](#3-上传文件到服务器)
4. [服务器部署](#4-服务器部署)
5. [服务管理命令](#5-服务管理命令)
6. [故障排查](#6-故障排查)

---

## 1. 本地配置修改

### 1.1 前端配置

**文件: `frontend/src/api/axios.js`**

```javascript
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const instance = axios.create({
  baseURL: '/api',  // ⭐ 改为 /api
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  withCredentials: true
})
```

**文件: `frontend/vite.config.js`**

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import mkcert from 'vite-plugin-mkcert'
import path from 'path'

export default defineConfig({
  plugins: [vue(), mkcert()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    host: '0.0.0.0',
    port: 5176,
    strictPort: false,
    https: false,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8787',
        changeOrigin: true,
        secure: false
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    rollupOptions: {
      output: {
        manualChunks: {
          'element-plus': ['element-plus'],
          'vue': ['vue', 'vue-router', 'pinia']
        }
      }
    }
  }
})
```

### 1.2 后端配置

**文件: `backend/src/main/resources/application.yml`**

```yaml
server:
  port: 8787
  servlet:
    context-path: /
  ssl:
    enabled: false

spring:
  profiles:
    active: dev
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:kebi_supermarket}?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8&useUnicode=true
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:root}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      minimum-idle: 5
      maximum-pool-size: 20
      idle-timeout: 30000
      connection-timeout: 30000
      connection-test-query: SELECT 1
  sql:
    init:
      mode: never
  cache:
    type: simple

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.kebi.supermarket.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

jwt:
  secret: ${JWT_SECRET:kebi-supermarket-secret-key-2024-please-change-in-production-environment}
  expiration: ${JWT_EXPIRATION:86400000}

alipay:
  app-id: ${ALIPAY_APP_ID:}
  private-key: ${ALIPAY_PRIVATE_KEY:}
  alipay-public-key: ${ALIPAY_PUBLIC_KEY:}
  gateway: ${ALIPAY_GATEWAY:openapi.alipaydev.com}
  sandbox: ${ALIPAY_SANDBOX:true}
  notify-url: ${ALIPAY_NOTIFY_URL:http://localhost:8080/api/payment/alipay/notify}

logging:
  level:
    com.kebi.supermarket: DEBUG
    org.mybatis: DEBUG

# 智谱GLM AI配置
zhipu:
  api-key: ${ZHIPU_API_KEY:你的API密钥}
  model: glm-4-flash
  base-url: https://open.bigmodel.cn/api/paas/v4/chat/completions
  timeout: 30000

# 保留DeepSeek配置作为备份
deepseek:
  api-key: ${DEEPSEEK_API_KEY:}
  model: deepseek-chat
  base-url: https://api.deepseek.com/v1
  timeout: 30000
  mock: true
```

---

## 2. 前端打包

### 2.1 安装依赖

```bash
cd frontend
npm install
```

### 2.2 打包

```bash
npm run build
```

打包完成后，会在 `frontend/dist` 目录生成静态文件。

### 2.3 验证打包结果

```bash
ls -la dist/
```

确认文件结构：
```
dist/
├── index.html
├── assets/
│   ├── js/
│   └── css/
└── ...
```

---

## 3. 上传文件到服务器

### 3.1 创建项目目录

在服务器上执行：

```bash
# 创建项目目录
sudo mkdir -p /home/project/frontend
sudo mkdir -p /home/project/backend

# 设置权限
sudo chown -R $USER:$USER /home/project
```

### 3.2 上传前端文件

使用 scp 或其他工具上传：

```bash
# 方法1: scp (在本地执行)
scp -r frontend/dist/* user@your-server:/home/project/frontend/

# 方法2: rsync (推荐，更快)
rsync -avz frontend/dist/* user@your-server:/home/project/frontend/

# 方法3: 使用 FileZilla 等 FTP 工具
# 直接拖拽 dist 目录下的所有文件到 /home/project/frontend
```

### 3.3 上传后端 jar 包

```bash
# 1. 先打包后端（在本地 backend 目录执行）
cd backend
mvn clean package -DskipTests

# 2. 上传 jar 包
scp target/kebi-supermarket-1.0.0.jar user@your-server:/home/project/

# 或者手动复制 jar 包到服务器指定位置
```

---

## 4. 服务器部署

### 4.1 配置防火墙

```bash
# 开放必要端口
sudo firewall-cmd --permanent --add-port=80/tcp
sudo firewall-cmd --permanent --add-port=8787/tcp
sudo firewall-cmd --reload

# 或者使用 iptables
sudo iptables -A INPUT -p tcp --dport 80 -j ACCEPT
sudo iptables -A INPUT -p tcp --dport 8787 -j ACCEPT
```

### 4.2 配置 Nginx

**方法1: 使用一键部署脚本（推荐）**

```bash
# 上传并执行部署脚本
chmod +x deploy.sh
sudo ./deploy.sh
```

**方法2: 手动配置**

```bash
# 创建 Nginx 配置文件
sudo vim /etc/nginx/conf.d/kebi-supermarket.conf
```

**完整 Nginx 配置:**

```nginx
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
```

### 4.3 启动服务

```bash
# 1. 检查 Nginx 配置
sudo nginx -t

# 2. 重启 Nginx
sudo systemctl restart nginx

# 3. 启动后端（后台运行）
cd /home/project/backend
nohup java -jar kebi-supermarket-1.0.0.jar \
    --spring.profiles.active=dev \
    --server.port=8787 \
    --spring.datasource.url="jdbc:mysql://localhost:3306/kebi_supermarket?useSSL=false&serverTimezone=Asia/Shanghai" \
    --spring.datasource.username=root \
    --spring.datasource.password="${DB_PASSWORD:-your_password}" \
    > app.log 2>&1 &

# 4. 查看后端启动日志
tail -f app.log
```

### 4.4 验证部署

```bash
# 检查端口监听
netstat -tlnp | grep -E '8787|80'

# 测试后端接口
curl -X POST http://localhost:8787/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'

# 测试 Nginx
curl http://localhost/

# 测试完整流程
curl -X POST http://localhost/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

---

## 5. 服务管理命令

### 5.1 后端服务

```bash
# 停止后端
pkill -f kebi-supermarket-1.0.0.jar

# 或者
kill $(pgrep -f kebi-supermarket-1.0.0.jar)

# 重启后端
pkill -f kebi-supermarket-1.0.0.jar && cd /home/project/backend && nohup java -jar kebi-supermarket-1.0.0.jar --spring.profiles.active=dev > app.log 2>&1 &

# 查看后端日志
tail -f /home/project/backend/app.log

# 查看后端进程
ps aux | grep kebi-supermarket
```

### 5.2 Nginx 服务

```bash
# 检查配置
sudo nginx -t

# 启动
sudo systemctl start nginx

# 停止
sudo systemctl stop nginx

# 重启
sudo systemctl restart nginx

# 重载配置
sudo systemctl reload nginx

# 查看 Nginx 日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

### 5.3 一键部署（推荐）

```bash
# 使用一键部署脚本
cd /home/project
chmod +x deploy.sh
sudo ./deploy.sh
```

---

## 6. 故障排查

### 6.1 前端 404

**问题**: 访问页面显示 404

**解决方案**:
```bash
# 检查 Nginx 配置
sudo cat /etc/nginx/conf.d/kebi-supermarket.conf

# 确保 try_files 配置正确
# 应该是: try_files $uri $uri/ /index.html;

# 重载 Nginx
sudo nginx -s reload
```

### 6.2 后端无法启动

**问题**: 后端启动失败

**解决方案**:
```bash
# 查看错误日志
cat /home/project/backend/app.log

# 常见问题:
# 1. 端口被占用
netstat -tlnp | grep 8787
pkill -f kebi-supermarket-1.0.0.jar

# 2. 数据库连接失败
# 检查 MySQL 是否运行
systemctl status mysql
# 或
systemctl status mysqld

# 3. 重新配置数据库连接
cd /home/project/backend
java -jar kebi-supermarket-1.0.0.jar \
  --spring.datasource.url="jdbc:mysql://localhost:3306/kebi_supermarket?useSSL=false&serverTimezone=Asia/Shanghai" \
  --spring.datasource.username=root \
  --spring.datasource.password="${DB_PASSWORD:-你的密码}"
```

### 6.3 API 请求 502

**问题**: API 请求返回 502 Bad Gateway

**解决方案**:
```bash
# 1. 检查后端是否运行
ps aux | grep kebi-supermarket

# 2. 检查端口
netstat -tlnp | grep 8787

# 3. 重启后端
cd /home/project/backend
pkill -f kebi-supermarket-1.0.0.jar
nohup java -jar kebi-supermarket-1.0.0.jar --spring.profiles.active=dev > app.log 2>&1 &

# 4. 检查 Nginx 日志
sudo tail -f /var/log/nginx/error.log
```

### 6.4 前端无法访问 API

**问题**: 前端请求失败，CORS 错误

**解决方案**:
```bash
# 确保后端 CORS 配置正确
# 后端 SecurityConfig 中应该包含:
# .antMatchers("/api/**").permitAll()

# 重启后端
pkill -f kebi-supermarket-1.0.0.jar
cd /home/project/backend
nohup java -jar kebi-supermarket-1.0.0.jar --spring.profiles.active=dev > app.log 2>&1 &

# 检查 Nginx 代理配置
sudo cat /etc/nginx/conf.d/kebi-supermarket.conf
# 确保有:
# location /api/ {
#     proxy_pass http://127.0.0.1:8787/api/;
# }
```

### 6.5 查看实时日志

```bash
# 后端日志
tail -f /home/project/backend/app.log

# Nginx 访问日志
sudo tail -f /var/log/nginx/access.log

# Nginx 错误日志
sudo tail -f /var/log/nginx/error.log

# 系统日志
sudo journalctl -u nginx -f
```

---

## 🎉 部署完成！

**访问地址**: http://你的服务器IP/

**默认账号**:
- 管理员: admin / 123456
- 顾客: guest / 123456

**注意事项**:
1. 请及时修改默认密码
2. 生产环境请配置 HTTPS
3. 定期备份数据库
4. 查看日志监控系统运行状态

---

## 📞 技术支持

如遇问题，请检查：
1. 所有服务是否正常运行
2. 防火墙端口是否开放
3. 日志文件中的错误信息
4. 数据库连接是否正常
