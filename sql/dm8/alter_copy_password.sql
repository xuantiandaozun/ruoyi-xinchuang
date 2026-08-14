-- 已有库：操作员文案「口令」改为「密码」。新库直接导入 xc_admin.sql，不必执行。

SET SCHEMA XC_ADMIN;

UPDATE SYS_MENU SET MENU_NAME = '重置密码'
WHERE PERMS = 'system:user:resetPwd' AND MENU_NAME = '重置口令';

UPDATE SYS_CONFIG SET CONFIG_NAME = '账号初始密码',
    REMARK = '新增用户未填写密码时使用'
WHERE CONFIG_KEY = 'sys.user.initPassword';

UPDATE SYS_USER SET REMARK = '默认管理员，请修改密码'
WHERE USER_ID = 1 AND REMARK = '默认管理员，请修改口令';
