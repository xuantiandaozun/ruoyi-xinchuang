# xc-adapter-db

达梦 / 金仓 / MySQL 对照的方言与分页。业务模块禁止手写 LIMIT、IFNULL、FIND_IN_SET。

分页在 `MybatisPlusConfig` 按 `xc.db-type` 写死 `DbType`。
