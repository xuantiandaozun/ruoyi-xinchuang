# 开发环境

## JDK

| 用途 | 路径（本仓库维护者） | 是否可写进交付 |
|---|---|---|
| 日常开发 | `D:\javajdk\jdk-11.0.19+7`（Temurin 11） | 否 |
| 验证 Boot2 在 17 上能跑 | `D:\javajdk\jdk-17.0.7+7` | 否 |
| 交付 / 麒麟 | 毕昇、Dragonwell、麒麟 JDK | 是 |

`JAVA_HOME` 指向 JDK 11。Maven：`maven.compiler.release=11`。

额外用 JDK 8（`D:\javajdk\jdk-8`）做兼容抽查时，不得使用 11+ API。

## 开始干活

1. 读根目录 [AGENTS.md](../AGENTS.md)
2. 范围是否在 [roadmap.md](roadmap.md) 当前阶段
3. 动 SQL / 分页先读 [dameng.md](dameng.md)、[sql-dialect.md](sql-dialect.md)
4. 改完更新 [support-matrix.md](support-matrix.md)（若涉及版本或验证）

## 目录（落地后）

见 [architecture.md](architecture.md)。**没有代码生成器模块**；加功能读 `AGENTS.md` 后直接改 `xc-admin`（大业务再新建模块）。

## 配置

- 本地覆盖：`xc-admin/application-local.yml`（已忽略）。`profiles.active` 必须是 `dm,local`（`local` 在后），否则 `application-dm.yml` 里的占位口令会盖掉本机配置
- classpath 里的 `application-local.yml` 只负责 import 上述文件，不要把真实密码写进去
- 达梦驱动：本机 `D:\dmdbms\drivers\jdbc\DmJdbcDriver8.jar`（POM `dm.home`，不要提交 jar）
- 会话默认连本机 Redis 协议服务；口令写在已忽略的 `application-local.yml`。没有缓存时显式 `xc.token.store=memory`。键前缀默认 `xc:`（`xc.token.redis.key-prefix`），避免和同实例上其它若依会话撞车
- 操作日志：`xc.log.retain-days`（默认 90）、`xc.log.cleanup-cron`、`xc.log.max-body-chars`。会改数据的接口必须 `@OperLog`，入参出参落 CLOB
- 对本机达梦执行 SQL：不危险的可以直接跑；会丢数据的必须先得到批准。见 [dameng.md](dameng.md)「本机执行 SQL」
- 不要提交真实密码、`license.dat`、达梦安装目录

## 前端

```bash
cd xc-ui
npm install
npm run dev
```

打开 http://localhost:5173 。默认管理员 `admin` / `admin123`（脚本导入后的账号，登录后请改口令）。国产浏览器内核偏旧：不要用过新 CSS；不要境外 CDN。约定见 [frontend.md](frontend.md) 与 `xc-ui/AGENTS.md`。
