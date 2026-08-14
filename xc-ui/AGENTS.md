# xc-ui · Agent 约定

管理端给**操作员**用：用户管理、部门管理、角色管理、菜单管理、字典管理、参数设置、日志管理；另有一级「系统监控」（在线用户、服务监控、缓存监控、缓存列表）。顶栏点名称进个人中心（查看本人资料、改密码），不要做成侧栏菜单。不要把达梦、驱动、SCHEMA、DbType、Redis 协议细节写进界面。不要加定时任务管理页。日志页用「查看 / 清理过期」，不要展示 CLOB 或 cron。参数设置放现场约定的运行时取值，不要和字典混用；不要预置注册开关。缓存清理只动本系统键前缀，不要提供清空整个缓存库。

## 目录

```
src/api        按业务对象一个文件（如 system/user.ts），不要按 list/form 再拆
src/layout     侧栏 + 顶栏，只有登录后的工作区
src/router     路由与 menus.ts（侧栏文案）
src/stores     pinia
src/views      一页一个业务对象：views/system/user/index.vue；个人中心在 views/profile/，不进侧栏
src/components 跨页壳子（如 AppIcon、IconSelect）；不要为单个页面再建 components/user/
```

和后端一样：按用户/部门/角色/菜单/参数分包，不要按「表格组件 / 表单组件 / API」拆目录。

## 加一个管理页

1. 在 `views/` 增加页面，文案用操作员语言
2. `router/index.ts` 注册路由
3. `router/menus.ts` 增加侧栏对照项（接通后台后侧栏以后端当前用户菜单为准）。个人中心这类「关于我」的页只注册路由，不要写进侧栏。
4. `api/` 增加接口，不要在页面里直接 axios

不要做在线代码生成页。开发依赖走 `.npmrc` 国内源，禁止境外 CDN。图标用已有的 `@element-plus/icons-vue`，不要再引 iconfont 或境外图标 CDN。

侧栏只有一级菜单设图标（工作台、系统管理这类顶层项）。二级及以下、按钮权限不要填 `ICON`，菜单表单也不提供选图标。页内操作按钮（查询、新增、删除）仍可用图标。

侧栏二级菜单名称尽量四个汉字（用户管理、部门管理、角色管理、菜单管理、字典管理、参数设置、日志管理、在线用户、服务监控、缓存监控、缓存列表），同一组不要 2 字和 4 字混排。路由 `meta.title`、`menus.ts` 与库里的 `MENU_NAME` 保持一致。一级目录同样优先四字（系统管理、系统监控）；工作台这种独立入口不必硬凑。按钮权限用「对象+动作」（用户新增），不要求四字。

## 列表页骨架（必抄）

新列表页照抄 `views/system/user/index.vue`，不要另起一套。

- 根节点：`el-card.page-card.page-list`，**不要** `#header`（顶栏已有页名；不要左边标题、右边新增、中间一条分割线）
- 工具栏：`page-toolbar`，左筛选/查询，右新增（或清理过期）
- 表格：包在 `page-table` 里，`el-table` 必须 `height="100%"`
- 分页：表格下面 `pager`，钉在卡片底，不要跟表格一起滚走
- 高度：卡片撑满顶栏以下剩余高度。禁止 `min-height: 360px` 当撑满，禁止 `calc(100vh - Npx)`，禁止内容区再出一条滚动条（只滚表体）
- 工作台 / 个人中心 / 无表格的页：只用 `page-card`，不要加 `page-list`

带 Tab 的列表（如日志）再加 `page-tabs`。细则见 [docs/frontend.md](../docs/frontend.md)。

## 弹窗

新增 / 修改等 `el-dialog` 标题下可以有分割线，但**不要贴到第一行表单项上**。Element Plus 2.6 把内边距写在对话框外壳上，正文默认没有上边距；只给 header 加 `border-bottom` 会和第一行重叠。

间距写在 `theme.scss`，不要每个弹窗自己补 padding：

- `.el-dialog__header`：`padding-bottom: 16px` + 底部分割线
- `.el-dialog__body`：`padding-top: 16px`

列表页卡片不要用这种标题分割线（见上方「不要 `#header`」）。

## 动画

动画用 `theme.scss` 里的 `--xc-motion-*`：布局 240ms，显隐 180ms，悬停 150ms，缓动 `cubic-bezier(0.4, 0, 0.2, 1)`。不要弹跳、不要超过 300ms 的布局动画、不要 `backdrop-filter`。细则见 [docs/frontend.md](../docs/frontend.md)。

## 登录

开发可用 `VITE_APP_MOCK_LOGIN=true` 在无后台时看布局。已接通达梦后保持 `false`，走 `/login`。
