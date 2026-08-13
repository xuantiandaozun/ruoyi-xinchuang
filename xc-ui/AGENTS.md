# xc-ui · Agent 约定

管理端给**操作员**用：用户、角色、菜单、字典、日志、定时任务。不要把达梦、驱动、SCHEMA、DbType 写进界面。

## 目录

```
src/api        请求与接口，响应形状为 { code, msg, data }
src/layout     侧栏 + 顶栏，只有登录后的工作区
src/router     路由与 menus.ts（侧栏文案）
src/stores     pinia
src/views      一页一个业务对象
src/components 跨页壳子（如 PendingTablePage）
```

## 加一个管理页

1. 在 `views/` 增加页面，文案用操作员语言
2. `router/index.ts` 注册路由
3. `router/menus.ts` 增加侧栏项
4. `api/` 增加接口，不要在页面里直接 axios

不要做在线代码生成页。开发依赖走 `.npmrc` 国内源，禁止境外 CDN。

## 登录

开发可用 `VITE_APP_MOCK_LOGIN=true`（admin / admin123）看布局。生产必须关 mock，走 `/login`。
