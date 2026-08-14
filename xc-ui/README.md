# xc-ui

Vue 3 + Vite + Element Plus 管理端，对接 `xc-admin`。

## 启动

```bash
cd xc-ui
npm install
npm run dev
```

浏览器打开 http://localhost:5173。

依赖走 `.npmrc` 国内源，不要引入境外 CDN。开发环境默认走真实登录（`VITE_APP_MOCK_LOGIN=false`），账号 `admin` / `admin123`。无后台时才把 mock 打开看界面骨架。

## 页面

操作员侧栏：工作台、系统管理（用户/部门/角色/菜单/字典/参数/日志）、系统监控（在线用户、服务监控、缓存监控、缓存列表）。后台接口接通前，系统管理列表显示空表。

结构说明见 [docs/frontend.md](../docs/frontend.md)。
