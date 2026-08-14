# 架构

## 原则

1. 业务代码不绑 Tomcat、不绑 MySQL 方言、不绑 Oracle JDK。
2. 切换库只改 profile + SQL 脚本；切换中间件只改打包方式。
3. 适配层是仓库资产；系统功能在启动工程里，预期被二次开发改。
4. 不采用 Solon：改造单客户存量是 Spring；招标常写 Spring Boot。Solon 只作为「为何不用」写在文档，不进依赖。
5. **不内置代码生成器。** 新功能由 Agent 按 `AGENTS.md` 与方言约定直接写。
6. **不上 Quartz。** 需要定时用 Spring `@Scheduled`（操作日志按 `xc.log.retain-days` 清理过期记录）。
7. **业务操作日志必须记。** 会改数据的接口加 `@OperLog`；切面写入请求参数和返回参数；长文本用达梦 CLOB。登录/退出记登录记录，不记登录密码。
8. **达梦专有能力不进 `main`。** 存储过程、达梦作业、分区、全文检索、TDE 等以后单独开分支。主线只按达梦方言建表和写 SQL，业务规则留在 Java，便于换金仓、便于现场改 `xc-admin`。

## 模块

三个 Java 模块，外加管理端：

```
XCRuoYi/
├── pom.xml                 父工程，版本只在这里改
├── xc-admin                启动 + 用户/部门/角色/菜单/字典/参数/日志/监控/个人中心 + WAR 入口
├── xc-framework            Sa-Token、异常、AjaxResult、国密 SPI
├── xc-adapter-db           DbType、databaseId、达梦/金仓分页
├── xc-ui                   Vue3 管理端（Vite + Element Plus）
├── sql/mysql               对照用
├── sql/dm8                 达梦主线脚本
├── docker/                 不提供 Compose；说明见目录 README
└── docs/
```

| 模块 | 谁改 | 说明 |
|---|---|---|
| `xc-admin` | 二次开发主要改 | 现场会微调用户、登录、菜单；新业务默认也写这里。系统监控（在线用户、服务、缓存）和个人中心也在本模块 |
| `xc-framework` | 少改 | 与具体 `SYS_USER` 表无关的权限底座 |
| `xc-adapter-db` | 少改 | 信创差异化：分页必须写死 `DbType` |

不要恢复 `xc-system`、`xc-quartz`、`xc-boot-web`、`xc-common`、`xc-adapter-crypto`。国密先放在 `xc-framework` 的 `CryptoProvider`；有密评单再拆不迟。

Java 包名：`com.xc.*`。不要新增 `com.ruoyi.*`。

分包先按业务能力（`system.user`、`system.role`），能力内部再按 `controller` / `domain` / `mapper` / `service` 分层。不要把全部业务类平铺进 `com.xc.admin.system`。细则见根目录 `AGENTS.md`「包名与分包」。

## 运行时切分

```
xc-ui  →  xc-admin  →  xc-framework  →  xc-adapter-db
                                           ↓
                                    DM8 / 金仓 / MySQL对照
                                           ↓
                                    配置 profile：dm | kb | mysql
```

新增业务不要做「在线生成 Java/XML」。按 `docs/sql-dialect.md` 写 Mapper，分页走 `xc-adapter-db`。Agent 的上下文入口是根目录 `AGENTS.md`。前端加页入口是 `xc-ui/AGENTS.md`。

- `jar`：`spring-boot-starter-tomcat` 内嵌，给 GitHub 演示和一般项目
- `war`：排除 tomcat，`XcAdminApplication` 继承 `SpringBootServletInitializer`，给 TongWeb 7（`javax`）

## 分页与 ORM

- 只用 MyBatis-Plus 分页拦截器
- 达梦：`new PaginationInnerInterceptor(DbType.DM)`，禁止自动探测
- 复杂 join / 数据权限：XML 中显式 count + 分页，仍禁止 `LIMIT`

## 双线升级

| 线 | Boot | JDK 编译 | 中间件 |
|---|---|---|---|
| `main` / `line-2.7` | 2.7.18 | release=11 | Tomcat / TongWeb 7 |
| `line-3` | 4.x | release=17 | TongWeb 8（jakarta） |

`javax` / `jakarta` 隔离靠 Git 分支，不靠独立 Web 模块。业务 Controller 不直接依赖 Servlet API；启动类和安全过滤器可以。升大版本 = 改 `xc-admin` 启动类 import + 父 POM + 换 MP starter 坐标。细节见 [upgrade.md](upgrade.md)。

## 应用层选型

招标和安可名录管的是运行时（麒麟、达梦、TongWeb），不点名 Java 权限库。应用层尽量用国内开源，框架本体仍锁 Spring Boot（不上 Solon）：

| 层 | 选型 | 说明 |
|---|---|---|
| 应用框架 | Spring Boot 2.7.18 | 已锁定；招标常见 Spring Boot |
| 鉴权 | Sa-Token | 国内开源；禁止与 Spring Security 并存 |
| ORM | MyBatis-Plus | 国内 |
| 前端 | Vue 3 + Element Plus | 国内组件库 |
| 缓存 | 默认 Redis 协议；无缓存时显式 `xc.token.store=memory` | 不绑开源 Redis 发行版，现场可换成国产兼容缓存；键前缀默认 `xc:` |

## 安全组件

鉴权用 **Sa-Token**（国内开源），不要再引入 Spring Security 并存。密码哈希仍用 BCrypt（`spring-security-crypto`），与已入库密码兼容。会话默认走 Redis 协议，键前缀默认 `xc:`；无缓存环境显式 `xc.token.store=memory`。现场可换成国产兼容缓存。国密不进默认登录链路，走 `com.xc.framework.crypto.CryptoProvider`，默认 `NoOpCryptoProvider`。
