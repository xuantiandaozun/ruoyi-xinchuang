# 架构

## 原则

1. 业务代码不绑 Tomcat、不绑 MySQL 方言、不绑 Oracle JDK。
2. 切换库只改 profile + SQL 脚本；切换中间件只改打包方式。
3. 适配层是仓库资产；系统功能在启动工程里，预期被二次开发改。
4. 不采用 Solon：改造单客户存量是 Spring；招标常写 Spring Boot。Solon 只作为「为何不用」写在文档，不进依赖。
5. **不内置代码生成器。** 新功能由 Agent 按 `AGENTS.md` 与方言约定直接写。
6. **不上 Quartz。** 需要定时用 Spring `@Scheduled`。

## 模块

三个 Java 模块，外加管理端：

```
XCRuoYi/
├── pom.xml                 父工程，版本只在这里改
├── xc-admin                启动 + 用户/角色/菜单/字典/日志 + WAR 入口
├── xc-framework            安全、Token、异常、AjaxResult、国密 SPI
├── xc-adapter-db           DbType、databaseId、达梦/金仓分页
├── xc-ui                   Vue3 管理端（Vite + Element Plus）
├── sql/mysql               对照用
├── sql/dm8                 达梦主线脚本
├── docker/
└── docs/
```

| 模块 | 谁改 | 说明 |
|---|---|---|
| `xc-admin` | 二次开发主要改 | 现场会微调用户、登录、菜单；新业务默认也写这里 |
| `xc-framework` | 少改 | 与具体 `SYS_USER` 表无关的权限底座 |
| `xc-adapter-db` | 少改 | 信创差异化：分页必须写死 `DbType` |

不要恢复 `xc-system`、`xc-quartz`、`xc-boot-web`、`xc-common`、`xc-adapter-crypto`。国密先放在 `xc-framework` 的 `CryptoProvider`；有密评单再拆不迟。

Java 包名：`com.xc.*`。不要新增 `com.ruoyi.*`。

分包按业务能力，不按 Entity/Mapper/Service 分层。系统功能示例：`com.xc.admin.system.user`（用户+登录）、`system.role`、`system.menu`。同一能力的类放在同一个包，不要再拆 `domain`/`service`。细则见根目录 `AGENTS.md`「包名与分包」。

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

## 安全组件

P0 沿用一套权限实现（当前为 Spring Security，禁止再引入 Sa-Token 并存）。国密不进默认登录链路，走 `com.xc.framework.crypto.CryptoProvider`，默认 `NoOpCryptoProvider`。
