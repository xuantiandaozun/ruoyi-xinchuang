# sql/dm8

达梦 DM8 初始化脚本。实例参数、JDBC 与主键约定见 [docs/dameng.md](../../docs/dameng.md)，方言见 [docs/sql-dialect.md](../../docs/sql-dialect.md)。

## 文件

| 文件 | 用途 |
|---|---|
| `xc_admin.sql` | 建表 + 用户 / 角色 / 菜单 / 字典等初始数据 |
| `drop.sql` | 删除本套业务表，便于清空后重新导入 |

不要把 MySQL 脚本改几个类型后放进来。不上 Quartz，不提供 QRTZ 脚本。`SYS_JOB` 表可留在脚本里，开源版不接任务管理。

## 导入步骤

1. 用 SYSDBA 创建业务用户（与 SCHEMA 同名），口令换成现场值：

```sql
CREATE USER XC_ADMIN IDENTIFIED BY "请改成现场口令";
GRANT RESOURCE TO XC_ADMIN;
```

2. 用 `XC_ADMIN` 登录，执行 `xc_admin.sql`。脚本内已 `SET SCHEMA XC_ADMIN`。
3. JDBC URL 必须带 `schema=XC_ADMIN`，与 `application-dm.yml` 一致。
4. 需要重导时：先执行 `drop.sql`，再执行 `xc_admin.sql`。

应用禁止使用 SYSDBA。仓库不提供达梦安装包或 license。

## 默认账号

导入后管理员为 `admin` / `admin123`，请立即修改。

## 与若依脚本的差异

达梦保留字已避开，Java 实体按下列列名映射：

| 表 | 列 | 含义 |
|---|---|---|
| `SYS_MENU` | `ROUTE_PATH` | 路由地址（不用 `PATH`） |
| `SYS_JOB` | `JOB_GROUP_NAME` | 任务组（不用 `GROUP`） |
| `SYS_USER` | `PHONE_NUMBER` | 手机号 |

主键为 `IDENTITY(1,1)`。初始数据使用 `IDENTITY_INSERT` 写入稳定 ID。应用侧插入不要带主键列。
