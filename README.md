<div align="center">
  <h1>Music Online</h1>
  <p>一个从零编写的在线音乐平台：Vue 3 用户端 + Spring Boot 后端 + 管理后台</p>
  <p>
    <a href="https://github.com/minus-one-bit/music-online/actions/workflows/ci.yml">
      <img src="https://github.com/minus-one-bit/music-online/actions/workflows/ci.yml/badge.svg" alt="CI">
    </a>
    <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&labelColor=555" alt="Java 21">
    <img src="https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&labelColor=555" alt="Spring Boot">
    <img src="https://img.shields.io/badge/Vue-3-41B883?logo=vue.js&labelColor=34495E" alt="Vue 3">
    <img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT">
  </p>
</div>

---

## 项目简介

Music Online 是一个**原创**的前后端分离在线音乐平台，包含：

- **用户端**：浏览/搜索曲库、在线播放、创建歌单、收藏歌曲与歌单、查看播放历史
- **评论与推荐**：歌曲评论；根据收藏/播放风格推荐同风格热门曲目，冷启动回退全站热门
- **AI 音乐助手**：Spring AI + 通义千问，基于站内曲库回答推荐与平台使用问题（可选）
- **可选在线曲库**：配置 Jamendo API 后，可在搜索页检索并试听 CC 授权音乐（音频不落库）
- **存储**：本地磁盘或 MinIO 对象存储，通过 `StorageService` 抽象切换
- **管理后台**：曲库 CRUD、音频/封面上传、用户启用/禁用、数据概览
- **后端 API**：Spring Security 6 + JWT 无状态认证、MyBatis-Plus、Flyway、Redis 缓存

项目的业务代码、数据库设计与前端页面均为独立编写，**不包含其他音乐平台项目的代码**；构建工具与开源依赖遵循各自许可证。仓库内的 12 首示例音频由脚本合成，封面由脚本生成 SVG，均无版权问题。

## 界面预览

界面采用「黑金杂志风」：近黑底、暖金细线、衬线大标题与大量留白；左侧边栏 + 底部全宽播放器，窄屏自动折叠为抽屉。

<p align="center">
  <img src="docs/screenshots/home.png" width="49%" alt="首页">
  <img src="docs/screenshots/player.png" width="49%" alt="播放与队列">
</p>
<p align="center">
  <img src="docs/screenshots/search.png" width="49%" alt="搜索">
  <img src="docs/screenshots/library.png" width="49%" alt="我的音乐库">
</p>
<p align="center">
  <img src="docs/screenshots/search-jamendo.png" width="49%" alt="Jamendo 在线曲库">
  <img src="docs/screenshots/player-jamendo.png" width="49%" alt="在线曲目播放">
</p>
<p align="center">
  <img src="docs/screenshots/playlist-detail.png" width="49%" alt="歌单详情">
  <img src="docs/screenshots/album.png" width="49%" alt="专辑详情">
</p>
<p align="center">
  <img src="docs/screenshots/login.png" width="49%" alt="登录">
  <img src="docs/screenshots/admin.png" width="49%" alt="管理后台">
</p>
<p align="center">
  <img src="docs/screenshots/recommendations.png" width="49%" alt="为你推荐">
  <img src="docs/screenshots/comments.png" width="49%" alt="歌曲评论">
</p>
<p align="center">
  <img src="docs/screenshots/assistant.png" width="72%" alt="AI 音乐助手">
</p>
<p align="center">
  <img src="docs/screenshots/mobile-home.png" width="24%" alt="移动端首页">
  <img src="docs/screenshots/mobile-menu.png" width="24%" alt="移动端导航">
</p>

## 功能特性

### 用户端

- 邮箱注册 / 登录，JWT 认证，BCrypt 密码存储
- 曲库分页、关键词搜索、风格筛选、热门/最新排序
- 全局播放条：播放/暂停、上一首/下一首、进度拖动、音量记忆、播放队列
- 随机播放、列表循环 / 单曲循环、键盘快捷键（空格、←/→、N/P、M）与 Media Session
- 我的音乐库：收藏歌曲、播放历史、我的歌单集中管理
- 可选 Jamendo 在线曲库：按关键词检索、在线试听、显示 CC 许可与作者、跳转原曲页面
- 歌曲评论：发布 / 删除（仅本人或管理员），最多保留最近 100 条
- 个性化推荐：按收藏与播放历史统计曲风偏好，推荐同风格热门曲目
- AI 音乐助手：基于热门曲库上下文回答推荐与平台使用问题；未配置 key 时给出提示
- 歌单：创建、编辑、删除、公开/私密、加歌/移歌/排序
- 收藏：歌曲与歌单，唯一约束防重复
- 播放历史：按最近播放去重展示
- 个人资料与修改密码

### 管理后台

- 数据概览：用户/歌手/专辑/歌曲/歌单数量
- 歌曲新增、编辑、删除，音频与封面上传（本地磁盘或 MinIO）
- 用户列表与启用/禁用
- 上传类型白名单、大小限制、UUID 重命名

### 界面与交互

- 黑金杂志风设计系统：CSS design tokens 统一颜色、字号、间距与动效
- 中文标题使用宋体系（STZhongsong / Songti SC / SimSun），拉丁标题与数字使用 Cormorant Garamond
- Lucide 线性图标替代 emoji；页面切换、骨架屏、空态、Toast、确认弹窗均为自研组件
- 响应式布局：≤1024px 侧边栏折叠为抽屉，≤680px 播放器与曲目列表精简适配
- 支持 `prefers-reduced-motion`、键盘焦点样式与 `aria-*` 标注

## 外部曲库（Jamendo，可选）

搜索页的「Jamendo 在线曲库」标签可以检索并试听 CC 授权音乐；未配置时页面会提示未启用，不影响本地曲库。

1. 在 <https://devportal.jamendo.com> 注册并创建应用，获取 `client_id`
2. 启动后端时设置环境变量：

```bash
cd backend
JAMENDO_CLIENT_ID=你的client_id ./mvnw spring-boot:run
```

可选变量：`JAMENDO_API_BASE`（默认 `https://api.jamendo.com/v3.0`）、`JAMENDO_LIMIT`（默认 20）、`JAMENDO_TIMEOUT`（默认 5 秒）。

实现要点：

- 后端代理 Jamendo 请求，`client_id` 不会暴露给浏览器；5 秒超时，失败统一返回 502
- 搜索结果缓存 10 分钟（Redis 优先，Redis 不可用时退到进程内缓存），减少 API 配额消耗
- 音频与封面始终由 Jamendo 提供，不下载、不重新分发；界面保留作者、CC 许可与原始链接
- 外部曲目不能加入本地收藏/歌单，避免第三方字符串 ID 混入本地数据模型

> Jamendo 曲目是独立音乐人的 CC 授权作品，请遵守具体许可条款（署名、非商业、禁止演绎等）。
>
> 仓库不包含任何 Jamendo `client_id`；README 中的在线曲库截图来自真实 Jamendo 搜索，运行时通过 `JAMENDO_CLIENT_ID` 环境变量注入。

## 对象存储（MinIO）

默认 `STORAGE_TYPE=local` 写本地磁盘。切换 MinIO：

```bash
cd backend
STORAGE_TYPE=minio \
MINIO_ENDPOINT=http://127.0.0.1:9000 \
MINIO_ACCESS_KEY=minioadmin \
MINIO_SECRET_KEY=minioadmin \
MINIO_BUCKET=music-online \
MINIO_PUBLIC_URL=http://127.0.0.1:9000 \
./mvnw spring-boot:run
```

- 首次上传自动创建桶并设置 `s3:GetObject` 公开读策略，返回可直连的对象 URL
- `MinioStorageService` 与 `LocalStorageService` 通过 `@ConditionalOnProperty` 互斥
- Docker Compose 已包含 MinIO（9000 API / 9001 Console）

## AI 音乐助手（Spring AI + DashScope）

- 启动后端时配置：

```bash
DASHSCOPE_API_KEY=你的key \
DASHSCOPE_MODEL=qwen-plus \
./mvnw spring-boot:run
```

- 默认走 DashScope 的 OpenAI 兼容模式（`https://dashscope.aliyuncs.com/compatible-mode`），可用 `DASHSCOPE_BASE_URL` 覆盖
- 后端通过 Spring AI `ChatModel` 把站内热门曲目与平台功能作为 system prompt 上下文；不保存对话
- 未配置 key 时 `/api/assistant/status` 返回 `configured=false`，前端抽屉显示提示，不影响其他功能
- README 中的 AI 截图由真实千问 `qwen-plus` 生成；仓库与配置文件中不包含任何 DashScope key，运行时通过 `DASHSCOPE_API_KEY` 环境变量注入

## 评论与推荐实现

- 评论：`GET/POST /api/tracks/{id}/comments`、`DELETE /api/comments/{id}`；最多返回最近 100 条，删除时校验本人或 `ADMIN`
- 推荐：`GET /api/recommendations?limit=8`；登录用户按收藏/最近播放的曲风统计 Top3，取同风格高播放量歌曲并排除已收藏/已播放；冷启动回退热门

## 技术栈

| 层 | 选型 |
| --- | --- |
| 前端 | Vue 3、TypeScript、Vite、Pinia、Vue Router、Axios、Lucide Icons、Cormorant Garamond、手写 CSS 设计系统 |
| 后端 | Spring Boot 3.5、Java 21、Spring Security 6、Spring Validation |
| 认证 | JWT（HS256）+ BCrypt + Redis Token 黑名单（不可用时本地降级） |
| 数据层 | MyBatis-Plus 3.5、MySQL 8、Flyway、HikariCP |
| 缓存 | Redis（详情缓存 / 热门榜 cache-aside，故障自动降级） |
| 存储 | 本地磁盘 / MinIO 8.5，`StorageService` 按 `STORAGE_TYPE` 切换 |
| 外部曲库 | Jamendo API v3（可选）、RestClient、超时降级、Redis / 进程内缓存 |
| AI | Spring AI 1.1（OpenAI 兼容模式）+ DashScope / 通义千问（可选） |
| 文档 | springdoc-openapi / Swagger UI |
| 测试 | JUnit 5、Mockito、AssertJ |
| 部署 | Docker Compose、Nginx、GitHub Actions |

## 架构

```mermaid
flowchart LR
    Browser[Vue 3 SPA] -->|HTTPS / JWT| API[Spring Boot API]
    API --> MySQL[(MySQL 8<br/>Flyway 迁移)]
    API --> Redis[(Redis<br/>缓存 + 黑名单)]
    API --> MinIO[(MinIO<br/>音频 / 封面)]
    API --> AI[Spring AI<br/>DashScope]
    API --> Jamendo[Jamendo API<br/>在线曲库]
    Admin[管理后台页面] --> API
```

### 认证流程

1. `POST /api/auth/login` 由 Spring Security 的 `AuthenticationManager` 校验 BCrypt 密码；
2. 成功后签发 HS256 JWT，包含 `sub=userId`、`role`、`jti` 与过期时间；
3. 前端在 `Authorization: Bearer <token>` 中携带；
4. `JwtAuthenticationFilter` 解析并构造 `Authentication`，路径权限由 `SecurityFilterChain` 控制；
5. 登出时把 `jti` 写入 Redis 黑名单直到 token 过期；Redis 不可用时退化为进程内缓存。

## 数据库设计

| 表 | 说明 |
| --- | --- |
| `app_user` | 用户，唯一 `username` / `email`，`role` = USER / ADMIN |
| `artist` | 歌手 |
| `album` | 专辑，归属歌手 |
| `track` | 歌曲，含音频路径、封面、播放次数 |
| `playlist` | 歌单，归属用户，PUBLIC / PRIVATE |
| `playlist_track` | 歌单-歌曲关联，唯一 `(playlist_id, track_id)`，`position` 排序 |
| `favorite` | 多态收藏，唯一 `(user_id, target_type, target_id)` |
| `play_history` | 播放历史，按用户与时间建索引 |
| `track_comment` | 歌曲评论，作者/管理员可删除，随歌曲或用户级联清理 |

迁移脚本位于 `backend/src/main/resources/db/migration/`：

- `V1__init.sql`：建表
- `V2__seed_catalog.sql`：6 位歌手、6 张专辑、12 首歌曲
- `V3__track_comment.sql`：歌曲评论表
- 用户、歌单、收藏由 `DataInitializer` 在首次启动时创建（BCrypt 加密）

## 快速开始

### 方式一：Docker Compose（推荐）

```bash
docker compose up --build
```

启动后：

- 前端：<http://localhost:3000>
- 后端 API：<http://localhost:8080>
- Swagger UI：<http://localhost:8080/swagger-ui.html>
- MinIO Console：<http://localhost:9001>（默认 `minioadmin / minioadmin`）

### 方式二：本地开发

**环境要求**：JDK 17+、Node.js 18+、pnpm 9+、MySQL 8、Redis（可选）

1. 创建数据库：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS music_online DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
```

2. 启动后端（Flyway 会自动建表并导入曲库）：

```bash
cd backend
DB_USERNAME=root DB_PASSWORD=你的密码 ./mvnw spring-boot:run
```

可选环境变量：`REDIS_HOST`、`REDIS_PORT`、`JWT_SECRET`（至少 32 字节）、`STORAGE_ROOT`、`CORS_ORIGINS`、`JAMENDO_CLIENT_ID`（启用在线曲库）、`STORAGE_TYPE/MINIO_*`（切换 MinIO）、`DASHSCOPE_API_KEY`（启用 AI 助手）。

3. 启动前端：

```bash
cd frontend
pnpm install
pnpm dev
```

前端地址：<http://localhost:5173>（Vite 已配置 `/api` 与 `/media` 代理）。

### 演示账号

| 角色 | 邮箱 | 密码 |
| --- | --- | --- |
| 管理员 | `admin@music.local` | `Admin123!` |
| 普通用户 | `demo@music.local` | `Demo123!` |

> 种子账号仅在 `APP_SEED_ENABLED=true`（默认）且账号不存在时创建；生产部署请关闭种子并修改密码。

## 测试与 CI

```bash
cd backend
./mvnw -B test
```

当前包含 37 个单元测试，覆盖：

- JWT 生成/解析、篡改拒绝、弱密钥拒绝
- 注册 BCrypt 写入、重复用户名、登录签发 token
- 歌单私密可见性、越权操作、重复加歌、移除不存在歌曲
- 收藏类型校验、唯一键冲突转换、取消不存在收藏
- 本地磁盘 / MinIO 存储的类型、大小、URL 与桶策略
- Jamendo 响应解析、CC 许可提取、错误映射、缓存命中与未配置降级
- 评论发布/删除权限与作者信息
- 推荐：未登录/冷启动回退、按收藏风格推荐
- AI 助手：已配置调用模型、未配置返回提示

GitHub Actions（`.github/workflows/ci.yml`）在 push / PR 时执行：

1. 后端 `./mvnw -B test`（JDK 21）
2. 前端 `pnpm install --frozen-lockfile`、`pnpm type-check`、`pnpm build`（Node 20）

## 目录结构

```
music-online/
├── backend/
│   ├── src/main/java/com/musiconline/
│   │   ├── auth/          # 注册、登录、JWT 签发
│   │   ├── security/      # Security 过滤链、JWT、黑名单
│   │   ├── user/          # 用户实体与资料
│   │   ├── catalog/       # 歌手、专辑、歌曲
│   │   ├── playlist/      # 歌单与排序
│   │   ├── favorite/      # 多态收藏
│   │   ├── history/       # 播放历史
│   │   ├── comment/       # 歌曲评论
│   │   ├── recommendation/# 轻量推荐
│   │   ├── assistant/     # Spring AI 音乐助手
│   │   ├── storage/       # 本地 / MinIO 存储抽象
│   │   ├── admin/         # 后台接口
│   │   ├── external/      # Jamendo 客户端、缓存与代理接口
│   │   └── common/        # 统一响应、异常、缓存
│   ├── src/main/resources/
│   │   ├── db/migration/  # Flyway 脚本
│   │   ├── mapper/        # MyBatis XML
│   │   └── seed/          # 合成音频与 SVG 封面
│   └── src/test/          # 单元测试
├── frontend/
│   └── src/{api,stores,router,views,components,layouts}
├── scripts/generate_seed_media.py
├── docker-compose.yml
└── .github/workflows/ci.yml
```

## 设计取舍

- **Spring Security 而非自定义拦截器**：认证、路径权限、401/403 响应都由框架统一处理，边界更清晰。
- **Flyway 管理 schema**：数据库变更可版本化、可回放，避免手工导 SQL。
- **缓存故障降级**：`CacheService` 捕获 Redis 异常并回源数据库；Redis 未启动时应用仍可完整使用。
- **多态收藏 + 唯一索引**：`favorite(user_id, target_type, target_id)` 同时覆盖歌曲与歌单，数据库层防并发重复。
- **存储抽象 + 条件装配**：`StorageService` 接口，本地与 MinIO 实现按 `STORAGE_TYPE` 互斥加载，业务层无感知。
- **外部曲库只做代理**：Jamendo 音频不落库、不重新分发；Redis/进程内双层缓存 + 超时降级，避免配额与网络问题拖垮主流程。
- **推荐不引入模型**：用收藏/历史的曲风频次 + 播放量排序，冷启动回退热门，结果可解释、成本低。
- **AI 可选且不阻塞**：Spring AI 只在配置 key 后启用；未配置时接口返回明确提示，不影响曲库、评论、推荐等主流程。
- **合成示例媒体**：不引入第三方版权音频，仓库克隆后即可播放。

## Roadmap

- [x] 歌曲评论（评论点赞暂未实现）
- [x] 基于收藏与播放历史的简单推荐
- [x] MinIO 存储实现（`StorageService` 可继续扩展 S3）
- [x] Spring AI 音乐助手（DashScope 兼容模式）
- [ ] 刷新 token 与多端登录管理
- [ ] 接口限流与审计日志

## License

[MIT](./LICENSE)
