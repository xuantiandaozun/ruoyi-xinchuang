# 踩坑清单

只记录本项目验证过或达梦官方 FAQ 已定性、且会影响本框架的问题。新坑先复现，再写「现象 / 原因 / 处理 / 是否改文档」。

## 分页

| 现象 | 原因 | 处理 |
|---|---|---|
| `字符串转换出错`，SQL 含 `LIMIT 1,2` | PageHelper 按 MySQL 拼分页 | **禁止 PageHelper**，用 MP `DbType.DM` |
| 大表内存飙高、分页无效 | 未指定 DbType，产品名 `DM DBMS` 探测失败，内存分页 | 写死 `PaginationInnerInterceptor(DbType.DM)` |

## 驱动与主键

| 现象 | 原因 | 处理 |
|---|---|---|
| insert 拿不到自增 ID | 驱动与库版本差太远，或 Windows/Linux 驱动混用不当 | 用现场 `drivers/jdbc` 下的 jar（本机开发为 `DmJdbcDriver8.jar`） |
| `仅当指定列列表且 IDENTITY_INSERT 为 ON` | INSERT 带了自增列 | 实体插入不写 ID |
| 方法未实现 / 无效列类型（Boot3 场景） | JDBC 规范与旧驱动 | `line-2.7` 避开；`line-3` 必须新驱动 |

## SCHEMA 与大小写

| 现象 | 原因 | 处理 |
|---|---|---|
| 表或对象不存在 | URL 无 `schema=`，连到默认模式 | JDBC 指定 schema，应用用户=模式 |
| MP「无效的列」 | 实例 `CASE_SENSITIVE=1`，注解 `id` vs 列 `ID` | 默认脚本假设不敏感；敏感库用引号脚本 |
| 列名大小写与 SQL 不一致 | 驱动返回列名策略 | 需要时 URL `genKeyNameCase`；框架侧显式映射 |

## SQL

| 现象 | 原因 | 处理 |
|---|---|---|
| 不是 group by 表达式 | 达梦 GROUP BY 更严 | 改 SQL，见方言文档 |
| CLOB 列表接口异常 | 当成流取出 | `clobAsString=1` |
| 操作日志入参被截断 | `OPER_PARAM` / `JSON_RESULT` 用了 `VARCHAR(2000)` | 改为 CLOB；已有库执行 `sql/dm8/alter_oper_log_clob.sql` |
| 操作日志列表变慢或内存高 | 分页把 CLOB 全文查出来 | 列表排除 `OPER_PARAM`、`JSON_RESULT`，详情再取 |
| 只读事务里修改数据 | `setReadOnly(true)` 与兼容模式 | 应用不要随意只读连接 |
| 软删用户后无法再建同名账号 | `UK_SYS_USER_NAME` 只建在 `USER_NAME` 上；自定义 COUNT 又未带 `DEL_FLAG` | 唯一索引用 `CASE WHEN DEL_FLAG = '0' THEN USER_NAME END`；判断也只查未删除行。不要用 `(USER_NAME, DEL_FLAG)`，同一账号只能软删一次。已有库执行 `sql/dm8/alter_uk_soft_delete.sql` |

## 本机配置加载

| 现象 | 原因 | 处理 |
|---|---|---|
| 达梦报「用户名或密码错误」，本机 `application-local.yml` 明明写对了 | `application.yml` 里 `spring.config.import` 早于 `application-dm.yml`，后者的 `${DM_PASSWORD:changeit}` 把本机密码盖掉 | 把 `local` 放在 `dm` 后面；classpath 的 `application-local.yml` 只 import 仓库外密码文件 |

## 会话缓存

| 现象 | 原因 | 处理 |
|---|---|---|
| 登录 500，`SerializationException` / `missing type id property '@class'`，堆栈在 `SaTokenDaoRedisJackson.getObject` | 本机 Redis 0 号库里有其它若依 / Sa-Token 留下的会话（JSON 无 `@class`，或 `login_user_key` 那套旧结构）。默认 `token-name=Authorization` 会读到对方 `userId=1` 的账号会话 | 会话键默认加 `xc:`（`xc.token.redis.key-prefix`）。不必清空整个 Redis。读到无法反序列化的值会清掉本前缀下的坏键，按未登录重新写 |

## 运行环境

| 现象 | 原因 | 处理 |
|---|---|---|
| 麒麟验证码空白 | 缺中文字体 | 部署文档安装字体 |
| Druid `dbType not support` | 组件过旧 | 升级 Druid 或改 Hikari |
| 连接池空闲失效 | 未配探测语句 | `SELECT 1 FROM DUAL` |

## 登记模板

```
### YYYY-MM-DD 标题
- 环境：DM x.x / 驱动 x.x / JDK / OS
- 现象：
- 原因：
- 处理：
- 文档同步：support-matrix / dameng / dialect（删去未改项）
```
