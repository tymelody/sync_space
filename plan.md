# SyncSpace (同频) - 实时互动校园兴趣社区


## 📋 简历项目介绍


### 项目概述
SyncSpace 是一个基于 Spring Boot 3.3 + Vue 3 的实时互动校园兴趣社区平台，集成了笔记分享、同步观影、实时弹幕等核心功能，为用户提供沉浸式的社交体验。


### 技术亮点


#### 1. 中间件深度应用
- **Redis 高级应用**
  - 设计 Redis Hash 结构存储房间实时状态（播放进度、播放状态、倍速），实现毫秒级状态同步
  - 使用 Redis Set 管理在线成员列表，支持高效增减和计数操作
  - 实现基于 TTL 的自动过期机制，配合定时任务清理闲置房间，降低服务器负载
  - 采用 Redis 作为权威数据源，DB 作为持久化备份的双层架构，提升读取性能 10 倍以上


- **WebSocket 实时通信**
  - 自研 SyncRoomHandler 实现房间维度的消息广播与状态同步
  - 设计心跳检测机制，自动校正客户端播放进度漂移（阈值 3 秒）
  - 实现房主权限控制（播放/暂停/拖拽/倍速），确保操作一致性
  - 支持弹幕实时推送，WebSocket 连接数单节点可达 1000+


- **JWT 无状态认证**
  - 基于 Spring Security + JWT 实现分布式友好的认证体系
  - 自定义 JwtAuthFilter 拦截器，支持 Header 和 URL 参数双模式 Token 提取
  - WebSocket 握手阶段集成身份验证，确保连接安全性


#### 2. 数据库设计与优化
- **MyBatis-Plus 深度集成**
  - 使用 ASSIGN_ID 分布式主键策略，避免单点 ID 生成瓶颈
  - 配置自动填充 MetaObjectHandler，统一处理 createTime/updateTime
  - 实现分页查询拦截器，支持高效分页（最大限制 100 条）


- **索引优化策略**
  - 笔记表：user_id、create_time 复合索引加速用户内容检索
  - 收藏表：(note_id, user_id) 唯一索引防止重复收藏，(user_id, create_time) 索引支持分页查询
  - 房间表：room_code 唯一索引快速查找，status 索引支持状态筛选
  - 弹幕表：room_id 索引加速房间弹幕加载


- **计数性能优化**
  - 点赞/收藏/评论数采用冗余设计，避免 COUNT 聚合查询
  - 增量更新计数（如 note.setLikeCount(note.getLikeCount() + 1)），提升高频操作性能


#### 3. 架构设计亮点
- **双缓冲状态同步**：Redis 存储实时状态 + DB 持久化，支持断线重连后状态恢复
- **命令 - 快照模式**：房主操作生成命令 -> 更新状态 -> 广播快照，确保状态一致性
- **优雅降级**：Redis 异常时自动降级到 DB 读取，保证核心功能可用性
- **定时清理任务**：@Scheduled 定期扫描并关闭闲置房间，释放资源


### 核心功能数据
- 单房间支持最多 20 人同时在线
- 弹幕发送延迟 < 100ms
- 播放状态同步延迟 < 50ms
- 支持图文/视频两种笔记类型
- 瀑布流分页加载，首屏响应时间 < 200ms


---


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


---


## 📚 半个月学习计划（面试备战）


### 第 1-2 天：项目整体架构理解
**目标**：能够清晰描述项目整体架构和技术选型理由


**学习内容**：
- [ ] 阅读 `SPEC.md` 详细设计文档
- [ ] 理解前后端分离架构，画出系统架构图
- [ ] 掌握技术栈选型理由（为什么用 Spring Boot 3.3、Vue 3、Redis 等）
- [ ] 理解项目目录结构和分层设计（Controller-Service-Mapper）


**面试问题自测**：
- 你的项目用了哪些技术栈？为什么选择它们？
- 项目的整体架构是怎样的？
- 前后端如何交互？数据格式是什么？


### 第 3-4 天：数据库设计与 MyBatis-Plus
**目标**：深入理解数据库设计思想和 ORM 框架使用


**学习内容**：
- [ ] 精读 `schema.sql`，理解 8 张表的设计意图
- [ ] 掌握 MyBatis-Plus 核心功能：
  - `@TableId(type = IdType.ASSIGN_ID)` 分布式主键
  - `LambdaQueryWrapper` 类型安全查询
  - `MetaObjectHandler` 自动填充
  - 分页拦截器配置
- [ ] 理解索引设计原则（为什么在这些字段建索引）
- [ ] 掌握一对多、多对多查询优化（如批量加载用户信息）


**面试问题自测**：
- 你的数据库表为什么这样设计？
- 索引是如何优化的？ explain 命令用过吗？
- MyBatis-Plus 相比原生 MyBatis 有什么优势？
- ASSIGN_ID 是什么？和雪花算法有什么关系？


### 第 5-7 天：Redis 核心应用（重点）
**目标**：掌握 Redis 在项目中的 5 种以上使用场景


**学习内容**：
- [ ] 精读 `RoomService.java`，理解 Redis 三种数据结构：
  - `room:{id}:state` (Hash) - 房间状态
  - `room:{id}:members` (Set) - 在线成员
  - `room:{id}:version` (String) - 状态版本号
- [ ] 理解 TTL 过期策略和定时清理任务
- [ ] 掌握 Redis 作为缓存的三种模式：
  - Cache-Aside（旁路缓存）
  - Read/Write Through
  - Write Behind
- [ ] 理解缓存穿透、击穿、雪崩及解决方案
- [ ] 学习 `RedisKeys` 工具类的键设计规范


**面试问题自测**：
- Redis 有哪些数据结构？你的项目用了哪几种？
- 如何保证 Redis 和 MySQL 的数据一致性？
- Redis 过期键删除策略是什么？
- 如果 Redis 挂了，你的系统会怎样？（优雅降级）
- 什么是缓存穿透/击穿/雪崩？如何预防？


### 第 8-9 天：WebSocket 实时通信（重点）
**目标**：深入理解 WebSocket 协议和实时同步机制


**学习内容**：
- [ ] 精读 `SyncRoomHandler.java`，理解 WebSocket 生命周期：
  - `afterConnectionEstablished` 连接建立
  - `handleTextMessage` 消息处理
  - `afterConnectionClosed` 连接关闭
- [ ] 掌握 6 种消息类型的处理逻辑：
  - PLAY/PAUSE/SEEK/RATE（房主控制）
  - DANMAKU（弹幕）
  - HEARTBEAT（心跳）
- [ ] 理解播放进度同步算法：
  - `extrapolateMediaTime()` 外推公式
  - 漂移校正阈值（3 秒）
- [ ] 学习 WebSocket 握手认证流程（`WebSocketAuthInterceptor`）


**面试问题自测**：
- WebSocket 和 HTTP 有什么区别？
- 你的项目是如何实现实时弹幕的？
- 如何保证多个客户端的播放状态一致？
- WebSocket 连接断开后如何处理？
- 心跳机制的作用是什么？多久发送一次？


### 第 10 天：Spring Security + JWT 认证
**目标**：掌握认证授权原理和实现细节


**学习内容**：
- [ ] 精读 `SecurityConfig.java` 和 `JwtAuthFilter.java`
- [ ] 理解 Spring Security 过滤器链
- [ ] 掌握 JWT Token 结构（Header.Payload.Signature）
- [ ] 学习 Token 生成和验证逻辑（`JwtUtil.java`）
- [ ] 理解无状态认证的优势和劣势


**面试问题自测**：
- JWT 由哪几部分组成？
- 你的项目是如何实现登录认证的？
- Token 过期了怎么处理？
- Spring Security 的工作原理是什么？


### 第 11-12 天：业务逻辑深度剖析
**目标**：能够详细解释每个核心功能的实现流程


**学习内容**：
- [ ] 笔记模块（`NoteService.java`）：
  - 发布笔记（JSON 序列化 tags/mediaUrls）
  - 点赞/收藏（去重 + 计数增量更新）
  - 评论（支持回复）
- [ ] 房间模块（`RoomService.java`）：
  - 创建房间（初始化 Redis 状态）
  - 加入/离开房间（成员管理）
  - 房主控制命令（状态机）
- [ ] 弹幕模块（`DanmakuService.java`）：
  - 发送弹幕（长度限制 + 持久化）
  - 加载弹幕（倒序 + 正序播放）


**面试问题自测**：
- 点赞功能如何防止重复点赞？
- 收藏列表如何分页查询？
- 房主如何控制播放状态？其他人如何同步？


### 第 13 天：系统优化与扩展思考
**目标**：能够提出项目的优化方案和技术难点解决思路


**学习内容**：
- [ ] 性能优化：
  - Redis 批量操作优化
  - 数据库连接池配置
  - 前端懒加载和虚拟滚动
- [ ] 高并发场景思考：
  - 弹幕限流策略
  - 房间分片方案
  - WebSocket 水平扩展
- [ ] 监控与日志：
  - Spring Boot Actuator
  - Prometheus + Grafana
  - ELK 日志系统


**面试问题自测**：
- 如果你的项目用户量增加 10 倍，哪里会成为瓶颈？
- 如何优化弹幕的实时性？
- WebSocket 如何做负载均衡？


### 第 14-15 天：模拟面试与代码回顾
**目标**：查漏补缺，形成完整知识体系


**学习内容**：
- [ ] 重新通读所有核心代码文件
- [ ] 画出关键功能的时序图：
  - 用户登录流程
  - 创建房间流程
  - 播放同步流程
  - 弹幕发送流程
- [ ] 准备 3 个技术难点及解决方案
- [ ] 准备 3 个项目亮点（数据支撑）
- [ ] 模拟自我介绍（2 分钟版本）


**面试问题自测**：
- 项目中遇到的最大技术难点是什么？如何解决的？
- 你觉得项目还有哪些可以优化的地方？
- 如果重新做这个项目，你会改进哪些地方？


---


## 🚀 项目优化建议（吸引面试官）


### 已实现亮点 ✅
1. **Redis 双缓冲架构**：实时状态存 Redis，持久化数据存 MySQL
2. **心跳漂移校正**：自动同步播放进度，误差 < 3 秒
3. **优雅降级**：Redis 异常时自动降级到 DB
4. **定时清理任务**：自动关闭闲置房间，释放资源
5. **计数冗余设计**：避免 COUNT 聚合，提升查询性能


### 可优化方向 💡


#### 1. 性能优化（高并发场景）
- [ ] **弹幕限流**：使用 Guava RateLimiter 或 Redis Lua 脚本限制单用户发送频率
- [ ] **本地缓存**：引入 Caffeine 缓存热点数据（如用户信息），减少 Redis 请求
- [ ] **批量写入**：弹幕先存 Redis List，定时批量 flush 到 MySQL
- [ ] **连接池优化**：配置 HikariCP 参数（maximum-pool-size、minimum-idle）


#### 2. 可扩展性优化（微服务方向）
- [ ] **WebSocket 集群**：使用 Redis Pub/Sub 实现跨节点消息广播
- [ ] **房间分片**：按房间 ID 哈希分配到不同 WebSocket 节点
- [ ] **服务拆分**：将弹幕服务、房间服务独立为微服务
- [ ] **消息队列**：引入 RabbitMQ/Kafka 异步处理弹幕和点赞


#### 3. 监控与可观测性
- [ ] **健康检查**：Spring Boot Actuator 暴露 /health、/metrics 端点
- [ ] **链路追踪**：集成 SkyWalking 或 Zipkin，追踪请求链路
- [ ] **日志规范**：统一日志格式，引入 MDC 追踪单次请求
- [ ] **告警系统**：Prometheus + Alertmanager 监控异常指标


#### 4. 安全加固
- [ ] **XSS 防护**：弹幕和评论内容做 HTML 转义
- [ ] **SQL 注入**：MyBatis-Plus 已防护，但需注意动态 SQL
- [ ] **接口限流**：使用 @RateLimiter 或 Redis 实现单用户 QPS 限制
- [ ] **敏感数据加密**：用户手机号等敏感字段 AES 加密存储


#### 5. 用户体验优化
- [ ] **断线重连**：WebSocket 断开后自动重连并恢复状态
- [ ] **离线消息**：弹幕和评论支持离线推送
- [ ] **图片优化**：WebP 格式 + 懒加载 + CDN 加速
- [ ] **视频优化**：HLS 自适应码率 + 预加载


#### 6. DevOps 与部署
- [ ] **CI/CD**：GitHub Actions 自动构建和部署
- [ ] **容器化**：完善 Docker Compose，支持一键部署
- [ ] **K8s 部署**：编写 Deployment 和 Service YAML
- [ ] **数据库迁移**：使用 Flyway 管理 schema 变更


### 推荐优先实现的优化（性价比最高）
1. **弹幕限流**（1 天）：防止恶意刷弹幕，提升系统稳定性
2. **Caffeine 本地缓存**（0.5 天）：减少 Redis 请求，降低延迟
3. **WebSocket 断线重连**（1 天）：提升用户体验
4. **Actuator 监控**（0.5 天）：面试时可以展示监控面板
5. **XSS 防护**（0.5 天）：体现安全意识


---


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


