# 支持矩阵

只写实际验证过的组合。「进行中」不得在 README 首页画成已支持。每次发版对照本表更新日期。

最后更新：2026-08-14（本机 DM8 登录、权限、列表分页、管理页已点验；演示 GIF 已出。麒麟 / Compose 不作为开源 P0）

## 开箱配置（P0 目标）

| 组件 | 版本 | 状态 |
|---|---|---|
| Spring Boot | 2.7.18 | 基线已锁定 |
| JDK 编译 | 11（`release=11`） | 基线已锁定 |
| 开发 JDK 示例 | Eclipse Temurin 11.0.19（`D:\javajdk\jdk-11.0.19+7`） | 仅开发 |
| MyBatis-Plus | 3.5.x + `mybatis-plus-boot-starter` | 基线已锁定 |
| 分页 | `PaginationInnerInterceptor(DbType.DM)` | 本机达梦列表分页已点验 |
| 前端 | Vue 3 + Element Plus + Node 18 | 基线已锁定 |
| 鉴权 | Sa-Token 1.39.0 | 本机已验证（未登录 `401`，登录后装入权限） |
| 达梦 | DM8 开发版 `20260709`（Windows x86_64，本机 `D:\dmdbms`） | 本机登录与管理页已验证 |
| JDBC | 与库同系列；本机为 `DmJdbcDriver8.jar`（该安装包无 Driver18） | 本机已验证 |
| 操作系统（演示） | Docker 内 Linux x86_64 | 待验证 |
| 操作系统（信创） | 麒麟 V10 SP3 x86_64 | 待验证 |

## 交付可切换（有要求再换，代码预留）

| 组件 | 目标 | 状态 |
|---|---|---|
| JDK | 毕昇 11 / Dragonwell 11 / 麒麟 JDK 11 | 待验证 |
| 应用服务器 | 东方通 TongWeb 7（war / `javax`） | 工程预留 |
| 反向代理 | Nginx；严项目换 TongHttpServer 等 | 文档预留 |
| 缓存 | 默认 Redis 协议；无缓存时显式 `xc.token.store=memory`；键前缀默认 `xc:` | 本机 Redis 会话已验证（键前缀 `xc:`） |
| 国密 | SM2/SM3/SM4 SPI | 未开始 |

## 后续线

| 组合 | 状态 |
|---|---|
| 人大金仓 KingbaseES + `DbType.KINGBASE_ES` | P1 |
| 统信 UOS | P1 |
| 鲲鹏 / 飞腾 ARM | P2 |
| JDK 17 + Boot 4.x + TongWeb 8（`line-3`） | P2 实验 |
| Spring Boot 3.x | 不作为新主线（OSS 已停更，过渡价值低） |
| Solon | 不支持 |
| PageHelper | 不支持 |
| JPA | 不支持 |

## 达梦实例约定（与脚本绑定）

| 参数 | 开源脚本假设 | 说明 |
|---|---|---|
| `CASE_SENSITIVE` | 0（不敏感） | 敏感实例走第二套加引号脚本，不混用 |
| `COMPATIBLE_MODE` | 0（新库） | 从 MySQL 迁可临时 4，从 Oracle 迁 2；框架不依赖兼容模式 |
| 应用账号 | 业务用户 = SCHEMA，不用 SYSDBA | 见 [dameng.md](dameng.md) |
| 操作日志大字段 | `SYS_OPER_LOG.OPER_PARAM` / `JSON_RESULT` 为 CLOB | 已有库执行 `sql/dm8/alter_oper_log_clob.sql`；列表不查这两列 |

## 验证记录

发版前至少留下：

1. 干净 DM8 导入 `sql/dm8/` 的日志
2. 登录 + 用户 CRUD + 角色授权 + 字典 + 日志
3. 列表分页：达梦上 `pageSize` / 翻页条数正确，且不出现 MySQL `LIMIT` 报错
4. README 演示 GIF 能打开

麒麟真机、Docker Compose 不作为开源发版条件。

表格：

| 日期 | 组合 | 结果 | 记录人 |
|---|---|---|---|
| 2026-08-13 | Windows 10 + Temurin 11.0.19 + DM8 `20260709` + `DmJdbcDriver8` | 导入 `sql/dm8/` 后 `/login` `/logout` `/profile` 通过 | 本机 |
| 2026-08-14 | 同上 + Redis 会话 + `xc-ui` | 未登录 `401`；`admin` 登录后用户/部门/角色/菜单/字典/参数/日志/监控接口成功；列表分页（含翻页）正确；管理端工作台与用户页可打开；`docs/images/demo.gif` 已嵌入 README | 本机 |
