# XCRuoYi（ruoyi-xinchuang）

开箱即用的**信创版管理后台**。一句话：把管理后台跑在国产数据库和国产操作系统上，文档和适配层齐套，而不是只换一个 JDBC 驱动。

> 基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue)（MIT）改造思路，包名与模块自有。Powered by RuoYi。

## 定位

| 角色 | 用它完成什么 |
|---|---|
| 集成商 / 开发 | clone 后按文档起达梦环境，用户角色菜单可用 |
| 信创项目经理 | 看支持矩阵，判断能不能进现场 |
| 付费客户 | 开源版证明做过；迁移、TongWeb、国密、驻场走定制 |

开源版卖的是「能跑、能部署、能排错」。不做新的行业业务模块。

## 当前基线

| 层 | 选择 |
|---|---|
| JDK | 开发 11；交付用毕昇 / Dragonwell / 麒麟 JDK |
| 后端 | Spring Boot 2.7.18 |
| ORM | MyBatis-Plus（**不用 PageHelper**） |
| 开发方式 | Agent 按约定写业务，**无代码生成器** |
| 前端 | Vue 3 + Element Plus |
| 数据库 | 达梦 DM8 主线；金仓为后续 |
| 运行 | `jar` + 内嵌 Tomcat；同一套代码预留 `war` → 东方通 |

不采用 Solon：信创改造单的客户存量几乎都是 Spring，换框架接不住迁移单。说明见 [docs/architecture.md](docs/architecture.md)。

## 仓库状态

多模块骨架已建立（后端 `mvn -pl xc-admin -am package`；前端 `cd xc-ui && npm install && npm run dev`）。达梦脚本、完整 RBAC 按 [路线图](docs/roadmap.md) P0 推进。`/health` 与管理端列表在接通接口前不要当作开箱即用。

## 文档

| 文档 | 内容 |
|---|---|
| [文档目录](docs/README.md) | 全套索引 |
| [支持矩阵](docs/support-matrix.md) | 已验证 / 进行中 / 不支持 |
| [架构](docs/architecture.md) | 模块、适配层、双线升级 |
| [达梦约定](docs/dameng.md) | 实例、JDBC、主键、SCHEMA |
| [SQL 方言](docs/sql-dialect.md) | 禁止的 MySQL 写法与替换 |
| [部署](docs/deploy.md) | 开发机、Docker、麒麟、WAR |
| [升级](docs/upgrade.md) | JDK / Boot / MyBatis-Plus |
| [踩坑清单](docs/pitfalls.md) | 驱动、大小写、分页、字体 |
| [开源边界](docs/boundaries.md) | 免费 vs 定制 |
| [路线图](docs/roadmap.md) | P0–P3 |
| [管理端前端](docs/frontend.md) | Vue3 操作员界面 |

Agent 开发约定：[AGENTS.md](AGENTS.md) · [xc-ui/AGENTS.md](xc-ui/AGENTS.md)

## 开源与商业

- 开源：本仓库源码、Issue（可复现的缺陷与脚本错误）
- 商业：达梦/金仓整库迁移、麒麟/统信实施、东方通部署、国密、加业务模块、培训驻场

详见 [docs/boundaries.md](docs/boundaries.md)。

## 许可证

[MIT](LICENSE)。第三方与若依归属见 [NOTICE](NOTICE)。达梦数据库与 JDBC 驱动版权归达梦公司，使用须遵守其许可；本仓库不提供破解镜像。
