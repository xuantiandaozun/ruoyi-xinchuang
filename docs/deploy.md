# 部署

分三条路径。P0 必须打通前两条中的至少「开发机 Compose + 一次 Linux 冒烟」；麒麟真机可租云主机做一次。

## 1. 开发机（Windows / macOS）

- JDK：`D:\javajdk\jdk-11.0.19+7` 或同系列 Temurin 11
- 达梦：自备实例或后续提供的 Compose 服务
- 配置：`application-dm.yml`，URL 带 `schema=`
- 前端：Node 18，禁止境外 CDN

后端未落地前不要写「一键启动已可用」。落地后入口为仓库根目录 `docker/docker-compose.yml`。

## 2. Docker Compose（演示 / GitHub）

目标：`docker compose up -d` 后数分钟内打开登录页。

包含：达梦容器（合法镜像或文档说明「自备 DM」）+ 后端 + 前端/Nginx。

镜像 tag 写死，与支持矩阵一致。不把未授权达梦镜像写进仓库。提供两条路径：

- 试用/官方容器（若许可允许）
- 只起应用，`jdbc:dm://host.docker.internal:5236` 连已有库

## 3. 麒麟 V10

- 使用现场国产 JDK，不装 Oracle JDK
- 路径、权限按 Linux；验证码注意中文字体，缺字体会空白
- 防火墙端口、安全策略按现场
- ARM 鲲鹏标为验证中，直到 P2 单独发镜像

统信 UOS 见路线图 P1，不在 P0 承诺。

## jar 与 war

| 形态 | 用途 |
|---|---|
| `java -jar xc-admin.jar` | 默认、演示、无中间件要求的项目 |
| `xc-admin.war` | 排除内嵌 Tomcat，部署 TongWeb 7 |

WAR 入口在 `xc-admin` 的 `XcAdminApplication`（继承 `SpringBootServletInitializer`）。业务 Controller 不要 import Servlet。现场 TongWeb 版本与 Boot 线必须匹配：7 → 2.7；8 → `line-3`。

## 配置

敏感项（密码、license）走环境变量或 `application-local.yml`（已 gitignore）。示例配置里的口令必须是占位符。
