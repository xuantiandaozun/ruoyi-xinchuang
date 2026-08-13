# 架构

## 原则

1. 业务代码不绑 Tomcat、不绑 MySQL 方言、不绑 Oracle JDK。
2. 切换库只改 profile + SQL 脚本；切换中间件只改打包方式。
3. 适配层是仓库资产；CRUD 壳可替换。
4. 不采用 Solon：改造单客户存量是 Spring；招标常写 Spring Boot。Solon 只作为「为何不用」写在文档，不进依赖。
5. **不内置代码生成器。** 新模块由 Agent 按 `AGENTS.md` 与方言约定直接写，生成器页面在 AI 辅助开发下已经多余，还会把错误的 MySQL SQL 批量铺开。

## 目标模块

```
XCRuoYi/
├── pom.xml                 父工程，版本只在这里改
├── xc-admin                启动模块（jar / war）
├── xc-common               工具、异常、通用模型
├── xc-framework            安全、数据权限、配置
├── xc-system               用户角色菜单字典日志
├── xc-quartz               定时任务（达梦版 QRTZ 脚本）
├── xc-boot-web             Servlet/WAR/过滤器隔离层（便于升 Boot）
├── xc-adapter-db           DbType、databaseId、达梦/金仓函数封装
├── xc-adapter-crypto       国密 SPI（默认可替换实现）
├── xc-ui                   Vue3 管理端（Vite + Element Plus）
├── sql/mysql               对照用
├── sql/dm8                 达梦主线脚本
├── docker/
└── docs/
```

Java 包名：`com.xc.*`。不要新增 `com.ruoyi.*`。

未建模块前，不要把数据源、分页、方言散落到业务 Service 里。落地时优先建 `xc-adapter-db` 与 `xc-admin`。

## 运行时切分

```
xc-ui  →  xc-admin  →  xc-system / xc-quartz
                         ↓
                   xc-adapter-db  →  DM8 / 金仓 / MySQL对照
                         ↓
                   配置 profile：dm | kb | mysql
```

新增业务不要做「在线生成 Java/XML」。按 `docs/sql-dialect.md` 写 Mapper，分页走 `xc-adapter-db`。Agent 的上下文入口是根目录 `AGENTS.md`。前端加页入口是 `xc-ui/AGENTS.md`。

- `jar`：`spring-boot-starter-tomcat` 内嵌，给 GitHub 演示和一般项目
- `war`：排除 tomcat，主类继承 `SpringBootServletInitializer`，给 TongWeb 7（`javax`）

## 分页与 ORM

- 只用 MyBatis-Plus 分页拦截器
- 达梦：`new PaginationInnerInterceptor(DbType.DM)`，禁止自动探测
- 复杂 join / 数据权限：XML 中显式 count + 分页，仍禁止 `LIMIT`

## 双线升级

| 线 | Boot | JDK 编译 | 中间件 |
|---|---|---|---|
| `main` / `line-2.7` | 2.7.18 | release=11 | Tomcat / TongWeb 7 |
| `line-3` | 4.x | release=17 | TongWeb 8（jakarta） |

`javax` / `jakarta` 只允许出现在 `xc-boot-web`。业务 Controller 不直接依赖 Servlet API。升大版本 = 换该模块 + 换 MP starter 坐标。细节见 [upgrade.md](upgrade.md)。

## 安全组件

P0 沿用一套权限实现（Spring Security 或 Sa-Token，落地时二选一，禁止两套并存）。国密不进默认登录链路，走 `xc-adapter-crypto` 接口。
