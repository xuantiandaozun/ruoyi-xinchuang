# 达梦约定

达梦不是「换驱动的 MySQL」。实例、JDBC、表结构、应用 SQL 四层都按本文。兼容模式只给迁移客户当脚手架，不当本框架架构。

## 实例

建库时定死，有的以后改不了：

| 参数 | 本仓库默认 | 原因 |
|---|---|---|
| `CASE_SENSITIVE` | **0** | 为 1 时 `id`/`ID` 两列，MP 注解写错即「无效的列」 |
| `COMPATIBLE_MODE` | **0** | 4=MySQL、2=Oracle；只在迁库客户环境使用 |
| 字符长度 | 明确 `LENGTH_IN_CHAR` | 否则 `VARCHAR(50)` 可能是 50 字节 |

客户已是大小写敏感实例：使用加双引号的第二套脚本，不要在同一套 XML 里混两种风格。

应用禁止 `SYSDBA`。创建业务用户，SCHEMA 与用户同名（达梦是用户=模式，不是 MySQL database）。

## JDBC

```
驱动：现场安装目录 drivers/jdbc 下的 jar，与库同系列。
本机 Windows 开发包（2026-07-09）提供 `DmJdbcDriver8.jar`（JDK 8/11/17）。
类名：dm.jdbc.driver.DmDriver
URL ：jdbc:dm://host:5236?schema=业务SCHEMA&clobAsString=1&characterEncoding=utf-8
校验：SELECT 1 FROM DUAL
```

规则：

- 驱动小版本尽量与现场达梦一致；Maven 上随手一个旧包会导致自增主键返回失败、类型映射错误
- URL **必须** `schema=`，否则表「不存在」
- `compatibleMode=oracle|mysql` 是 JDBC 侧行为，与 `dm.ini` 的 `COMPATIBLE_MODE` 不是一回事
- CLOB 使用 `clobAsString=1`
- 连接池：Hikari 或高版本 Druid（`dbType=dm`）。老 Druid 报 `dbType not support`
- 不要对连接 `setReadOnly(true)`，除非已明确 JDBC oracle 兼容

仓库不提交达梦安装包。开发可用官方试用或客户自备实例。

## 表结构

```sql
CREATE TABLE SYS_USER (
  ID          BIGINT IDENTITY(1,1) PRIMARY KEY,
  USER_NAME   VARCHAR(64) NOT NULL,
  CREATE_TIME TIMESTAMP(0) DEFAULT SYSDATE
);
```

- 主键：`IDENTITY(1,1)`，不用 `AUTO_INCREMENT`，P0 不用序列
- 插入：`useGeneratedKeys=true`，INSERT 列不要带 ID
- `DATETIME` → `TIMESTAMP(0)`；`TEXT` → `CLOB`；`TINYINT` → `INT`
- 操作日志的请求参数、返回参数必须 CLOB，禁止 `VARCHAR(2000)`
- 列表接口不要把 CLOB 列查出来；详情再取全文。JDBC 使用 `clobAsString=1`
- 禁止反引号；关键字列名（`USER`、`LEVEL`、`COMMENT`、`FILE`、`PATH`、`ORDER`、`GROUP`）改名或加双引号
- 本仓库脚本已改名：`SYS_MENU.ROUTE_PATH`（路由地址）
- 脚本按 SCHEMA 执行；提供可重复导入或 drop+init
- 带 `DEL_FLAG` 的业务键（登录名、角色权限字符）唯一索引用 `CASE WHEN DEL_FLAG = '0' THEN 列 ELSE NULL END`，只约束未删除行；不要写成 `(列, DEL_FLAG)`
- **`main` 不用达梦专有能力做架构**（存储过程/包/触发器写业务、达梦作业、默认分区、全文检索、空间、对象类型、DBLINK、库级 TDE/审计）。这些以后单独开分支。主线只写达梦方言，业务规则留在 Java

脚本放 `sql/dm8/`，对照 MySQL 放 `sql/mysql/`，禁止只改 MySQL 文件冒充达梦。

## 分页

拦截器写死 `DbType.DM`。达梦 `getDatabaseProductName()` 常为 `DM DBMS`，自动探测会失败并退化成内存分页。

禁止 PageHelper（官方 FAQ：会拼 MySQL `LIMIT`，字符串转换出错）。

## 定时

不上 Quartz，不提供 QRTZ 脚本，也不建 `SYS_JOB`。需要定时用 Spring `@Scheduled`。

操作日志清理用 `xc-admin` 里的 `@Scheduled`，按 `xc.log.retain-days` 删除过期行。不要做读 `information_schema` 的代码生成器。

## 与业务代码的边界

`dm.jdbc`、驱动类名、SCHEMA 名只出现在 `xc-adapter-db` 与 `application-dm.yml`。`xc-admin` 里的业务 Service 只看见 Mapper。

## 本机执行 SQL

Agent 连本机达梦用业务用户，不用 SYSDBA。密码只从已忽略的 `application-local.yml` 读取，不要写进仓库或回复。

| 可直接执行 | 必须先得到批准 |
|---|---|
| `SELECT`、查表结构 | `DROP` / `TRUNCATE` |
| `COMMENT ON` | 无 WHERE 或整表 `DELETE` / `UPDATE` |
| 新建空表 | 删列、缩类型、改主键 |
| 加可空列 / 加索引 | `drop.sql`、重新导入会清空数据 |
| 加宽类型（如 `VARCHAR` → `CLOB`） | `SYSDBA`、建删用户、`GRANT`、改密码 |

判断不清当作危险，先说明影响再等批准。
