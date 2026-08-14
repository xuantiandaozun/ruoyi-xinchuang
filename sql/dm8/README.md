# sql/dm8

达梦 DM8 初始化脚本。实例参数、JDBC 与主键约定见 [docs/dameng.md](../../docs/dameng.md)，方言见 [docs/sql-dialect.md](../../docs/sql-dialect.md)。

## 文件

| 文件 | 用途 |
|---|---|
| `xc_admin.sql` | 建表 + 用户 / 部门 / 角色 / 菜单 / 字典 / 参数等初始数据 |
| `alter_oper_log_clob.sql` | 已有库：操作日志入参/出参改为 CLOB |
| `alter_menu_icon_top_only.sql` | 已有库：下级菜单 ICON 清空，只留一级图标 |
| `alter_menu_name_four_chars.sql` | 已有库：二级菜单改为四个汉字（用户管理等） |
| `alter_menu_dept.sql` | 已有库：增加部门管理菜单 |
| `alter_menu_config.sql` | 已有库：增加参数设置菜单 |
| `alter_menu_monitor.sql` | 已有库：增加系统监控菜单（在线用户、服务监控、缓存监控、缓存列表） |
| `alter_config_prune.sql` | 已有库：去掉注册开关和演示参数 |
| `alter_copy_password.sql` | 已有库：菜单/参数文案「口令」改为「密码」 |
| `alter_uk_soft_delete.sql` | 已有库：登录名、角色权限字符只在未删除行中唯一 |
| `alter_menu_prune_unused.sql` | 已有库：去掉定时任务菜单、未接通的任务/通知字典，并删除 `SYS_JOB` / `SYS_JOB_LOG` / `SYS_NOTICE` |
| `drop.sql` | 删除本套业务表，便于清空后重新导入 |

不要把 MySQL 脚本改几个类型后放进来。不上 Quartz，不提供 QRTZ 脚本，也不建 `SYS_JOB`。

## 导入步骤

1. 用 SYSDBA 创建业务用户（与 SCHEMA 同名），密码换成现场值：

```sql
CREATE USER XC_ADMIN IDENTIFIED BY "请改成现场密码";
GRANT RESOURCE TO XC_ADMIN;
```

2. 用 `XC_ADMIN` 登录，执行 `xc_admin.sql`。脚本内已 `SET SCHEMA XC_ADMIN`。
3. JDBC URL 必须带 `schema=XC_ADMIN`，与 `application-dm.yml` 一致。
4. 需要重导时：先执行 `drop.sql`，再执行 `xc_admin.sql`。这会清空业务数据，Agent 不得自行执行，必须先得到批准。

对本机已有库跑变更脚本时：加宽类型、加列、加索引、只读查询可以直接执行；`DROP` / 整表清空 / 重导必须先问。细则见根目录 `AGENTS.md`「对本机达梦执行 SQL」。Windows 上不要把 UTF-8 脚本经 `disql` 标准输入灌库，中文会乱码；用 JDBC（URL 带 `characterEncoding=utf-8`）或达梦管理工具按 UTF-8 执行。

应用禁止使用 SYSDBA。仓库不提供达梦安装包或 license。

## 默认账号

导入后管理员为 `admin` / `admin123`，请立即修改。

## 与若依脚本的差异

达梦保留字已避开，Java 实体按下列列名映射：

| 表 | 列 | 含义 |
|---|---|---|
| `SYS_MENU` | `ROUTE_PATH` | 路由地址（不用 `PATH`） |
| `SYS_USER` | `PHONE_NUMBER` | 手机号 |

主键为 `IDENTITY(1,1)`。初始数据使用 `IDENTITY_INSERT` 写入稳定 ID。应用侧插入不要带主键列。
