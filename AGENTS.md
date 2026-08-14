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
| 鉴权 | Sa-Token（国内开源）；禁止与 Spring Security 并存 |
| 缓存 | 默认 Redis 协议；无缓存时显式 `xc.token.store=memory` |
| 数据库主线 | 达梦 DM8，按达梦方言写，不把 MySQL 兼容模式当架构 |
| 部署 | 同一套代码：`jar`（内嵌 Tomcat）+ 预留 `war`（TongWeb） |
| 定时 | 需要时用 Spring `@Scheduled`，**不上 Quartz** |

## 硬性禁止

- 引入 **PageHelper**、**JPA/Hibernate**、**Solon**、**Quartz**
- 在 `main` 上升 Spring Boot 3/4，或把 `java.release` 改成 17
- 业务模块手写 `LIMIT`、`IFNULL`、`FIND_IN_SET`、`GROUP_CONCAT`、MySQL 反引号
- 业务代码 `import` Servlet / TongWeb / `dm.jdbc`（Servlet 只允许出现在启动类和安全过滤器）
- 应用使用 `SYSDBA`；SQL 脚本不写 `schema`
- 把破解版达梦镜像、Oracle JDK 写进仓库或文档
- 一物一码、防伪溯源相关能力
- 一次 PR 同时升 Boot + MP 大版本 + JDK release
- 新增 **代码生成器** 模块或后台「在线生成代码」页面
- 在 `main` 上用达梦专有能力做架构：存储过程/包/触发器写业务、达梦作业、全文检索、空间、对象类型、DBLINK、默认表分区、库级 TDE/审计当产品路径。这些以后单独开分支再试；`main` 只把达梦当达梦写（IDENTITY、CLOB、NVL、`DbType.DM`），不退回 MySQL 兼容模式
- 恢复 `xc-system`、`xc-quartz`、`xc-boot-web`、`xc-common`、`xc-adapter-crypto` 作为独立 Maven 模块

## 模块怎么理解

二次开发会改用户、角色、登录，这些不是「框架库」。

| 模块 | 改谁 | 放什么 |
|---|---|---|
| `xc-admin` | 现场项目主要改这里 | 启动、WAR 入口、用户/角色/菜单/字典/日志 |
| `xc-framework` | 少改 | Sa-Token、异常、`AjaxResult`、国密 SPI |
| `xc-adapter-db` | 少改 | 分页 `DbType`、方言 |

新业务小的仍放 `xc-admin`；大了再新建 `xc-xxx`，依赖 `xc-framework`。不要把项目业务塞进 `xc-framework` 或 `xc-adapter-db`。

## 新业务怎么写（给 Agent）

不要做 Velocity/Freemarker 生成器。按对象直接写：

1. `sql/dm8/` 建表（IDENTITY、无反引号）
2. `xc-admin` 里按**业务能力**建包，包内再按 `controller` / `domain` / `mapper` / `service` 分层（见下方分包）
3. 列表分页只走 `xc-adapter-db` 的拦截器；XML 禁止 `LIMIT`
4. 一次只加一个业务对象，并补菜单 SQL（二级菜单名四个汉字）
5. 会改数据的接口必须加 `@OperLog`（请求/返回由切面写入）；查询列表和详情不加

## 业务操作日志

操作员「日志管理」页只看业务审计，不要和 SLF4J/Logback 运行日志混为一谈。

- **必须记**：增、删、改、授权、重置密码等会改数据的接口加 `@OperLog`。查询不加。日志页自己的删除/清理不加，避免写进正被清理的表。
- **记什么**：模块、动作、人、URL、IP、成败、耗时，以及**请求参数和返回参数**。密码、secret 等字段写入前脱敏为 `******`。登录/退出记 `SYS_LOGININFOR`，不要记登录密码。
- **表结构**：`SYS_OPER_LOG.OPER_PARAM`、`JSON_RESULT` 用达梦 **CLOB**，禁止 `VARCHAR(2000)` 扛入参。JDBC 已要求 `clobAsString=1`。列表查询不要 SELECT 这两列，详情接口再取全文。
- **清理**：Spring `@Scheduled`，不上 Quartz、不做定时任务管理页。保留天数 `xc.log.retain-days`（默认 90，`0` 表示不自动删）。后台提供「清理过期」，不要把「一键清空全部审计」当主路径。

## 前端加页

在 `xc-ui`：`views/` 新页面 → `router/index.ts` → `router/menus.ts`。文案用操作员语言。侧栏只有一级菜单设图标，下级不要 `ICON`。侧栏二级菜单名称尽量四个汉字（用户管理、部门管理、角色管理、在线用户、服务监控），同一组不要 2 字和 4 字混排；路由 `meta.title` 与菜单名一致。一级目录同样优先四字（系统管理、系统监控）；工作台这种独立入口不必硬凑。按钮权限用「对象+动作」（用户新增），不要求四字。新路径必须写入 `menus.ts` 的 `knownPaths`（侧栏对照项），否则后台菜单不会显示。

列表页：不要卡片 header 再写页面名；筛选和新增同一行；卡片用 `page-list` 撑满顶栏以下剩余高度，表体内部滚动、分页钉底。禁止 `calc(100vh - Npx)`、禁止整页第二条滚动条。照抄 `views/system/user/index.vue`。弹窗标题分割线与第一行表单项的间距写在 `theme.scss`（header 底边距 + body 上边距各 16px），不要每个弹窗自己补。细节见 [xc-ui/AGENTS.md](xc-ui/AGENTS.md)、[docs/frontend.md](docs/frontend.md)。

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

## 包名与分包

Java 包名 `com.xc`，不要继续扩散 `com.ruoyi`。行为学若依（用户/部门/角色/菜单/字典/参数/日志），代码不绑死若依包名。

适配层（数据源、DbType、databaseId）是核心资产；CRUD 壳在 `xc-admin`，预期被现场改。

### 先按业务能力，能力内再按分层

**能力** = 操作员或二次开发能单独叫出来的一块工作，通常对应一个菜单项（用户、部门、角色、菜单）。第一层按能力拆：`system.user`、`system.dept`、`system.role`。不要把全部业务类平铺进 `com.xc.admin.system`。

能力包内部再按技术分层，不要把 Controller、实体、Mapper、Service 丢在同一个目录：

| 子包 | 放什么 |
|---|---|
| `controller` | HTTP 入口 |
| `domain` | 实体、查询对象、入参 |
| `mapper` | Mapper 接口（XML 仍在 `resources/mapper/{能力}/`） |
| `service` | 业务规则 |
| `aspect` | 仅当该能力有切面时（如操作日志） |

形态：`com.xc.{模块}.{分组?}.{能力}.{分层}`

| 段 | 何时有 | 例子 |
|---|---|---|
| 模块 | 总是 | `admin`、`framework`、`adapter.db` |
| 分组 | 仅当有产品分区 | 系统管理用 `system`，系统监控用 `monitor`；现场业务不要塞进 `system` |
| 能力 | 总是 | `user`、`dept`、`role`、`menu`、`dict`、`config`、`log`、`online`、`server`、`cache` |
| 分层 | 能力包内总是 | `controller`、`domain`、`mapper`、`service` |

P0 示例：

```
com.xc.admin                                启动类、健康检查（太小不成包）
com.xc.admin.system.user.controller         登录与用户接口
com.xc.admin.system.user.domain
com.xc.admin.system.user.mapper
com.xc.admin.system.user.service
com.xc.admin.system.dept.{controller,domain,mapper,service}
com.xc.admin.system.role.controller
com.xc.admin.system.role.domain
com.xc.admin.system.role.mapper
com.xc.admin.system.role.service
com.xc.admin.system.menu.{controller,domain,mapper,service}
com.xc.admin.system.dict.{controller,domain,mapper,service}
com.xc.admin.system.config.{controller,domain,mapper,service}
com.xc.admin.system.log.{controller,domain,mapper,service,aspect}
com.xc.admin.monitor.online.{controller,domain,service}
com.xc.admin.monitor.server.{controller,domain,service}
com.xc.admin.monitor.cache.{controller,domain,service}
com.xc.framework.security                   Sa-Token、LoginUser
com.xc.framework.web                        AjaxResult、业务异常、全局异常
com.xc.framework.crypto                     国密 SPI
```

现场新业务：`com.xc.admin.order.controller` 等，不要放到 `system` 下。

### 何时拆、何时合

- **该拆（能力）**：有独立生命周期或独立菜单，并且可以大部分时间单独改完。用户和角色有外键/授权，仍是两个能力包。
- **该合（能力）**：登录与用户；给某侧做的中间表（用户-角色关联挂在「分配」发生的那一侧，不要单独 `relation` 包）。
- **跨能力用 import**。不要为了少写 import 把用户和角色揉进一个能力包。
- 能力内部的分层是固定的四件套，不要再拆 `impl` / `dto` / `vo` / `converter`。查询对象和入参放 `domain`。

### 禁止

- 一个类一个包，或把本是一套 CRUD 的类拆到不同能力包
- 把用户+角色+菜单+字典+日志的类全部平铺进 `com.xc.admin.system`
- 在 `xc-admin` 里新建 `common` / `util` / `misc` 往里堆业务类型
- Mapper XML 按 `dao` 另开一套目录；XML 放 `resources/mapper/{能力}/`，与 Java 能力包对应，不要再套一层 `mapper/user/mapper`

`AjaxResult`、`LoginUser`、业务异常这类**跨能力**类型放 `xc-framework`，不要在 admin 再造一层 common。

## 双线

- `main` / `line-2.7`：接现在的信创单（JDK 8/11、TongWeb 7）
- `line-3`：现场具备 JDK 17 + TongWeb 8 后再切主线
- 达梦脚本与方言两线共用，禁止每条线复制一份互不相干的 SQL
- 达梦专有能力（存储过程、作业、分区、全文检索、TDE 等）不进 `main`，后续单独开分支试验；不要把试验成果直接合回主线当默认架构
- `javax` → `jakarta` 靠切分支，不靠再拆一个 Web 模块。升 Boot 改 `xc-admin` 启动类 import + 父 POM

## 对本机达梦执行 SQL

Agent 可以连本机达梦执行脚本（用业务用户，不用 SYSDBA）。按会不会丢数据分级，不要把所有 SQL 都停下来问一遍，也不要擅自跑会抹库的语句。

**可以直接执行（不危险）**

- 只读：`SELECT`、查表结构（如 `USER_TAB_COLUMNS`）
- `COMMENT ON`
- 新建空表（不覆盖已有对象）
- `ALTER` 加可空列或带默认值的列、加索引
- `ALTER` 加宽类型（`VARCHAR` 加长、`VARCHAR` → `CLOB`）

**必须先得到用户批准（危险）**

- `DROP` / `TRUNCATE`
- 无 `WHERE` 或整表 `DELETE` / `UPDATE`
- 删列、缩类型、改主键 / 唯一约束
- `drop.sql`、重新导入会清空业务数据
- `SYSDBA`、`CREATE`/`DROP USER`、`GRANT`、改库密码

判断不清时当作危险：先写明要执行什么、会不会丢数据，等用户明确说可以再跑。不要把密码写进可提交文件，也不要在回复里回显密码。

## 临时文件

为完成任务可以建临时文件（转码 SQL、导库日志、截图、一次性校验脚本等），但必须放在仓库根目录 **`.tmp/`**，不要散落在仓库根、模块目录或系统 `%TEMP%` 里。目录不存在就先建。`.tmp/` 已 gitignore，不要提交。

工具自己写出的临时目录（例如 `.playwright-mcp/`）同样不算交付物。任务结束时必须主动问用户：这些临时文件要不要删。用户说留作素材的，移到用户指定位置（如桌面），不要留在仓库里。未经确认不要擅自清空用户可能还要用的文件。

## 文档语言

对外文档用中文。标识符、配置键、类名保持英文。不要把协议细节、驱动类名堆到管理后台界面上。
