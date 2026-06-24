# DB Browser 项目结构说明

## 整体架构

```
E:\projects\dbBrower/
├── dbBrowser-backend/          # Spring Boot REST API 后端
├── dbBrowser-frontend/         # React + Vite 前端 SPA
├── drivers/                    # 上传的 JDBC 驱动 JAR 文件存放目录
├── uploads/                    # Excel 导入等文件上传目录
├── data/                       # H2 嵌入式数据库文件
├── README.md                   # 项目说明文档
└── PROJECT_STRUCTURE.md        # 本文档
```

---

## 后端模块（Spring Boot）

### 技术要点

| 项目 | 说明 |
|---|---|
| JDK | 1.8.0_202 |
| Spring Boot | 2.7.18 |
| Web 服务器 | Undertow（替换了默认的 Tomcat） |
| ORM | Spring Data JPA + Hibernate |
| 认证 | Spring Security + JWT (jjwt 0.11.5) |
| 数据库 | H2 嵌入式文件数据库（`./data/dbbrowser`） |
| 内置驱动 | MySQL 8.0.33, PostgreSQL 42.6.0 |
| Excel | Apache POI 5.2.5 (SXSSF 流式处理) |
| 编译目标 | Java 8 |

### 包结构

```
src/main/java/com/dbbrowser/
├── DbBrowserApplication.java       # 应用入口 @SpringBootApplication
│
├── config/                          # Spring 配置
│   ├── AesConfig.java               # AES 密钥配置，创建 AesUtil Bean
│   ├── AuthConfig.java              # 认证配置：DaoAuthenticationProvider + AuthenticationManager
│   ├── SecurityConfig.java          # Spring Security 过滤链：CSRF 禁用、无状态会话、JWT 过滤器
│   ├── UndertowConfig.java          # Undertow 服务器配置：最大请求体 100MB，最大请求头 64KB
│   └── WebMvcConfig.java            # Web MVC 配置（预留）
│
├── controller/                      # REST API 控制器
│   ├── AuthController.java          # POST /api/auth/login - 登录获取 JWT
│   ├── ConnectionController.java    # CRUD /api/connections + 测试连接 + 注册驱动
│   ├── ExcelController.java         # POST /api/excel/import, GET /api/excel/export
│   ├── JdbcDriverController.java    # POST /api/drivers/upload, GET /api/drivers/list
│   ├── MetadataController.java      # 数据库元数据浏览（表结构、列、键）
│   └── QueryController.java         # SQL 查询执行 + 历史记录
│
├── dto/
│   ├── request/                     # 请求 DTO
│   │   ├── ConnectionRequest.java   # 连接创建/更新请求
│   │   ├── DriverUploadRequest.java # 驱动上传元数据
│   │   ├── LoginRequest.java        # 登录请求
│   │   ├── QueryRequest.java        # SQL 查询请求
│   │   ├── CrudRequest.java         # 通用 CRUD 请求
│   │   └── ExcelImportRequest.java  # Excel 导入请求
│   └── response/                    # 响应 DTO
│       ├── ApiResponse.java         # 通用 API 响应包装（code + message + data）
│       ├── LoginResponse.java       # 登录响应（token + 用户名 + 过期时间）
│       ├── ConnectionResponse.java  # 连接信息响应（排除密码）
│       ├── DriverInfoResponse.java  # 已加载驱动信息
│       ├── QueryResultResponse.java # 查询结果（列名 + 行数据 + 行数 + 执行时间）
│       ├── SchemaMetaResponse.java  # 数据库 Schema 结构
│       ├── TableMetaResponse.java   # 表元数据（列、主键、外键）
│       └── ColumnMetaResponse.java  # 列元数据
│
├── entity/                          # JPA 实体
│   ├── ConnectionConfig.java        # 连接配置（表: connection_configs）
│   └── QueryHistory.java            # 查询历史（表: query_history）
│
├── repository/                      # Spring Data JPA 仓库
│   ├── ConnectionConfigRepository.java
│   └── QueryHistoryRepository.java
│
├── service/                         # 业务逻辑层
│   ├── AuthService.java             # 用户认证、JWT 生成
│   ├── JdbcDriverService.java       # 驱动上传管理、连接配置 CRUD、JAR 自动扫描驱动类
│   ├── DataSourceManager.java       # 数据源管理：注册、连接、测试、驱动加载、关闭
│   ├── DynamicJdbcClassLoader.java  # 自定义 URLClassLoader，加载上传的 JAR
│   ├── DriverShim.java              # java.sql.Driver 代理，解决类加载器隔离问题
│   ├── QueryService.java            # SQL 查询/更新执行 + 历史记录
│   ├── MetadataService.java         # 数据库元数据查询（表、列、键）
│   └── ExcelService.java            # Excel 导出（SXSSF 流式）+ 导入
│
├── security/                        # Spring Security + JWT
│   ├── JwtTokenProvider.java        # JWT 令牌生成和验证
│   ├── JwtAuthenticationFilter.java # JWT 请求过滤器
│   ├── CustomUserDetails.java       # UserDetails 实现
│   └── CustomUserDetailsService.java# 从配置文件加载用户凭证
│
├── filter/                          # Servlet 过滤器（AES 加密/解密）
│   ├── AesRequestFilter.java        # 请求解密：拦截非认证请求，解密 AES 加密的请求体
│   ├── AesHttpRequestWrapper.java   # 请求包装器：替换解密后的请求体和 Content-Type
│   ├── AesResponseFilter.java       # 响应加密：拦截 API 响应，加密响应体
│   └── AesResponseWrapper.java      # 响应包装器：缓冲响应体供加密
│
├── exception/                       # 异常处理
│   ├── GlobalExceptionHandler.java  # @RestControllerAdvice 全局异常处理
│   ├── DatabaseException.java       # 数据库操作异常
│   ├── DriverLoadException.java     # 驱动加载异常
│   └── QueryExecutionException.java # 查询执行异常
│
└── util/                            # 工具类
    ├── AesUtil.java                 # AES-CBC 加密/解密（16字节随机 IV，IV 前缀于密文）
    ├── ExcelUtils.java              # Excel 文件类型验证
    └── SqlUtils.java                # SQL 类型分类（SELECT/DML/DDL）
```

### 配置文件

```
src/main/resources/
├── application.yml          # 主配置：端口、数据库、AES密钥、JWT、认证、上传限制
└── static/                  # 前端构建产物（HTML + JS + CSS）
    ├── index.html
    ├── vite.svg
    └── assets/
        ├── index-*.js
        ├── index-*.css
        └── *.js.map
```

---

## 前端模块（React + Vite）

### 技术要点

| 项目 | 说明 |
|---|---|
| React | 18.2 |
| Vite | 5.4.21 |
| UI 框架 | Ant Design 5 |
| 路由 | react-router-dom 6 |
| HTTP 客户端 | axios 1.6 |
| 加密库 | crypto-js 4.2 (AES-CBC) |
| 构建输出 | `dist/`，复制到后端 `static/` |

### 目录结构

```
src/
├── api/                             # API 客户端层
│   ├── axios.js                     # 配置的 Axios 实例
│   │   ├── 请求拦截器: JWT 注入 + 请求体 AES 加密
│   │   └── 响应拦截器: 响应体 AES 解密 + 401 自动跳转登录
│   ├── auth.js                      # 登录 API
│   ├── connection.js                # 连接 CRUD + 测试 API
│   ├── driver.js                    # 驱动上传/列表 API
│   ├── query.js                     # SQL 查询执行 + 历史 API
│   ├── excel.js                     # Excel 导入/导出 API
│   └── metadata.js                  # 数据库元数据 API
│
├── components/
│   └── layout/
│       └── AppLayout.jsx            # 主布局: 侧边栏菜单 + Header + 内容区
│
├── pages/                           # 页面组件
│   ├── Login.jsx                    # 登录页
│   ├── Dashboard.jsx                # 仪表盘: 统计卡片 + 连接列表
│   ├── connections/
│   │   ├── ConnectionList.jsx       # 连接管理: 表格 + 新建/编辑 Modal + 测试/编辑/删除
│   │   └── ConnectionForm.jsx       # 连接表单: 基本信息 + JDBC 配置 + 驱动上传
│   ├── query/
│   │   └── QueryEditor.jsx          # SQL 编辑器: 连接选择 + SQL 输入 + 结果表格 + 历史
│   └── metadata/
│       └── MetadataBrowser.jsx      # 元数据浏览: 树形结构 + 列详情
│
├── router/
│   └── index.jsx                    # 路由配置: /login, /, connections, query, metadata
│
├── utils/
│   ├── aes.js                       # AES-CBC 加密/解密，IV 前缀方案
│   ├── constants.js                 # 常量: API URL, AES 密钥, DB_TYPES 映射
│   ├── helpers.js                   # 工具函数: 日期格式化, JDBC URL 构建
│   └── storage.js                   # localStorage 封装: Token/用户名持久化
│
├── styles/
│   └── global.css                   # 全局样式
│
├── App.jsx                          # 根组件: 路由出口 + 认证守卫
├── main.jsx                         # 入口: ReactDOM.createRoot + ConfigProvider
└── vite-env.d.js                    # Vite 环境类型声明
```

### 环境变量

| 变量 | 默认值 | 说明 |
|---|---|---|
| VITE_API_URL | `/api` | 后端 API 基础路径 |
| VITE_AES_KEY | `U0VDUkVUX...` | AES 加密密钥（Base64） |

---

## 数据流说明

### 1. 认证流程

```
浏览器 → POST /api/auth/login (明文) → AuthController → AuthService → JwtTokenProvider
                                                                       ↓
浏览器 ← { token, username } ← AuthController ← JwtTokenProvider 生成 JWT
```

### 2. API 加密通信流程

```
浏览器请求:
axios 请求拦截器 → JWT 注入 → AES 加密请求体 → Content-Type: text/plain

后端处理:
AesRequestFilter → 解密请求体 → AesHttpRequestWrapper(application/json) → Controller

后端响应:
Controller → AesResponseWrapper → AesResponseFilter → AES 加密响应体 → application/octet-stream

浏览器处理:
axios 响应拦截器 → AES 解密响应体 → JSON 解析 → 业务代码
```

> **注意**: 认证接口 `/api/auth/*` 不经过 AES 加密。
> multipart/form-data 请求（驱动上传、Excel 导入）跳过请求解密。

### 3. 动态驱动加载流程

```
上传驱动:
JdbcDriverController.uploadDriver()
  → JdbcDriverService.uploadDriverJar()
    → 保存 JAR 到 ./drivers/
    → 扫描 JAR 中的 java.sql.Driver 实现类（META-INF/services + class 扫描）
    → 保存驱动信息到内存列表

测试连接:
ConnectionController.testConnection()
  → JdbcDriverService.getDriverFileNameByClass() 查找驱动文件
  → DataSourceManager.registerDriver()
    → DynamicJdbcClassLoader 加载 JAR
    → Class.forName(driverClass) 加载驱动类
    → DriverShim 包装后注册到 DriverManager
  → DataSourceManager.testConnection()
    → DriverManager.getConnection(jdbcUrl)
```

---

## 关键配置项

| 配置项 | 位置 | 说明 |
|---|---|---|
| 上传文件大小 | `application.yml` → `spring.servlet.multipart` | 单个文件 50MB，请求体 100MB |
| Undertow 限制 | `UndertowConfig.java` | 请求体 100MB，请求头 64KB |
| AES 密钥 | `application.yml` → `aes.secret-key` | 前后端需一致 |
| JWT 密钥 | `application.yml` → `app.jwt.secret` | HS256 签名密钥 |
| 认证用户 | `application.yml` → `app.auth` | 默认 admin/admin |
| H2 数据库 | `application.yml` → `spring.datasource.url` | `./data/dbbrowser` 文件模式 |
| 驱动存放 | `application.yml` → `app.driver-dir` | `${user.dir}/drivers` |

---

## 构建与部署

```bash
# 1. 构建前端
cd dbBrowser-frontend
npm install
npm run build          # Vite 构建，输出到 dist/

# 2. 复制静态资源
cp -r dist/* ../dbBrowser-backend/src/main/resources/static/

# 3. 构建后端 JAR
cd ../dbBrowser-backend
mvn clean package -DskipTests

# 4. 运行
java -jar target/db-browser-backend-1.0.0.jar --spring.profiles.active=prod
```

> **Node.js 版本说明**: 前端使用 Vite 5.4.21 构建，Node 24+ 需通过 ESM API 构建：
> `node --input-type=module -e "import { build } from 'vite'; await build({ root: process.cwd() })"`