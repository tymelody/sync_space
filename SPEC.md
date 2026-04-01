# 同频 (SyncSpace) - 实时互动校园兴趣社区

## 1. 项目概述

**项目名称**: SyncSpace (同频)
**项目类型**: 前后端分离全栈应用
**核心功能**: 小红书式内容社区 + 同步观影/听歌房间
**目标用户**: 大学生群体

## 2. 技术栈

### 后端
- **框架**: Spring Boot 3.3.x
- **语言**: Java 17 (LTS)
- **ORM**: MyBatis-Plus 3.5.x
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.x
- **实时通信**: Spring WebSocket + Netty
- **安全**: JWT + Spring Security
- **构建**: Maven 3.9.x

### 前端
- **框架**: Vue 3 + Vite 5.x
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP**: Axios
- **UI**: Element Plus
- **WebSocket**: 原生 WebSocket API

## 3. 功能模块

### 3.1 内容社区模块
- 笔记发布（图文/视频）
- 笔记浏览（瀑布流推荐流）
- 点赞/收藏/评论
- 标签管理
- 用户关注

### 3.2 实时互动模块
- 创建/加入同步房间
- 房间状态同步（播放/暂停/跳转）
- 实时弹幕
- 房主权限控制
- 断线重连

### 3.3 用户中心模块
- 用户注册/登录
- JWT认证
- 个人信息管理
- 浏览历史
- 兴趣标签设置

### 3.4 媒体资源模块
- 文件上传（直传OSS/本地）
- 视频封面提取
- 媒体URL管理

## 4. 数据库设计

### 4.1 MySQL 表
- `user`: 用户表
- `note`: 笔记表
- `note_like`: 笔记点赞表
- `note_collect`: 笔记收藏表
- `note_comment`: 笔记评论表
- `room`: 同步房间表
- `room_member`: 房间成员表
- `danmaku`: 弹幕记录表
- `follow`: 用户关注表

### 4.2 Redis 数据结构
- `hot_notes`: ZSet (热点笔记)
- `room:{id}:state`: Hash (房间状态)
- `room:{id}:members`: Set (房间在线用户)
- `user:session:{token}`: String (用户会话)

## 5. API 接口

### 5.1 REST API
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/notes` - 发布笔记
- `GET /api/notes/feed` - 获取推荐流
- `GET /api/notes/{id}` - 笔记详情
- `POST /api/notes/{id}/like` - 点赞
- `POST /api/notes/{id}/collect` - 收藏
- `POST /api/rooms` - 创建房间
- `GET /api/rooms` - 获取房间列表
- `GET /api/rooms/{id}` - 房间详情

### 5.2 WebSocket
- `/ws/sync-room/{roomId}` - 房间同步连接
- 消息类型: `PLAY`, `PAUSE`, `SEEK`, `DANMAKU`, `JOIN`, `LEAVE`, `SYNC`

## 6. 项目结构

```
sync_space/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/syncspace/
│   │       ├── SyncSpaceApplication.java
│   │       ├── config/          # 配置类
│   │       ├── controller/      # 控制器
│   │       ├── service/         # 服务层
│   │       ├── mapper/         # MyBatis Mapper
│   │       ├── entity/          # 实体类
│   │       ├── dto/            # 数据传输对象
│   │       ├── websocket/      # WebSocket处理
│   │       └── security/       # 安全配置
│   └── src/main/resources/
│       └── application.yml
├── frontend/                # Vue 前端
│   ├── src/
│   │   ├── api/             # API 调用
│   │   ├── views/           # 页面
│   │   ├── components/      # 组件
│   │   ├── stores/          # Pinia stores
│   │   └── router/          # 路由
│   └── package.json
├── docker/                  # Docker 配置
│   ├── docker-compose.yml
│   ├── mysql/
│   └── redis/
└── SPEC.md
```

## 7. 部署要求

- Docker 24.x
- MySQL 8.0
- Redis 7.x
- JDK 17
- Node.js 18+

## 8. 性能目标

- 信息流加载 < 800ms
- 房间状态同步延迟 < 200ms
- 弹幕延迟 < 500ms
- 支持 50 房间 x 20 人并发
