# SyncSpace (同频) - 实时互动校园兴趣社区

## 系统要求
- JDK 17
- Maven 3.9+
- Node.js 18+
- MySQL 8.0
- Redis 7.x
- Docker 24.x (可选，用于容器化部署)

## 快速启动

### 方式一: Docker Compose (推荐)

```bash
cd docker
docker-compose up -d
```

服务启动后访问 http://localhost:3000

### 方式二: 本地开发模式

**1. 启动 MySQL 和 Redis**

确保 MySQL 运行在 `localhost:3306`，Redis 运行在 `localhost:6379`。
执行 `docker/mysql/init.sql` 初始化数据库。

**2. 启动后端**

```bash
cd backend
mvn spring-boot:run
```

**3. 启动前端**

```bash
cd frontend
npm install
npm run dev
```

## 访问地址

| 服务 | 地址 |
|------|------|
| 前端页面 | http://localhost:3000 |
| 后端 API | http://localhost:8080 |
| MySQL | localhost:3306 (root / root123456) |
| Redis | localhost:6379 |

## 演示账号

| 用户名 | 密码 | 说明 |
|--------|------|------|
| demo | 123456 | 体验官账号 |
| alice | 123456 | 测试账号 |

## 技术栈

**后端:** Spring Boot 3.3 / MyBatis-Plus / MySQL 8 / Redis 7 / WebSocket / JWT

**前端:** Vue 3 / Vite 5 / Pinia / Element Plus / Vue Router 4

## 主要功能

1. **发现/首页** - 瀑布流笔记推荐，标签分类浏览
2. **笔记详情** - 查看、点赞、收藏、评论笔记
3. **发布中心** - 发布图文/视频笔记，支持标签
4. **同步影院** - 创建/加入同步观影房间，房主控制播放
5. **实时弹幕** - WebSocket 实时弹幕推送
6. **个人中心** - 个人资料、我的笔记、我的收藏
7. **用户关注** - 关注/取关其他用户

## 项目结构

```
sync_space/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/syncspace/
│   │   ├── config/          # 配置 (CORS, Security, WebSocket, Redis, MyBatis)
│   │   ├── controller/      # REST 控制器
│   │   ├── service/         # 业务逻辑层
│   │   ├── mapper/          # MyBatis-Plus Mapper
│   │   ├── entity/          # 数据库实体
│   │   ├── dto/             # 数据传输对象
│   │   ├── security/        # JWT 认证
│   │   └── websocket/       # WebSocket 处理器
│   └── src/main/resources/
│       ├── application.yml
│       └── db/schema.sql
├── frontend/                # Vue 3 前端
│   ├── src/
│   │   ├── api/             # Axios API 封装
│   │   ├── views/           # 页面组件
│   │   ├── components/      # 通用组件
│   │   ├── stores/          # Pinia 状态管理
│   │   └── router/          # 路由配置
│   └── package.json
├── docker/                  # Docker 部署
│   ├── docker-compose.yml
│   ├── mysql/init.sql
│   └── nginx/default.conf
└── SPEC.md                  # 详细设计文档
```
