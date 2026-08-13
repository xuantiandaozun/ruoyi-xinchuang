# XCRuoYi · Agent 工作约定

本文件是仓库里所有 AI Agent 的入口。改代码或文档前先读这里，再按任务去读 `docs/` 对应篇。不要凭若依默认习惯或网上最新 Spring 版本覆盖本仓库基线。

更细的 Cursor 规则在 `.cursor/rules/`。人类贡献者同样遵守本文「硬性禁止」和「支持矩阵」。

## 项目是什么

开箱即用的**信创版管理后台框架**。开源是钩子，定制（达梦/金仓迁移、麒麟部署、TongWeb、国密）是利润。

用户不是业务操作员，而是集成商、信创项目经理、要做国产化替换的技术负责人。P0 不新增行业业务模块。

## 已锁定的技术基线（未经文档评审不得改）

| 项 | 基线 |
|---|---|
| 开发 JDK | 11（本机可用 `D:\javajdk\jdk-11.0.19+7`），`release=11` |
| 交付 JDK | 毕昇 / Dragonwell / 麒麟 JDK，禁止把 Temurin 写入交付清单 |
| 框架 | Spring Boot **2.7.18**（`main` / `line-2.7`） |
| 下一代 | `line-3`：JDK 17 + Boot 4.x，不在 `main` 上直接升 |
| ORM | MyBatis-Plus 3.5.x + `mybatis-plus-boot-starter` |
| 分页 | `PaginationInnerInterceptor`，**写死 `DbType`** |
| 前端 | Vue 3 + Element Plus |
| 数据库主线 | 达梦 DM8，按达梦方言写，不把 MySQL 兼容模式当架构 |
| 部署 | 同一套代码：`jar`（内嵌 Tomcat）+ 预留 `war`（TongWeb） |

## 硬性禁止

- 引入 **PageHelper**、**JPA/Hibernate**、**Solon**
- 在 `main` 上升 Spring Boot 3/4，或把 `java.release` 改成 17
- 业务模块手写 `LIMIT`、`IFNULL`、`FIND_IN_SET`、`GROUP_CONCAT`、MySQL 反引号
- 业务代码 `import` Servlet / TongWeb / `dm.jdbc`（放适配模块）
- 应用使用 `SYSDBA`；SQL 脚本不写 `schema`
- 把破解版达梦镜像、Oracle JDK 写进仓库或文档
- 一物一码、防伪溯源相关能力
- 一次 PR 同时升 Boot + MP 大版本 + JDK release
- 新增 **代码生成器** 模块或后台「在线生成代码」页面

## 新业务怎么写（给 Agent）

不要做 Velocity/Freemarker 生成器。按对象直接写：

1. `sql/dm8/` 建表（IDENTITY、无反引号）
2. `xc-system`（或新业务模块）里 Entity / Mapper / Service / Controller
3. 列表分页只走 `xc-adapter-db` 的拦截器；XML 禁止 `LIMIT`
4. 一次只加一个业务对象，并补菜单 SQL

## 前端加页

在 `xc-ui`：`views/` 新页面 → `router/index.ts` → `router/menus.ts`。文案用操作员语言。细节见 [xc-ui/AGENTS.md](xc-ui/AGENTS.md)。

## 改代码前必读

| 任务 | 先读 |
|---|---|
| 任何功能 | [docs/architecture.md](docs/architecture.md) |
| 建表 / Mapper / 分页 | [docs/dameng.md](docs/dameng.md)、[docs/sql-dialect.md](docs/sql-dialect.md) |
| 部署 / Docker / 麒麟 | [docs/deploy.md](docs/deploy.md)、[docs/support-matrix.md](docs/support-matrix.md) |
| 管理端页面 | [docs/frontend.md](docs/frontend.md)、[xc-ui/AGENTS.md](xc-ui/AGENTS.md) |
| 升版本 | [docs/upgrade.md](docs/upgrade.md) |
| 踩坑 / 报错 | [docs/pitfalls.md](docs/pitfalls.md) |
| 开源范围 vs 收费 | [docs/boundaries.md](docs/boundaries.md) |
| 阶段范围 | [docs/roadmap.md](docs/roadmap.md) |
| 当前进度 | [docs/progress.md](docs/progress.md) |

改完若影响兼容性，必须同步改 `docs/support-matrix.md`。完成或放弃某项交付时，同步 `docs/progress.md`。

## 模块与包名

目标结构见架构文档。Java 包名 `com.xc`，不要继续扩散 `com.ruoyi`。行为学若依（用户/角色/菜单/字典/日志/定时任务），代码不绑死若依包名。

适配层（数据源、DbType、databaseId、WAR、国密 SPI）是核心资产；CRUD 页面是可替换壳。

## 双线

- `main` / `line-2.7`：接现在的信创单（JDK 8/11、TongWeb 7）
- `line-3`：现场具备 JDK 17 + TongWeb 8 后再切主线
- 达梦脚本与方言两线共用，禁止每条线复制一份互不相干的 SQL

## 临时文件

为完成任务可以建临时文件（转码 SQL、导库日志、截图、一次性校验脚本等），但必须放在仓库根目录 **`.tmp/`**，不要散落在仓库根、模块目录或系统 `%TEMP%` 里。目录不存在就先建。`.tmp/` 已 gitignore，不要提交。

工具自己写出的临时目录（例如 `.playwright-mcp/`）同样不算交付物。任务结束时必须主动问用户：这些临时文件要不要删。用户说留作素材的，移到用户指定位置（如桌面），不要留在仓库里。未经确认不要擅自清空用户可能还要用的文件。

## 文档语言

对外文档用中文。标识符、配置键、类名保持英文。不要把协议细节、驱动类名堆到管理后台界面上。
