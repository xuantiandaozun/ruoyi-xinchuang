-- 已有库：去掉未接通功能的菜单、字典，以及 SYS_JOB / SYS_JOB_LOG / SYS_NOTICE。
-- 用业务用户 XC_ADMIN 执行，不要用 SYSDBA。
-- 新库直接导入 xc_admin.sql，不必执行本脚本。
-- 本机已执行过菜单/字典清理的库，只需再跑文末 DROP TABLE。

SET SCHEMA XC_ADMIN;

DELETE FROM SYS_ROLE_MENU
WHERE MENU_ID IN (
    SELECT MENU_ID FROM SYS_MENU
    WHERE MENU_ID = 105
       OR PARENT_ID = 105
       OR COMPONENT = 'system/job/index'
       OR PERMS LIKE 'monitor:job:%'
);

DELETE FROM SYS_MENU
WHERE PARENT_ID = 105
   OR PERMS LIKE 'monitor:job:%';

DELETE FROM SYS_MENU
WHERE MENU_ID = 105
   OR COMPONENT = 'system/job/index';

DELETE FROM SYS_DICT_DATA
WHERE DICT_TYPE IN ('sys_job_status', 'sys_job_group', 'sys_notice_type', 'sys_notice_status');

DELETE FROM SYS_DICT_TYPE
WHERE DICT_TYPE IN ('sys_job_status', 'sys_job_group', 'sys_notice_type', 'sys_notice_status');

DROP TABLE IF EXISTS SYS_JOB_LOG;
DROP TABLE IF EXISTS SYS_JOB;
DROP TABLE IF EXISTS SYS_NOTICE;
