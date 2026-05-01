# 🚁 无人机 GIS 巡检系统（UAV-GIS-Inspection）

## 项目概述

基于 RuoYi 框架构建的端云协同无人机 GIS 巡检系统，实现 YOLO 小模型粗检测 + QwenVL 大模型精检测的混合目标检测方案。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.x + RuoYi 框架 |
| 前端 | Vue3 + Element Plus + Leaflet/OpenLayers |
| 数据库 | MySQL 8.0（业务 + 空间扩展） |
| 缓存/队列 | Redis 7 |
| AI 服务 | Python FastAPI + YOLO v8 + QwenVL |
| 任务调度 | PowerJob |
| 部署 | Docker + Docker Compose |

## 项目结构

```
uav-gis-inspection/
├── docs/                    # 项目文档
│   ├── 01-项目方案文档.md
│   ├── 02-数据库设计文档.md
│   ├── 03-API接口文档.md
│   ├── 04-实施计划.md
│   └── 05-部署运维文档.md
├── sql/                     # SQL 脚本
│   ├── uav_schema.sql       # 建表脚本
│   └── uav_menu.sql         # 菜单权限脚本
├── ruoyi-uav/               # RuoYi 扩展模块
│   └── src/main/java/com/ruoyi/uav/
│       ├── domain/          # 实体类
│       ├── mapper/          # DAO
│       ├── service/         # 服务层
│       ├── controller/      # 控制器
│       └── config/          # 配置
├── uav-ai-service/          # AI 检测微服务
│   ├── app/
│   │   ├── main.py
│   │   ├── api/
│   │   ├── services/
│   │   └── models/
│   ├── requirements.txt
│   └── Dockerfile
├── frontend/                # 前端页面
│   └── src/views/uav/
│       ├── device/
│       ├── task/
│       ├── detection/
│       ├── alert/
│       ├── report/
│       └── gis/
├── scripts/                 # 运维脚本
│   ├── init.sh              # 初始化脚本
│   └── deploy.sh            # 部署脚本
├── docker-compose.yml       # Docker 编排
└── README.md                # 项目说明
```

## Agent 团队分工

| 角色 | Agent | 职责 |
|------|-------|------|
| 项目经理 | PM Agent | 项目管理、文档管理、进度跟踪 |
| 后端开发 | Backend Agent | RuoYi 模块开发、API 接口 |
| AI 工程师 | AI Agent | YOLO+QwenVL 检测服务 |
| 前端开发 | Frontend Agent | Vue3 页面开发、GIS 可视化 |
| DBA | DBA Agent | 数据库设计、SQL 优化 |

## 快速开始

```bash
# 1. 初始化数据库
docker exec gas-mysql mysql -u root -pGasSales@2026 gas_sales < sql/uav_schema.sql

# 2. 启动服务
docker-compose up -d

# 3. 访问系统
# 前端：http://localhost
# API：http://localhost:8080
# AI 服务：http://localhost:8000
```

## 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| v0.1 | 2026-04-21 | 项目初始化，方案设计 |
