# SQL 方言

业务模块禁止出现下表左列。统一走 `xc-adapter-db` 封装或 `databaseId` 分支。

## 对照

| 禁止（MySQL / 若依常见） | 达梦 |
|---|---|
| `LIMIT x,y` | 禁止手写；走 MP 分页拦截器 |
| `IFNULL(a,b)` | `NVL(a,b)` |
| `FIND_IN_SET(a,b)` | `INSTR(',' \|\| b \|\| ',', ',' \|\| a \|\| ',') > 0`（封装，勿复制粘贴散落） |
| `GROUP_CONCAT` | `LISTAGG` 或按版本封装，禁止直接 WM_CONCAT 而不测 |
| `DATE_FORMAT` | `TO_CHAR` |
| `NOW()` | `SYSDATE` / `SYSTIMESTAMP` |
| `CONCAT(a,b)` | `a \|\| b` |
| 反引号 `` ` `` | 去掉；必要时双引号 |
| `SELECT` 列不在 `GROUP BY` | 达梦更严，改 SQL，不要靠改库参数掩盖 |

## databaseId

无法写成公共 SQL 时，在 XML 使用：

- `databaseId="dm"`
- `databaseId="kb"`（P1）
- `databaseId="mysql"`（对照/开发）

同一条业务语句三套分支可以；禁止在 `dm` 分支里继续写 `LIMIT`。

## 分页

```java
PaginationInnerInterceptor interceptor = new PaginationInnerInterceptor(DbType.DM);
interceptor.setMaxLimit(1000L);
```

- 达梦 profile 必须 `DbType.DM`
- 金仓 profile 必须 `DbType.KINGBASE_ES`
- 禁止 `new PaginationInnerInterceptor()` 无参靠探测

复杂列表（多表、数据权限）可在 XML 写 count + 分页语句，仍走达梦语法。

## 数据权限

若依常用 `FIND_IN_SET` 处理祖级。封装为适配层函数（例如 `DbFuncs.inSet`），按当前 `DbType` 生成。不要在每个 Mapper 复制 INSTR 表达式。
