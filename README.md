# 轻食咖啡店点单与库存管理系统

一个面向数据库课程和全栈入门练习的轻食咖啡店管理系统。项目使用 Spring Boot、MyBatis、MySQL、Vue 3、Element Plus 和 ECharts，实现登录、点单、订单管理、商品维护、库存预警和销售统计等完整业务流程。

## 功能概览

- 登录与角色：管理员和店员两类账号
- 经营首页：今日营收、订单数、在售商品、低库存提醒
- 点单工作台：商品分类、购物车、支付方式、备注和订单提交
- 订单管理：订单列表、状态流转和订单明细
- 商品维护：商品新增、编辑、上下架和库存阈值
- 库存管理：入库、出库、盘点调整、库存流水和库存预警
- 销售统计：分类营收、订单状态和销售趋势图表

## 技术栈

后端：Java 17、Spring Boot 4.1、MyBatis、MySQL Connector/J、JUnit 5。

前端：Vue 3、Vite、Element Plus、Pinia、Vue Router、ECharts、Axios。

数据库：MySQL 8.x，业务表包含用户、分类、商品、订单、订单明细和库存流水。

## 项目结构

```text
.
├── src/                         # Spring Boot 后端代码
├── frontend/                    # Vue 3 前端代码
├── sql/                         # 建库、种子数据和冒烟检查脚本
├── screenshots/                 # 页面截图，存在时用于 README 或报告
├── report/                      # 课程报告等文档产物
├── build.gradle                 # 后端 Gradle 配置
├── .env.example                 # 本地环境变量示例
└── CONTRIBUTING.md              # 贡献说明
```

## 快速开始

### 1. 准备环境

请先安装 JDK 17、MySQL 8.x 和 Node.js LTS。

### 2. 配置环境变量

复制示例配置：

```powershell
Copy-Item .env.example .env
```

Spring Boot 会读取系统环境变量，也保留了本地开发默认值。常用变量：

```text
SERVER_PORT=8080
DB_URL=jdbc:mysql://localhost:3306/cafe_order_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
DB_USERNAME=cafe_app
DB_PASSWORD=CafeApp@2026
```

如果在 IntelliJ IDEA 中运行，可以在 Run Configuration 的 Environment variables 中填入这些变量。

### 3. 初始化数据库

使用 MySQL root 用户执行：

```powershell
$env:MYSQL_PWD='你的MySQL root密码'
mysql -uroot --default-character-set=utf8mb4 < sql/01_setup_cafe_order_db.sql
mysql -uroot --default-character-set=utf8mb4 < sql/02_seed_cafe_order_db.sql
Remove-Item Env:MYSQL_PWD
```

脚本会创建数据库 `cafe_order_db`、应用账号 `cafe_app`、示例登录用户和业务数据。

### 4. 启动后端

```powershell
.\gradlew.bat bootRun
```

后端默认端口：`http://localhost:8080`。

后端根路径没有首页页面，直接访问 `/` 出现 404 是正常的。可以用接口验证：

```text
http://localhost:8080/api/categories
```

### 5. 启动前端

另开一个终端：

```powershell
cd frontend
npm install
npm run dev
```

前端默认地址：`http://127.0.0.1:5173`。Vite 会把 `/api` 请求代理到 `http://localhost:8080`。

## 默认账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 店员 | `barista` | `barista123` |

这些账号只用于本地演示和课程练习。公开部署前请替换密码和初始化数据。

## 截图

如果 `screenshots/` 目录存在，可以在 README 中展示运行界面。例如：

![经营首页](screenshots/02-dashboard.png)

![点单工作台](screenshots/03-ordering-menu.png)

![销售统计](screenshots/10-stats.png)

如果截图缺失，请先启动后端和前端，再使用浏览器截图工具重新生成。

## 测试说明

### 后端单元测试

```powershell
.\gradlew.bat test
```

测试覆盖密码工具、订单金额计算、库存策略、统计 Mapper 和 Spring Boot 上下文启动。

### 前端静态校验

```powershell
cd frontend
npm run validate
```

该命令检查关键页面和样式文件是否包含必要的页面结构与主题变量。

### 前端生产构建

```powershell
cd frontend
npm run build
```

构建输出在 `frontend/dist/`。

### 数据库冒烟检查

```powershell
$env:MYSQL_PWD='你的MySQL root密码'
mysql -uroot --default-character-set=utf8mb4 --execute="SOURCE sql/03_smoke_checks.sql"
Remove-Item Env:MYSQL_PWD
```

该脚本检查用户、分类、商品、订单、订单明细、库存流水、低库存商品、订单金额一致性和每日销售统计。

### 手动联调检查

1. 启动后端 `./gradlew.bat bootRun`。
2. 启动前端 `npm run dev`。
3. 打开 `http://127.0.0.1:5173`。
4. 使用 `admin / admin123` 登录。
5. 检查首页、点单、订单、商品、库存和统计页面是否能正常加载数据。

## 常见问题

### 访问 `http://localhost:8080` 显示 Whitelabel 404

正常。后端只提供 API，不提供根路径页面。请打开前端地址 `http://127.0.0.1:5173`。

### 前端正常但没有数据

通常是后端没有启动、数据库未初始化、MySQL 账号权限不正确，或 Vite 代理无法连接 `localhost:8080`。先访问：

```text
http://localhost:8080/api/categories
```

如果接口失败，优先检查后端控制台和数据库连接。

### 后端启动提示 8080 被占用

查看占用进程：

```powershell
netstat -ano | findstr ":8080"
```

结束旧进程后重新启动，或设置 `SERVER_PORT` 使用其他端口。

## 开源定位

这个仓库适合作为数据库课程、Java Web 入门和前后端分离练习的参考模板。它把数据库表设计、初始化数据、后端接口、前端页面、统计图表和测试脚本放在同一个可运行项目中，便于学习者理解数据库设计如何落到实际业务流程。

## 许可证

本项目使用 MIT License，详见 [LICENSE](LICENSE)。
