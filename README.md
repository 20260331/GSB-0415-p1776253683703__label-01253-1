# 稳驾到汽车租赁服务系统

基于SpringBoot + Vue3 + Element Plus的现代化汽车租赁管理系统

---

## 1. How to Run

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- 系统支持：Linux (x86_64/ARM64)、macOS (Intel/Apple Silicon)、Windows

### 快速启动

```bash
# 1. 进入项目目录
cd /Users/huangding/Documents/web-ai/1253

# 2. 清理不需要的文件（可选）
git clean -Xdf

# 3. 启动所有服务
docker-compose up --build -d

# 4. 查看服务状态
docker-compose ps

# 5. 查看日志（可选）
docker-compose logs -f
```

### 服务启动说明

- **首次启动需要3-5分钟**，请耐心等待数据库初始化和应用编译
- 后端服务会自动等待MySQL就绪后启动
- 前端服务会在后端服务启动后可用

### 停止服务

```bash
docker-compose down
```

### 完全清理（包括数据库）

```bash
docker-compose down -v
```

---

## 2. Services

启动成功后，可以通过以下地址访问系统：

| 服务            | 访问地址                           | 说明                    |
| --------------- | ---------------------------------- | ----------------------- |
| **管理端**      | http://localhost:8081              | 管理员后台系统          |
| **用户端**      | http://localhost:8082              | 用户租车平台            |
| **后端API**     | http://localhost:8080/api          | RESTful API接口         |
| **接口文档**    | http://localhost:8080/api/doc.html | Swagger/Knife4j在线文档 |
| **MySQL数据库** | localhost:3306                     | 数据库端口              |

---

## 3. 测试账号

### 管理员账号

- **用户名**: `admin`
- **密码**: `admin123`
- **权限**: 完整的系统管理权限（车辆管理、订单管理、用户管理）

### 测试用户账号

- **用户名**: `testuser`
- **密码**: `user123`
- **权限**: 普通用户权限（浏览车辆、创建订单、查看个人订单）

### 注册新用户

也可以在用户端（http://localhost:8082）点击"注册"创建新账号。

---

## 4. 题目内容

### 选题名称

**基于SpringBoot+Vue的稳驾到汽车租赁服务系统**

### 项目背景

传统汽车租赁行业存在信息不透明、流程繁琐、管理效率低等核心痛点。本系统通过构建数字化平台，整合车辆管理、在线租赁、订单处理等核心业务，旨在为租赁企业提供规范化、自动化的管理工具，提升车辆调度、订单处理及客户管理的运营效率。

### 研究内容

#### 1. 业务需求分析

通过对汽车租赁企业运营流程的深入调研，系统梳理从车辆采购、维护、展示、租赁到归还结算的全生命周期业务。明确系统需实现的核心功能需求，包括车辆信息动态管理、客户信息管理、在线选车与预订、订单生成与状态跟踪、费用计算与支付等。

#### 2. 系统架构设计

采用前后端分离的现代架构模式：

- **前端**: Vue3框架构建响应式用户界面，确保多终端良好体验
- **后端**: SpringBoot框架搭建RESTful API服务层，处理核心业务逻辑与数据交互
- **架构**: 涵盖用户中心、车辆中心、订单中心、支付中心及后台管理等功能模块
- **数据库**: 关系型数据库MySQL，注重模块高内聚、低耦合与接口规范性

#### 3. 核心功能实现

- **用户管理**: 注册登录、权限控制、个人信息维护
- **车辆服务**: 车辆分类检索、图文展示、库存与状态实时更新
- **租赁流程**: 在线选车、租期自定义、费用实时预估、订单提交与生成
- **订单管理**: 订单全生命周期管理、历史订单查询
- **后台管理**: 车辆信息维护、订单审核、业务数据报表查看

---

## 订单流程

系统实现了完整的订单生命周期管理：

```
待支付(0) → 已支付/待审核(1) → 租赁中(2) → 已归还(3)
    ↓
已取消(4)
```

### 状态说明

| 状态码 | 状态名称 | 说明                               |
| ------ | -------- | ---------------------------------- |
| 0      | 待支付   | 用户下单后等待支付                 |
| 1      | 待审核   | 用户支付成功，等待管理员审核       |
| 2      | 租赁中   | 管理员审核通过，用户可以取车       |
| 3      | 已归还   | 用户归还车辆，订单完成             |
| 4      | 已取消   | 用户取消订单（仅待支付状态可取消） |

### 操作权限

| 操作     | 执行者 | 前置状态 | 后置状态 |
| -------- | ------ | -------- | -------- |
| 支付订单 | 用户   | 待支付   | 待审核   |
| 取消订单 | 用户   | 待支付   | 已取消   |
| 审核通过 | 管理员 | 待审核   | 租赁中   |
| 归还车辆 | 管理员 | 租赁中   | 已归还   |

---

## 技术栈

### 后端技术

- Java 8
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.5
- MySQL 8.0
- JWT认证
- Druid连接池
- Lombok

### 前端技术

- Vue 3.4
- Vite 5.1
- Element Plus 2.6
- Pinia 2.1
- Axios 1.6
- Vue Router 4.3

### 部署技术

- Docker
- Docker Compose
- Nginx
- 跨平台支持（ARM64/AMD64）

### ⚠️ 技术说明

1. **支付功能为模拟模式**
   - 当前配置 `payment.mock-mode: true`，适用于开发测试
   - 生产环境需在管理端配置真实的微信/支付宝 API 密钥后关闭模拟模式

2. **Vue 3 组合式 API**
   - 项目使用 Vue 3 的 Composition API（`<script setup>` 语法）
   - 如熟悉 Vue 2 的 Options API，请注意写法差异
   - 参考文档：https://cn.vuejs.org/guide/extras/composition-api-faq.html

---

## 项目结构

```
.
├── backend/                    # 后端服务（SpringBoot）
│   ├── src/main/java/         # Java源代码
│   │   └── com/carrental/
│   │       ├── entity/        # 实体类
│   │       ├── mapper/        # MyBatis Mapper
│   │       ├── service/       # 业务逻辑层
│   │       ├── controller/    # 控制器层
│   │       ├── config/        # 配置类
│   │       ├── common/        # 通用类
│   │       └── aspect/        # AOP切面
│   ├── src/main/resources/    # 配置文件
│   │   ├── application.yml    # 应用配置
│   │   └── logback-spring.xml # 日志配置
│   ├── src/test/java/         # 测试代码
│   │   └── com/carrental/
│   │       ├── service/       # 服务层测试
│   │       └── controller/    # 控制器测试
│   ├── uploads/               # 上传文件目录
│   │   └── vehicles/          # 车辆图片（26款车型）
│   ├── pom.xml                # Maven依赖配置
│   ├── schema.sql             # 数据库初始化脚本
│   ├── run-tests.sh           # 测试运行脚本
│   └── Dockerfile             # Docker构建文件
│
├── frontend-admin/            # 管理端前端（Vue3）
│   ├── src/
│   │   ├── api/              # API接口封装
│   │   ├── router/           # 路由配置
│   │   ├── stores/           # Pinia状态管理
│   │   ├── views/            # 页面组件
│   │   ├── components/       # 公共组件（含加载、空状态组件）
│   │   ├── assets/           # 静态资源
│   │   └── utils/            # 工具函数
│   ├── package.json          # npm依赖配置
│   ├── vite.config.js        # Vite配置
│   └── Dockerfile            # Docker构建文件
│
├── frontend-user/             # 用户端前端（Vue3）
│   ├── src/                  # 同上结构
│   ├── package.json
│   ├── vite.config.js
│   └── Dockerfile
│
├── docs/                      # 项目文档
│   ├── project_design.md     # 设计文档
│   ├── 操作指南.md           # 详细操作指南
│   ├── 测试报告.md           # 测试报告
│   ├── 质量保证.md           # 质量保证文档
│   └── API文档.md            # API接口文档
│
├── docker-compose.yml         # Docker Compose配置
├── .gitignore                # Git忽略文件
└── README.md                 # 项目说明文档
```

---

## 核心功能模块

### 1. 用户端功能

- ✅ 用户注册/登录（带表单验证）
- ✅ 车辆浏览与搜索（支持分类筛选）
- ✅ 车辆详情查看（动态加载）
- ✅ 在线预订租车（实时计算金额）
- ✅ 我的订单管理（多状态展示）
- ✅ 个人信息维护（实时更新）
- ✅ 订单支付（支持模拟支付/真实支付切换）
- ✅ 订单取消（状态联动）

### 2. 管理端功能

- ✅ 管理员登录（JWT认证）
- ✅ 数据概览（实时统计图表）
- ✅ 车辆管理（增删改查+状态管理）
- ✅ 订单管理（查看、归还、统计）
- ✅ 用户管理（查看、编辑、状态控制）
- ✅ 操作日志记录（AOP自动记录）

### 3. 新增功能（质量提升）

- ✅ 完善的日志系统（分级日志+文件管理）
- ✅ 单元测试（24个测试用例）
- ✅ 集成测试（5个测试用例）
- ✅ 加载状态组件（优化用户体验）
- ✅ 空状态组件（友好提示）
- ✅ 数据校验（前后端双重验证）
- ✅ 错误处理（全局异常捕获）
- ✅ 动画效果（页面过渡动画）
- ✅ Token过期自动跳转登录页
- ✅ 车牌号格式校验（支持普通/新能源车牌）
- ✅ 支付配置测试连接验证

---

## 系统特色

### 1. 技术特色

- ✅ **前后端分离**: 提高开发效率和可维护性
- ✅ **JWT认证**: 安全的用户身份验证
- ✅ **RBAC权限控制**: 基于角色的访问控制，管理员/用户权限分离
- ✅ **全局异常处理**: 统一的错误处理机制
- ✅ **操作日志AOP**: 自动记录关键操作
- ✅ **跨域CORS配置**: 支持前后端独立部署
- ✅ **Docker容器化**: 一键部署，跨平台支持

### 2. 工程特色

- ✅ **标准三层架构**: Controller-Service-Mapper清晰分层
- ✅ **RESTful API设计**: 规范的接口设计（GET/POST/PUT/DELETE/PATCH）
- ✅ **响应式前端**: 现代化UI，用户体验优秀
- ✅ **代码规范**: 统一的编码风格和注释规范
- ✅ **健康检查**: Docker健康检查确保服务可用性

### 3. 业务特色

- ✅ **双端架构**: 管理端+用户端，角色分离
- ✅ **完整流程**: 从浏览车辆到下单支付的完整闭环
- ✅ **状态管理**: 车辆状态、订单状态的自动更新
- ✅ **数据统计**: 订单统计、收入统计等数据分析
- ✅ **支付系统**: 支持模拟支付（开发测试）和真实支付（微信/支付宝）切换

---

## 权限控制

系统实现了基于角色的访问控制（RBAC），确保数据安全：

### 角色定义

| 角色     | role值 | 权限范围         |
| -------- | ------ | ---------------- |
| 管理员   | 0      | 完整系统管理权限 |
| 普通用户 | 1      | 个人数据操作权限 |

### 接口权限

| 接口类型      | 权限要求 | 说明               |
| ------------- | -------- | ------------------ |
| 车辆列表/详情 | 公开     | 无需登录即可访问   |
| 车辆增删改    | 管理员   | 需要管理员权限     |
| 用户列表/管理 | 管理员   | 需要管理员权限     |
| 订单统计/审核 | 管理员   | 需要管理员权限     |
| 创建订单/支付 | 登录用户 | 需要登录           |
| 个人信息修改  | 登录用户 | 只能修改自己的信息 |

### 技术实现

- JWT Token 认证
- `@AdminOnly` 注解标记管理员接口
- AOP 切面统一权限校验

---

## API 接口规范

系统遵循 RESTful API 设计规范：

### 车辆接口示例

| 方法   | 路径                       | 说明     | 权限   |
| ------ | -------------------------- | -------- | ------ |
| GET    | `/api/vehicle/list`        | 车辆列表 | 公开   |
| GET    | `/api/vehicle/{id}`        | 车辆详情 | 登录   |
| POST   | `/api/vehicle`             | 添加车辆 | 管理员 |
| PUT    | `/api/vehicle/{id}`        | 更新车辆 | 管理员 |
| DELETE | `/api/vehicle/{id}`        | 删除车辆 | 管理员 |
| PATCH  | `/api/vehicle/{id}/status` | 更新状态 | 管理员 |

### 响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 错误码

| 错误码 | 说明             |
| ------ | ---------------- |
| 200    | 成功             |
| 400    | 参数错误         |
| 401    | 未登录/Token过期 |
| 403    | 无权限           |
| 500    | 服务器错误       |

---

## 支付系统

系统支持两种支付模式，可在管理端配置切换：

### 模拟支付模式（默认）

- 适用于开发测试环境
- 用户点击"模拟支付成功"即可完成支付
- 无需配置第三方支付参数

### 真实支付模式

- 适用于生产环境
- 支持微信支付、支付宝
- 需要在管理端配置支付参数后启用

### 配置方式

1. 登录管理端
2. 进入"支付配置"页面
3. 填写微信/支付宝配置参数
4. 点击"测试连接"验证配置
5. 测试通过后开启支付方式
6. 关闭"模拟支付模式"开关

> **注意**:
>
> - 开启支付方式前，必须先测试连接通过
> - 关闭模拟模式前，必须先配置并启用至少一种支付方式

---

## 📚 完整文档

本项目提供完善的文档体系：

1. **[README.md](README.md)** - 项目说明和快速开始
2. **[docs/本地开发指南.md](docs/本地开发指南.md)** - IntelliJ IDEA + VS Code 本地开发教程
3. **[docs/project_design.md](docs/project_design.md)** - 系统架构和设计文档
4. **[docs/操作指南.md](docs/操作指南.md)** - 一步一步的详细操作教程
5. **[docs/测试报告.md](docs/测试报告.md)** - 完整的测试报告
6. **[docs/质量保证.md](docs/质量保证.md)** - 质量保证和规范文档
7. **[docs/API文档.md](docs/API文档.md)** - RESTful API接口文档
8. **在线接口文档** - http://localhost:8080/api/doc.html (Swagger/Knife4j)

---

## 🧪 运行测试

### 后端测试

```bash
cd backend

# 运行所有测试（使用 Maven Wrapper，无需安装 Maven）
./mvnw test

# 或使用本地 Maven
mvn test

# 查看测试报告
open target/surefire-reports/index.html
```

**测试覆盖**:

- VehicleServiceTest: 8个测试用例 ✅
- OrderServiceTest: 8个测试用例 ✅
- VehicleControllerTest: 5个测试用例 ✅
- 其他服务测试 ✅

---

## 常见问题

### Q1: 启动失败怎么办？

```bash
# 查看所有服务日志
docker-compose logs

# 查看特定服务日志
docker-compose logs backend
docker-compose logs mysql
```

### Q2: 如何重置数据库？

```bash
# 停止服务并删除数据卷
docker-compose down -v

# 重新启动
docker-compose up -d
```

### Q3: 前端访问提示网络错误？

- 确认后端服务已启动：`docker-compose ps`
- 检查后端健康检查：`docker-compose logs backend`
- 等待1-2分钟让服务完全启动

### Q4: 如何修改端口？

编辑`docker-compose.yml`文件，修改对应服务的`ports`配置：

```yaml
ports:
  - "新端口:80" # 前端
  - "新端口:8080" # 后端
```

### Q5: 车辆图片不显示？

车辆图片存放在 `backend/uploads/vehicles/` 目录，包含26款车型图片。如果图片不显示：

1. 确认图片文件存在：`ls backend/uploads/vehicles/`
2. Docker部署时，uploads目录会自动挂载到容器中
3. 图片通过API访问：`/api/file/image/vehicles/xxx.jpg`

---

## 开发指南

### 📖 本地开发（推荐初学者）

详细的本地开发教程请参考：**[docs/本地开发指南.md](docs/本地开发指南.md)**

包含以下内容：

- IntelliJ IDEA 导入和运行后端项目
- VS Code 运行前端项目
- 本地 MySQL 配置
- 常见问题解决方案

### 快速开始（本地开发）

#### 1. 环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 18.x（推荐 18.20.8）
- MySQL 8.0
- IntelliJ IDEA（后端开发）
- VS Code（前端开发）

#### 2. 配置数据库

```bash
# 安装 MySQL 8.0，创建数据库
mysql -u root -p
CREATE DATABASE car_rental;
exit;

# 导入数据库结构
mysql -u root -p car_rental < backend/schema.sql
```

#### 3. 启动后端（IntelliJ IDEA）

1. 用 IDEA 打开项目根目录（会自动识别 `.idea` 配置）
2. 等待 Maven 下载依赖
3. 找到预配置的运行配置 `CarRentalApplication`（已配置 dev profile）
4. 点击运行按钮启动
5. 访问 http://localhost:8080/api/doc.html 查看接口文档

> **说明**: 项目默认使用 `dev` profile（localhost 数据库），Docker 部署时自动切换为 `prod` profile

#### 4. 启动前端（VS Code）

```bash
# 用户端
cd frontend-user
npm install
npm run dev
# 访问 http://localhost:5173

# 管理端
cd frontend-admin
npm install
npm run dev
# 访问 http://localhost:5174
```

### Docker 部署（生产环境）

#### 后端开发

```bash
cd backend

# 启动MySQL（使用Docker）
docker run -d --name mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root123456 \
  -e MYSQL_DATABASE=car_rental \
  mysql:8.0

# 导入数据库
mysql -h localhost -u root -proot123456 car_rental < schema.sql

# 启动后端（使用 Maven Wrapper，无需安装 Maven）
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

#### 前端开发（管理端）

```bash
cd frontend-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 访问 http://localhost:5173
```

#### 前端开发（用户端）

```bash
cd frontend-user

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 访问 http://localhost:5174
```

---

## 贡献指南

欢迎提交Issue和Pull Request！

---

## 许可证

本项目仅用于学习和研究目的。

---

## 联系方式

如有问题，请提交Issue或联系项目维护者。

---

**项目开发时间**: 2026年2月1日
**技术支持**: AI Full-Stack Engineer
