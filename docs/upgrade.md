# 升级策略

信创现场冻结版本的速度慢于 Spring 发版。升级闸门是国产 JDK 与中间件，不是 Maven 上有没有新包。

现状（2026-08）：Boot 2.7 OSS 已停更（最后 2.7.18，商业支持至 2029-06）；Boot 3.5 OSS 已停；当前 OSS 主线是 Boot 4.1（JDK 17+）。因此 **2.7 用于接现在的单，不能当唯一十年主线**。

## 闸门

```
国产 JDK 有对应 LTS
  → 东方通/宝兰德 支持对应 javax 或 jakarta
    → 达梦驱动 JDBC 匹配
      → 才能动 Spring Boot 大版本
        → 再换 MyBatis-Plus starter 坐标
```

| 现场 | Boot | JDK | MP |
|---|---|---|---|
| TongWeb 7 + 毕昇 8/11 | 2.7.18 | 8/11 | `mybatis-plus-boot-starter` |
| TongWeb 8 + 毕昇 17 | 4.1.x | 17 | `mybatis-plus-spring-boot4-starter` |
| 仅内嵌 Tomcat 且接受 JDK17 | 可上 4.1 | 17 | boot4 starter |

JDK 8 用 `mybatis-plus-jsqlparser-4.9`；JDK 11+ 用 `mybatis-plus-jsqlparser`。版本用 `mybatis-plus-bom` 统一，子模块不许私自写版本号。

## 双线

- `line-2.7` / 当前 `main`：只收安全相关依赖修复、达梦适配、业务缺陷
- `line-3`：JDK17 + Boot 4.x + jakarta，现场具备再切
- 达梦 SQL 两线共用

禁止在 `main` 上把 `java.release` 改为 17（会丢掉 TongWeb7 客户）。

## 三种升级分开做

### A. 补丁（可随时，一次一类）

1. 达梦驱动（跟现场库）
2. MP 3.5.x 补丁（starter 名不变）
3. 其它无 jakarta 变更的库

2.7 没有新的 OSS 补丁。该线靠缩小暴露面（内网、谨慎 Actuator）+ 扫描传递依赖。

### B. 先升 JDK、后升框架

1. 同一份 2.7 包在毕昇 11 上跑
2. 同一份 2.7 包在 JDK 17 上跑（2.7 支持到 21，代码可不动）
3. 麒麟 + 毕昇 17 冒烟后，才有资格做 C

开发机可用 `D:\javajdk\jdk-11.0.19+7`；验证 17 用 `D:\javajdk\jdk-17.0.7+7`。交付清单不得写 Temurin。

### C. Boot 大版本（一年最多一次）

本质：JDK≥17、`javax`→`jakarta`、换 MP starter。改 `xc-admin` 启动类 import、安全过滤器里的 Servlet 包名，以及父 POM。不要与达梦方言大改同一 PR。`javax`/`jakarta` 靠 `line-3` 分支隔离，不拆独立 Web 模块。

不推荐 2.7 → 3.5 再 4.1（3.x 已 OSS 停更）。新线直接评估 4.1。

## 工程约束

- 版本只出现在父 POM：`spring-boot.version`、`mybatis-plus.version`、`java.release`、`dm.jdbc.version`
- 业务 Controller / Service 不 import Servlet
- 启动类和安全过滤器可以依赖 Servlet；`javax`→`jakarta` 走 `line-3` 分支
- 一次 PR 不同时升 Boot + MP 大版本 + JDK release
- 客户合同锁定现场版本；跟开源 `main` 升级算新工作量

## 发版前清单

见 [support-matrix.md](support-matrix.md) 验证记录。过不了不成 tag。
