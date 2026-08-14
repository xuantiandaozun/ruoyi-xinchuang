-- 已有库：去掉注册开关和演示用对接地址 / 功能开关，只保留账号初始口令。
-- 已执行过 alter_menu_config.sql 的库补跑本脚本。新库直接导入 xc_admin.sql，不必执行。

SET SCHEMA XC_ADMIN;

UPDATE SYS_CONFIG SET CONFIG_NAME = '账号初始口令', CONFIG_TYPE = 'Y',
    REMARK = '新增用户未填写口令时使用'
WHERE CONFIG_KEY = 'sys.user.initPassword';

DELETE FROM SYS_CONFIG
WHERE CONFIG_KEY IN (
    'sys.account.registerUser',
    'demo.api.baseUrl',
    'demo.feature.enabled',
    'sys.index.skinName',
    'sys.index.sideTheme'
);
