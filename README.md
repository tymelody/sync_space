# SyncSpace (同频) - 快速部署指南

## 系统要求
- Docker 24.x
- Docker Compose 2.x
- 最低配置: 4核CPU, 8GB RAM

## 快速启动

### 方式一: 使用 Docker Compose (推荐)

```bash
# 进入 docker 目录
cd docker

# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

### 方式二: 本地开发模式

**后端:**
```bash
cd backend
# 确保 MySQL 和 Redis 已启动
mvn spring-boot:run
```

**前端:**
```bash
cd frontend
npm install
npm run dev
```

## 访问地址

- 前端页面: http://localhost:3000
- 后端API: http://localhost:8080
- 数据库: localhost:3306 (root/root123456)
- Redis: localhost:6379

## 演示账号

- 用户名: demo
- 密码: 123456

## 主要功能

1. **首页/发现** - 浏览推荐笔记
2. **笔记详情** - 查看、点赞、评论笔记
3. **发布中心** - 发布图文/视频笔记
4. **同步影院** - 创建/加入同步观影房间
5. **个人中心** - 管理个人资料、笔记、收藏

## 注意事项

1. 首次启动会自动创建数据库表
2. 建议在生产环境修改默认密码
3. 视频播放需要有效的媒体URL
