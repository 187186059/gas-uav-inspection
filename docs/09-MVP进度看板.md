# UAV-GIS-Inspection MVP 进度看板

> **更新时间**：2026-04-21 21:55 UTC  
> **目标**：明早出第一版可运行 MVP  
> **项目负责人**：宸小虾

---

## MVP 范围

| 模块 | 功能 | 状态 |
|------|------|------|
| **后端 ruoyi-uav** | 4 张表 CRUD + GIS 查询 | 🔄 开发中 |
| **AI 服务** | FastAPI + YOLO + QwenVL 集成 | 🔄 开发中 |
| **前端 plus-ui** | 5 个页面 + API 封装 + GIS 地图 | 🔄 开发中 |
| **数据库** | 表结构 + 测试数据 + 菜单权限 | 🔄 执行中 |

## Agent 任务跟踪

| Agent | 任务 | Session Key | 状态 |
|-------|------|-------------|------|
| Backend | 28 个 Java 文件（Entity/Bo/Vo/Mapper/Service/Controller） | subagent:0bf007b7 | 🔄 运行中（10分钟超时） |
| AI Agent | main.py 集成 + config 修复 + 启动脚本 | subagent:203388d0 | 🔄 运行中（10分钟超时） |
| Frontend | npm install + API 封装 + 5 个页面 | subagent:ab0d1485 | 🔄 运行中（10分钟超时） |
| DBA | 表结构验证 + 菜单权限 + 测试数据 | subagent:87400adc | 🔄 运行中（5分钟超时） |

## 代码位置

| 代码 | 路径 |
|------|------|
| 后端模块 | /opt/gas-sales/projects/gas-sales-system/ruoyi-modules/ruoyi-uav/ |
| 前端项目 | /opt/gas-sales/projects/plus-ui/ |
| AI 服务 | /root/projects/uav-gis-inspection/uav-ai-service/ |
| 数据库 | gas_sales (MySQL 8.0, gas-mysql 容器) |
