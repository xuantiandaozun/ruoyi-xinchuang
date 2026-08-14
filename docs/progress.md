# 开发进度

本文是**当前做到哪**的唯一清单。[路线图](roadmap.md) 写目标与验收；本文写完成情况。做完一块就改这里，不要另开一份进度表。

最后更新：2026-08-14

## 现在处于哪

**M1 已完成。本机 DM8 已导入脚本，真实 `/login` 已接通。用户 / 部门 / 角色 / 菜单 / 字典 / 参数 / 日志 / 系统监控 / 个人中心 前后端已接通（代码完成，待用本机后台点一遍）。P0 剩余：Docker 一键起、麒麟冒烟、演示 GIF。**

远程：https://github.com/xuantiandaozun/ruoyi-xinchuang （`main`）

## P0 清单

| 项 | 状态 | 说明 |
|---|---|---|
| 仓库 / LICENSE / NOTICE / GitHub | 完成 | `ruoyi-xinchuang` 公开库 |
| 文档与 Agent 约定 | 完成 | `docs/`、`AGENTS.md`、`.cursor/rules/` |
| 后端模块 | 完成 | `xc-admin` / `xc-framework` / `xc-adapter-db`；无 Quartz、无独立 system 模块 |
| 分页拦截器写死 DbType | 完成（代码） | `xc-adapter-db`；列表物理分页尚未用真库 SQL 核对 |
| 管理端前端骨架 | 完成 | 登录分栏重做；主题改为墨蓝；侧栏仅一级菜单有图标；列表页去掉卡片头；卡片撑满剩余高度，表体内部滚动、分页钉底 |
| `sql/dm8/` 初始化脚本 | 完成 | 本机 DM8 已导入；用户、部门、角色、菜单、字典、参数及关联表；二级菜单名已改为四字；已有库用 `alter_menu_dept.sql` / `alter_menu_config.sql` / `alter_menu_monitor.sql` 补菜单 |
| 达梦连通与登录 | 完成 | 本机 `DmJdbcDriver8`；`/login` `/logout` `/profile` 查库；Redis 会话键加 `xc:` 前缀，避免读到其它若依旧会话 |
| 用户 / 部门 / 角色 / 菜单 / 字典 / 参数 / 日志 / 监控 | 完成（代码） | 写在 `xc-admin`；管理端已接真接口；操作日志记请求/返回（CLOB）；密码类参数列表脱敏；按 `xc.log.retain-days` 定时清理过期记录；角色改菜单回显只勾叶子，避免父节点联动全选；系统监控含在线用户强退、服务占用、本系统缓存查看/清理（只动键前缀，禁止整库清空）；顶栏个人中心可看本人资料、改名称/联系方式、改自己的密码（改完踢掉该账号全部会话）；待本机点验 |
| 权限落地 / Sa-Token | 完成（代码） | 鉴权改 Sa-Token；登录装入角色权限；接口按权限标识拦截；侧栏按当前用户菜单；会话默认 Redis 协议，无缓存时显式 `memory` |
| Docker Compose 一键起 | 未开始 | |
| 麒麟冒烟 | 未开始 | |
| 演示 GIF | 未开始 | |
| 定时任务 / Quartz | 已砍 | 不上 Quartz；操作日志清理用 Spring `@Scheduled` |

## 下一件（只做这一件）

本机启动后台与 `xc-ui`，用 `admin` 把用户/部门/角色/菜单/字典/参数/日志/系统监控/个人中心各走一遍（含分页、改自己的密码）。通过后再做 Docker Compose 一键起。

## 里程碑

| 阶段 | 状态 |
|---|---|
| M1 立项：仓库与文档 | 完成 |
| M2 MVP：达梦可登录 + Compose | 进行中（本机可登录，Compose 未做） |
| M3 上架：内容 / 闲鱼 | 未开始 |
| M4 首单 | 未开始 |
| M5 放大 | 未开始 |

P1 及以后见 [roadmap.md](roadmap.md)，未进入前不在本表展开。

## 更新规则

- 完成、卡住、砍掉某项：改本表日期和状态
- 版本是否「已验证」：改 [support-matrix.md](support-matrix.md)，不要只改本文
- Agent 收工前检查本表是否仍真实
