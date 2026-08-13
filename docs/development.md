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

见 [architecture.md](architecture.md)。**没有代码生成器模块**；加功能读 `AGENTS.md` 后直接改 `xc-system`（或新模块）。

## 配置

- 本地覆盖：`application-local.yml`（已忽略）
- 不要提交真实密码、`license.dat`、达梦安装目录

## 前端

```bash
cd xc-ui
npm install
npm run dev
```

打开 http://localhost:5173 。开发骨架账号 `admin` / `admin123`。国产浏览器内核偏旧：不要用过新 CSS；不要境外 CDN。约定见 [frontend.md](frontend.md) 与 `xc-ui/AGENTS.md`。
