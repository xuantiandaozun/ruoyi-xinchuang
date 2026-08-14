# 管理端前端

给操作员用的界面。技术实现在 `xc-ui/`，约定在 `xc-ui/AGENTS.md`。

## 操作员看到什么

登录后进入**工作台**，再进系统管理里的具体对象：用户管理、部门管理、角色管理、菜单管理、字典管理、参数设置、日志管理；或进入系统监控：在线用户、服务监控、缓存监控、缓存列表。顶栏点自己的名称进入**个人中心**，查看本人资料、改名称和联系方式、改自己的密码（改完后需重新登录）。部门和角色由管理员分配，本人不能改。侧栏按当前账号已授权的菜单显示，不出现达梦、驱动、SCHEMA。非系统管理员看不到系统管理员账号和角色，给别人勾选菜单时也只能勾自己已被授权的项。没有定时任务管理页。个人中心不进侧栏。

侧栏二级菜单名称尽量四个汉字，同一组不要长短混排；顶栏标题与菜单名一致。一级目录优先四字（系统管理、系统监控）；工作台不必硬凑。按钮权限仍用「对象+动作」。

日志页：列表看谁在什么时候做了什么；点「查看」看该次请求和返回内容。过期记录按系统保留天数自动清理，也可手动「清理过期」。不要在界面上写 CLOB、cron、驱动类名。

参数设置：现场约定的运行时取值。字典是下拉的固定选项，不要把开关和接口地址写进字典。键名给程序读，名称和说明给操作员看。密码类键名在列表里显示为掩码。开源版不预置注册开关。

系统监控：在线用户可按账号查找并强退（不能强退自己）；服务监控看本机与当前服务占用；缓存监控看是否接通与占用；缓存列表可查看、删除本系统写入的键，也可清理本系统缓存（会让所有人重新登录）。不要在界面写 Redis、MXBean、键前缀配置名。无外部缓存时说明「当前未使用外部缓存」。

## 技术

| 项 | 选择 |
|---|---|
| 框架 | Vue 3.4 + Vite 5 + TypeScript |
| UI | Element Plus（中文包） |
| 状态 | Pinia |
| 请求 | axios，约定 `{ code, msg, data }` |
| 源 | `.npmrc` → npmmirror，禁止境外 CDN |
| 图标 | `@element-plus/icons-vue`。侧栏只给一级菜单设图标（存组件名如 `Setting`）；下级不设。若依旧名（`system`、`dashboard`）前端会映射 |
| 构建目标 | `es2018`，照顾国产浏览器内核 |

没有代码生成页。新页面按 `xc-ui/AGENTS.md` 加路由和侧栏。

## 列表页

顶栏已经显示当前页名称。卡片里不要再写一遍「用户管理 / 角色管理」，也不要把「新增」放进卡片 header——那会多出一条分割线，把主操作和表格拆开，看起来像套 CRUD 模板。

从上到下：筛选 → 表格。查询条件少时，筛选和主操作同一行：左边查，右边新增。日志这种没有「新增」的页，危险操作（清理过期）仍放这一行右侧。工作台和个人中心不是列表，不要套这套工具栏。

新列表页照抄 `xc-ui/src/views/system/user/index.vue`：

```vue
<el-card class="page-card page-list" shadow="never">
  <div class="page-toolbar">
    <el-form class="page-toolbar__filters" ...>查询</el-form>
    <div class="page-toolbar__actions">
      <el-button type="primary">新增</el-button>
    </div>
  </div>
  <div class="page-table">
    <el-table height="100%" ... />
  </div>
  <div class="pager">
    <el-pagination ... />
  </div>
</el-card>
```

| 该用 | 不要 |
|---|---|
| `page-card page-list` 撑满顶栏以下 | `#header` 再写页面名；左边标题 + 右边新增 + 分割线 |
| `page-table` + `height="100%"`，只滚表体 | 整页第二条滚动条；表格高度跟行数走、底下留灰 |
| `pager` 钉在卡片底 | `calc(100vh - Npx)`、`min-height: 360px` 当撑满 |
| 无表格的页只用 `page-card` | 工作台套 `page-list` / 工具栏 |

高度靠现有 flex（`layout-content` → `page-card` → `page-table`），不要每个页面自己算视口。带 Tab 时加 `page-tabs`（见日志页）。

## 弹窗

新增 / 修改对话框标题下可以有分割线，用来把「这是哪次操作」和表单分开。列表页卡片不要用这种线。

Element Plus 2.6 的内边距在对话框外壳上，正文没有上边距。只给 `.el-dialog__header` 加底边，分割线会贴住甚至叠到第一行输入框。间距统一写在 `xc-ui/src/assets/styles/theme.scss`，不要每个弹窗再写一遍：

- `.el-dialog__header`：`padding-bottom: 16px`，再画底边
- `.el-dialog__body`：`padding-top: 16px`

## 视觉

主题是**墨蓝**（主色 `#1e5f8a`），侧栏深墨 `#0c1a2b`。不要用 Element 默认蓝，不要铜金/土黄方块当 logo，也不要把国旗、国徽、达梦、驱动类名做进界面。

Logo：生成后保存为 `xc-ui/public/logo.png`（正方形、透明底，建议 512×512）。登录页和侧栏会自动用；没有该文件时显示自带墨蓝小标。

登录页左侧自带山水廊庑插画。若要换成 AI 生成图：导出 PNG，放到 `xc-ui/public/login-hero.png`（竖构图，约 1200×1600），刷新即可叠在左侧；没有该文件时仍显示自带插画。提示词见实现时的交付说明，不要把境外 CDN 图链进页面。

## 动画

管理端动画要克制，照顾国产浏览器，不要弹跳、不要循环装饰动画、不要超过 300ms 的布局动画。

| 用途 | 时长 | 缓动 | 改什么 |
|---|---|---|---|
| 侧栏收起/展开 | 240ms | `cubic-bezier(0.4, 0, 0.2, 1)` | `width`；标题用 `opacity` |
| 颜色、边框、悬停 | 150ms | 同上 | `color` / `background` / `border-color`；位移不超过 2px |
| 显隐 | 180ms | 同上 | `opacity` |
| 对话框、下拉 | 跟 Element Plus，已把 `--el-transition-duration` 收到 200ms | | 不要另写一套 |

令牌在 `theme.scss`：`--xc-motion-fast` / `--xc-motion-base` / `--xc-motion-layout` / `--xc-motion-ease`。新交互先用这些，不要随手写 `0.3s linear`。不要用 `backdrop-filter`、View Transitions、弹簧动画。

开发：`cd xc-ui && npm install && npm run dev` → http://localhost:5173  
默认管理员：`admin` / `admin123`（达梦脚本导入后的账号）。`VITE_APP_MOCK_LOGIN` 仅作无后台时的界面骨架，接通真实登录后保持 `false`。
