# 🏠 学生宿舍管理系统

> **智慧校园宿舍资源数字化管理平台** — 让高校后勤管理从繁琐走向高效

面向高校后勤管理部门的一站式宿舍管理解决方案，覆盖宿舍楼、房间、学生、住宿全生命周期管理，实现入住/退宿业务数字化闭环。

---

## 🛠 技术栈

- **Frontend**: HTML5 + CSS3 + JavaScript（原生，无框架依赖）
- **Backend**: Java 17 + Spring Boot 3.2 + MyBatis-Plus 3.5
- **Database**: MySQL 8.0
- **Auth**: JWT (JSON Web Token) + BCrypt 密码加密
- **Infra**: Nginx + Maven + MariaDB/MySQL

---

## 🏗️ 系统架构

```mermaid
graph LR
    User[用户浏览器] -->|HTTP :3000| Nginx[Nginx 前端服务]
    Nginx -->|静态资源| HTML[HTML/CSS/JS]
    Nginx -->|/api/ 代理| Backend[Spring Boot :8000]
    Backend -->|JDBC| DB[(MySQL :3306)]
    Backend -->|JWT| Auth[认证鉴权]
```

### 核心模块

| 模块 | 职责 |
|:-----|:-----|
| **认证模块** | 用户登录/注册、JWT令牌签发、密码修改、个人信息管理 |
| **宿舍楼管理** | 楼栋信息CRUD，关联数据保护（有房间时禁止删除） |
| **房间管理** | 房间信息CRUD，按楼栋筛选，入住状态自动追踪 |
| **学生管理** | 学生档案CRUD，学号唯一性校验，手机号/邮箱格式验证 |
| **住宿管理** | 入住办理、退宿办理，房间容量自动更新，业务规则校验 |

---

## 💾 数据库设计

```mermaid
erDiagram
    sys_user {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR password
        VARCHAR real_name
        VARCHAR role
        TINYINT status
    }
    building {
        BIGINT id PK
        VARCHAR name
        INT total_floors
        VARCHAR description
    }
    room {
        BIGINT id PK
        BIGINT building_id FK
        VARCHAR room_number
        INT floor
        INT capacity
        INT current_count
        TINYINT status
    }
    student {
        BIGINT id PK
        VARCHAR student_no UK
        VARCHAR name
        VARCHAR gender
        VARCHAR major
        VARCHAR class_name
    }
    accommodation {
        BIGINT id PK
        BIGINT student_id FK
        BIGINT room_id FK
        DATE check_in_date
        DATE check_out_date
        TINYINT status
    }

    building ||--o{ room : "包含"
    room ||--o{ accommodation : "分配"
    student ||--o{ accommodation : "入住"
```

**数据库配置**

| 参数 | 值 |
|:-----|:---|
| Type | MySQL 8.0 |
| Host | 127.0.0.1 |
| Port | 3306 |
| Database | dormitory |
| Charset | utf8mb4 |

---

## 🚀 启动指南 (How to Run)

### 本地开发

1. 准备 Java 17、Maven、MySQL 8.0 或 MariaDB，并执行 `db/init.sql`
2. 按需调整 `backend/src/main/resources/application.yml` 的数据库连接
3. 启动后端：
   ```bash
   mvn -f backend/pom.xml spring-boot:run
   ```
4. 用 Nginx 指向 `frontend/` 静态目录，或直接打开 `frontend/index.html` 做页面调试

### 交付环境

项目交付包外层提供单个 Dockerfile。构建时从同级 `repo/` 复制源码到容器 `/app`，启动后会在一个容器中拉起 MariaDB、Spring Boot 后端和 Nginx 前端。

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|:-----|:-----|
| **前端页面** | http://localhost:3000 |
| **后端 API** | http://localhost:8000 |
| **数据库** | localhost:3306 |

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|:-----|:-------|:-----|
| 管理员 | admin | 123456 |

---

## 📷 功能介绍

### 1. 登录/注册
- 现代化登录页面，支持密码显隐切换
- 用户注册（新用户默认普通用户角色）
- JWT Token 认证，未登录自动跳转登录页

### 2. 首页概览
- 统计卡片展示：宿舍楼数、房间数、学生数、在住人数
- 功能模块快速导航

### 3. 宿舍楼管理
- 楼栋信息新增、编辑、删除
- 关联保护：有房间的楼栋禁止删除
- 按名称搜索、分页浏览

### 4. 房间管理
- 房间信息新增、编辑、删除
- 按楼栋筛选、按房间号搜索
- 状态管理：可用 / 已满 / 维修中
- 入住人数自动追踪

### 5. 学生管理
- 学生档案新增、编辑、删除
- 学号唯一性校验
- 手机号、邮箱格式验证
- 按学号/姓名/专业搜索

### 6. 住宿管理
- 入住办理：选择学生 → 选择楼栋 → 选择可用房间
- 退宿办理：一键退宿，自动更新房间入住人数
- 业务校验：重复入住检测、房间满员检测
- 按状态筛选、按学号/姓名搜索

### 7. 个人中心
- 查看/修改个人信息（姓名、邮箱、手机号）
- 修改密码（旧密码验证）
- 数据一致性：修改后顶部栏同步更新

---

## 📁 项目结构

```
repo/
├── README.md                          # 项目文档
├── db/
│   └── init.sql                       # 数据库初始化 (建表+种子数据)
├── backend/
│   ├── settings.xml                   # Maven 阿里云镜像配置
│   ├── pom.xml                        # Maven 依赖管理
│   └── src/main/
│       ├── java/com/dormitory/
│       │   ├── DormitoryApplication.java    # Spring Boot 启动类
│       │   ├── common/Result.java           # 统一响应封装
│       │   ├── config/                      # 安全配置、MyBatis配置、全局异常处理
│       │   ├── controller/                  # 5个 RESTful 控制器
│       │   ├── dto/                         # 数据传输对象
│       │   ├── entity/                      # 5个数据实体
│       │   ├── filter/JwtAuthFilter.java    # JWT 认证过滤器
│       │   ├── init/DataInitializer.java    # 启动时密码初始化
│       │   ├── mapper/                      # 5个 MyBatis Mapper
│       │   ├── service/                     # 5个 Service 接口
│       │   ├── service/impl/                # 5个 Service 实现
│       │   └── util/JwtUtil.java            # JWT 工具类
│       └── resources/
│           └── application.yml              # 应用配置
└── frontend/
    ├── nginx.conf                     # Nginx 配置 (API反向代理)
    ├── index.html                     # 登录页
    ├── dashboard.html                 # 管理后台主页
    ├── css/style.css                  # 全局样式
    └── js/
        ├── api.js                     # API 客户端 + 错误处理
        ├── app.js                     # 路由 + 用户信息 + 通用逻辑
        ├── buildings.js               # 宿舍楼管理模块
        ├── rooms.js                   # 房间管理模块
        ├── students.js                # 学生管理模块
        └── accommodations.js          # 住宿管理模块
```

---

## 🔑 关键实现路径

```
1. 数据库设计 (5张核心表 + 外键约束)
   → 2. Spring Boot 后端搭建 (分层架构 + MyBatis-Plus ORM)
         → 3. RESTful API 设计 (5组接口 + JWT认证)
         → 4. 前端管理界面 (原生HTML/CSS/JS SPA)
            → 5. Nginx 反向代理与静态资源托管
```

---

## 🔧 专业工程实践

### 1. 日志系统
- 使用 SLF4J + Logback 标准日志框架
- 按模块分级输出（INFO/DEBUG/WARN/ERROR）
- 结构化日志格式，包含时间戳、线程、级别、类名

### 2. 错误处理
- `GlobalExceptionHandler` 全局异常捕获
- 统一响应格式 `{code, message, data}`
- 外键约束冲突友好提示（如"该宿舍楼下有房间，无法删除"）
- 前端 Toast 去重机制（2秒内相同消息不重复显示）

### 3. 数据校验
- 后端：Jakarta Validation 注解校验（@NotBlank, @Min, @Size）
- 前端：邮箱/手机号格式校验（空值可提交，填写需合规）
- 业务校验：学号唯一性、房间容量、重复入住检测

### 4. 接口设计
- RESTful 风格，语义化 URL
- 分页查询统一参数（page, size, keyword）
- 关联数据删除前置检查

### 5. 生产级特性清单

| 维度 | 状态 | 说明 |
|:-----|:-----|:-----|
| 单容器交付 | ✅ | 外层 Dockerfile 负责构建与启动 |
| 数据初始化 | ✅ | `db/init.sql` 初始化 MySQL/MariaDB 数据 |
| 认证鉴权 | ✅ | JWT + BCrypt |
| 中文支持 | ✅ | utf8mb4 全链路配置 |
| 响应式布局 | ✅ | 适配 PC 与移动端 |
| 统一错误处理 | ✅ | 前后端分层拦截 |
| 数据种子 | ✅ | 初始化脚本自动填充演示数据 |
| ORM | ✅ | MyBatis-Plus，禁止拼接原始SQL |
| 模块化架构 | ✅ | Controller / Service / Mapper 分层 |
| 输入校验 | ✅ | 前后端双重校验 |

---

## 🔧 运行配置说明

### Maven 加速
后端使用阿里云 Maven 镜像加速依赖下载（`settings.xml`）

### Nginx 反向代理
前端 Nginx 配置 `/api/` 路径代理到 `127.0.0.1:8000`，避免跨域问题
