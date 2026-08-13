-- 已有库：侧栏只给一级菜单留图标，下级 ICON 清空。
-- 用业务用户 XC_ADMIN 执行。新库直接导入 xc_admin.sql，不必执行本脚本。

SET SCHEMA XC_ADMIN;

UPDATE SYS_MENU SET ICON = '' WHERE PARENT_ID <> 0;
