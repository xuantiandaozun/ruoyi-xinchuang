# xc-ui · Agent 约定

管理端给**操作员**用：用户、角色、菜单、字典、日志。不要把达梦、驱动、SCHEMA、DbType 写进界面。不要加定时任务管理页。日志页用「查看 / 清理过期」，不要展示 CLOB 或 cron。

## 目录

```
src/api        按业务对象一个文件（如 system/user.ts），不要按 list/form 再拆
src/layout     侧栏 + 顶栏，只有登录后的工作区
src/router     路由与 menus.ts（侧栏文案）
src/stores     pinia
src/views      一页一个业务对象：views/system/user/index.vue
src/components 跨页壳子（如 AppIcon、IconSelect）；不要为单个页面再建 components/user/
```

和后端一样：按用户/角色/菜单分包，不要按「表格组件 / 表单组件 / API」拆目录。

## 加一个管理页

1. 在 `views/` 增加页面，文案用操作员语言
2. `router/index.ts` 注册路由
3. `router/menus.ts` 增加侧栏对照项（接通后台后侧栏以后端当前用户菜单为准）
4. `api/` 增加接口，不要在页面里直接 axios

不要做在线代码生成页。开发依赖走 `.npmrc` 国内源，禁止境外 CDN。图标用已有的 `@element-plus/icons-vue`，不要再引 iconfont 或境外图标 CDN。

侧栏只有一级菜单设图标（工作台、系统管理这类顶层项）。二级及以下、按钮权限不要填 `ICON`，菜单表单也不提供选图标。页内操作按钮（查询、新增、删除）仍可用图标。

列表页不要用 `el-card` 的 header 再写一遍页面名并把「新增」放右上角。顶栏已有当前页名称；筛选和主操作放在同一行工具栏（左查右增），下面直接是表格。细节见 [docs/frontend.md](../docs/frontend.md)。

动画用 `theme.scss` 里的 `--xc-motion-*`：布局 240ms，显隐 180ms，悬停 150ms，缓动 `cubic-bezier(0.4, 0, 0.2, 1)`。不要弹跳、不要超过 300ms 的布局动画、不要 `backdrop-filter`。细则见 [docs/frontend.md](../docs/frontend.md)。

## 登录

开发可用 `VITE_APP_MOCK_LOGIN=true` 在无后台时看布局。已接通达梦后保持 `false`，走 `/login`。
