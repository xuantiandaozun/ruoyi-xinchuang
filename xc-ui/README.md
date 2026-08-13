# xc-ui

Vue 3 + Vite + Element Plus 管理端，对接 `xc-admin`。

## 启动

```bash
cd xc-ui
npm install
npm run dev
```

浏览器打开 http://localhost:5173 。开发环境可用 `admin` / `admin123` 进入界面骨架（`VITE_APP_MOCK_LOGIN=true`）。

依赖走 `.npmrc` 国内源。不要引入境外 CDN。

## 结构

见 [AGENTS.md](AGENTS.md)。页面给操作员看：工作台、用户、角色、菜单、字典、日志、定时任务。系统管理列表在后台接口接通前显示空表，不假装已有数据。
