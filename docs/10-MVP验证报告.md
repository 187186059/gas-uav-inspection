# MVP 验证报告

**日期：** 2026-04-21 23:15  
**版本：** v1.0 MVP  
**验证人：** 宸小虾（AI助手）

---

## 一、系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        用户浏览器                                 │
│                  http://10.1.0.14:3000                           │
└───────────────────────────┬─────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                    plus-ui 前端 (Vite Dev)                       │
│              Vue3 + TypeScript + Leaflet + ECharts               │
│                      Port: 3000                                  │
└───────────────────────────┬─────────────────────────────────────┘
                            │ /dev-api → proxy → :8080
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│              RuoYi-Vue-Plus 后端 (Spring Boot)                   │
│          ruoyi-admin + ruoyi-uav (28 Java文件)                   │
│                      Port: 8080                                  │
└────────┬──────────────────────┬──────────────────────────────────┘
         │                      │
         ▼                      ▼
┌──────────────────┐  ┌────────────────────────────────────────────┐
│   MySQL 8.0      │  │        AI 检测微服务 (FastAPI)              │
│   Port: 3306     │  │   YOLO(粗检) + QwenVL(精检) + Redis队列    │
│   DB: gas_sales  │  │            Port: 8000                       │
└──────────────────┘  └────────────────┬───────────────────────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │   Redis 7.4      │
                              │   Port: 6379     │
                              └──────────────────┘
```

## 二、服务状态

| 服务 | 端口 | 状态 | 说明 |
|------|------|------|------|
| MySQL 8.0 | 3306 | ✅ 运行中 | gas_sales 库，含 RuoYi 系统表 + UAV 4张表 |
| Redis 7.4 | 6379 | ✅ 运行中 | 密码 ruoyi123，AI 队列已连通 |
| RuoYi 后端 | 8080 | ✅ 运行中 | 28个Java文件全部编译通过 |
| AI 服务 | 8000 | ✅ 运行中 | Redis✅ QwenVL✅ YOLO模型后台下载中 |
| 前端 | 3000 | ✅ 运行中 | Vite dev 模式，5个UAV页面 |

## 三、数据库验证

| 数据项 | 数量 | 说明 |
|--------|------|------|
| UAV 设备 | 3 | 大疆 M300 RTK、M30T、Mavic 3E |
| UAV 任务 | 2 | 管道巡检、燃气站巡检 |
| UAV 检测记录 | 5 | 含模拟检测数据 |
| UAV 报告 | 1 | 巡检报告 |
| UAV 菜单权限 | 24 | 目录 + 5个二级菜单 + 按钮权限 |
| 角色菜单绑定 | 39 | admin 角色已绑定所有 UAV 权限 |

## 四、后端模块验证

### 编译结果
```
[INFO] ruoyi-uav .......................................... SUCCESS [2.308 s]
[INFO] ruoyi-admin ........................................ SUCCESS [5.772 s]
[INFO] BUILD SUCCESS (46.561s)
```

### API 端点 (4个 Controller)
- `/uav/device` — 设备管理 CRUD
- `/uav/task` — 任务管理 CRUD  
- `/uav/target` — 检测目标 CRUD
- `/uav/report` — 巡检报告 CRUD

### 代码规范
- ✅ Entity 继承 TenantEntity + @Data + @TableName + @TableLogic
- ✅ Bo/Vo 分离 + @AutoMapper 自动转换
- ✅ Mapper extends BaseMapperPlus<Entity, Vo>
- ✅ Service 使用 @RequiredArgsConstructor + final 注入
- ✅ Controller extends BaseController + @SaCheckPermission + R<T>

## 五、前端页面验证

### 页面文件 (5个)
- `views/uav/device/index.vue` — 设备管理列表
- `views/uav/task/index.vue` — 任务管理列表
- `views/uav/detection/index.vue` — 检测记录列表
- `views/uav/report/index.vue` — 巡检报告列表
- `views/uav/gis/index.vue` — GIS 地图 (Leaflet + ECharts)

### API 封装 (8个TS文件)
- `api/uav/device/` — types.ts + index.ts
- `api/uav/task/` — types.ts + index.ts
- `api/uav/detection/` — types.ts + index.ts
- `api/uav/report/` — types.ts + index.ts

## 六、AI 服务验证

### FastAPI 端点
- `GET /health` — 健康检查
- `POST /api/v1/detect/yolo` — YOLO 粗检测
- `POST /api/v1/detect/qwen` — QwenVL 精确认
- `POST /api/v1/detect/batch` — 批量检测
- `GET /api/v1/queue/status` — 队列状态
- `GET /api/v1/model/info` — 模型信息
- 完整 Swagger 文档：`http://10.1.0.14:8000/docs`

### 组件状态
| 组件 | 状态 | 说明 |
|------|------|------|
| Redis 连接 | ✅ 已连通 | localhost:6379, db=0 |
| QwenVL | ✅ 已初始化 | qwen-vl-max 模型，DashScope API |
| YOLO | 🔄 下载中 | yolov8m.pt (49.7MB)，后台异步下载 |

## 七、已修复的问题

1. **Maven 版本缺失** — 父 POM dependencyManagement 中添加 ruoyi-uav
2. **idempotent 依赖缺失** — ruoyi-uav pom.xml 添加 ruoyi-common-idempotent
3. **config 变量遮蔽** — yolo/qwen/queue 检测器中参数名 `config` 遮蔽全局 `config`
4. **AI 服务启动阻塞** — YOLO 模型下载改为异步后台加载
5. **Redis 密码不匹配** — 重置 Redis 密码为 ruoyi123
6. **MySQL 连接配置** — 修改 application-dev.yml 指向 gas_sales 库
7. **前端 import 错误** — types.ts 去掉 `@/api/base` 无效导入
8. **前端函数重名** — detection/report 页面 `handleQuery` 重命名为 `handleView`
9. **GIS 中文键名** — 对象字面量中文键名加引号
10. **UAV 菜单未分配** — admin 角色绑定所有 UAV 菜单权限

## 八、访问信息

| 项目 | 地址 |
|------|------|
| 前端页面 | http://10.1.0.14:3000 |
| 后端 API | http://10.1.0.14:8080 |
| AI 服务文档 | http://10.1.0.14:8000/docs |
| 登录账号 | admin / admin123 |

## 九、待完成事项

1. **YOLO 模型下载完成** — 约30分钟（后台进行中）
2. **前端页面联调** — 需通过浏览器登录验证完整流程
3. **GIS 地图实际渲染** — 需有 Leaflet tile server 或使用在线地图
4. **前后端完整联调** — CRUD 增删改查全流程测试
5. **生产部署配置** — nginx 反向代理、SSL、进程守护等
