# 管理端前端

给操作员用的界面。技术实现在 `xc-ui/`，约定在 `xc-ui/AGENTS.md`。

## 操作员看到什么

登录后进入**工作台**，再进系统管理里的具体对象：用户、角色、菜单、字典、日志。侧栏按当前账号已授权的菜单显示，不出现达梦、驱动、SCHEMA。没有定时任务管理页。

日志页：列表看谁在什么时候做了什么；点「查看」看该次请求和返回内容。过期记录按系统保留天数自动清理，也可手动「清理过期」。不要在界面上写 CLOB、cron、驱动类名。

## 技术

| 项 | 选择 |
|---|---|
| 框架 | Vue 3.4 + Vite 5 + TypeScript |
| UI | Element Plus（中文包） |
| 状态 | Pinia |
| 请求 | axios，约定 `{ code, msg, data }` |
| 源 | `.npmrc` → npmmirror，禁止境外 CDN |
| 构建目标 | `es2018`，照顾国产浏览器内核 |

没有代码生成页。新页面按 `xc-ui/AGENTS.md` 加路由和侧栏。

开发：`cd xc-ui && npm install && npm run dev` → http://localhost:5173  
默认管理员：`admin` / `admin123`（达梦脚本导入后的账号）。`VITE_APP_MOCK_LOGIN` 仅作无后台时的界面骨架，接通真实登录后保持 `false`。
