# 贡献指南

感谢你关注这个项目。这个仓库定位为一个可运行的数据库课程全栈样例，贡献时请优先保持代码清晰、启动步骤可复现、测试可运行。

## 开发环境

- JDK 17
- MySQL 8.x
- Node.js LTS
- Gradle Wrapper，使用仓库内的 `gradlew.bat` 或 `./gradlew`

## 本地准备

1. 克隆仓库。
2. 复制 `.env.example` 为 `.env`，按本机 MySQL 情况调整配置。
3. 初始化数据库：

```powershell
$env:MYSQL_PWD='你的MySQL root密码'
mysql -uroot --default-character-set=utf8mb4 < sql/01_setup_cafe_order_db.sql
mysql -uroot --default-character-set=utf8mb4 < sql/02_seed_cafe_order_db.sql
Remove-Item Env:MYSQL_PWD
```

4. 启动后端：

```powershell
.\gradlew.bat bootRun
```

5. 启动前端：

```powershell
cd frontend
npm install
npm run dev
```

## 提交前检查

后端测试：

```powershell
.\gradlew.bat test
```

前端校验和构建：

```powershell
cd frontend
npm run validate
npm run build
```

数据库冒烟检查：

```powershell
$env:MYSQL_PWD='你的MySQL root密码'
mysql -uroot --default-character-set=utf8mb4 --execute="SOURCE sql/03_smoke_checks.sql"
Remove-Item Env:MYSQL_PWD
```

## 贡献范围

欢迎提交：

- 更清晰的安装和排错文档
- 后端接口测试、服务层测试和数据库一致性测试
- 前端交互、表单校验和页面可用性改进
- 数据库脚本、种子数据和课程教学说明优化
- 安全改进，例如凭据隔离、输入校验、权限检查和依赖升级

请避免：

- 提交真实 `.env`、数据库密码、个人信息或本地 IDE 缓存
- 在同一个提交中混入无关重构
- 把用户界面写成作业说明或实验说明

## Pull Request 建议

PR 描述建议包含：

- 改了什么
- 为什么需要改
- 如何验证
- 是否影响数据库结构或初始化脚本

如果修改了数据库表结构，请同步更新 `sql/01_setup_cafe_order_db.sql`、种子数据和 README 中的说明。
