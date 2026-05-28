# Resource Monitor

轻量级服务器资源监控面板，实时展示 CPU、内存、网络、磁盘等系统指标。

## 技术栈

- **后端**: Java 17 + Spring Boot 3.2 + OSHI（系统指标采集）
- **前端**: HTML5 + CSS3 + ECharts 5（数据可视化）
- **实时推送**: WebSocket（服务端每 2 秒主动推送）
- **容器化**: Docker + Docker Compose
- **CI/CD**: GitHub Actions 自动构建并推送镜像

## 本地运行

```bash
# 克隆项目
git clone https://github.com/wulu/resource-monitor.git
cd resource-monitor

# 一键启动
docker-compose up -d

# 浏览器访问
# http://localhost:8080
```

## 手动构建

```bash
# 后端
cd backend
docker build -t resource-monitor-backend .

# 前端
cd frontend
docker build -t resource-monitor-frontend .
```

## 项目结构

```
resource-monitor/
├── backend/
│   ├── src/main/java/com/monitor/
│   │   ├── MonitorApplication.java       # Spring Boot 入口
│   │   ├── config/WebSocketConfig.java   # WebSocket 注册
│   │   ├── model/SystemMetrics.java      # 指标数据模型
│   │   ├── service/MetricsCollector.java # OSHI 采集 + 调度
│   │   ├── controller/MetricsController.java  # REST API
│   │   └── websocket/MetricsWebSocketHandler.java  # WS 推送
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── index.html     # Dashboard 页面 + ECharts
│   ├── style.css       # 暗色主题样式
│   ├── nginx.conf      # Nginx 反向代理
│   └── Dockerfile
├── docker-compose.yml
└── .github/workflows/deploy.yml
```

## API

| 路径 | 类型 | 说明 |
|---|---|---|
| `/ws/metrics` | WebSocket | 实时指标推送（每 2s） |
| `/api/metrics/current` | GET | 当前指标快照 |
| `/api/metrics/history` | GET | 最近 10 分钟历史数据 |

## 作者

Wu Lu — 江苏农林职业技术学院 云计算应用技术 2026 届
