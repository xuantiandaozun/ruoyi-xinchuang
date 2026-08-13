# sql/dm8

达梦 DM8 初始化与增量脚本。约定见 `docs/dameng.md`、`docs/sql-dialect.md`。

落地后建议文件：

- `xc_admin.sql` 建表 + 菜单权限字典初始化
- `quartz.sql` 达梦版 QRTZ
- `drop.sql` 可选，便于重复导入

不要把 MySQL 脚本改几个类型后直接放进来。应用用户与 SCHEMA 同名，脚本内指定模式。
