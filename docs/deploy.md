# 部署

开源 P0 路径是开发机自备达梦 + `java -jar`。不提供 Docker Compose。麒麟 / 统信真机有现场再写。

## 1. 开发机（Windows / macOS）

- JDK：`D:\javajdk\jdk-11.0.19+7` 或同系列 Temurin 11
- 达梦：自备实例，不要指望仓库附带镜像
- 配置：`application-dm.yml`，URL 带 `schema=`
- 前端：Node 18，禁止境外 CDN

入口见仓库根目录 README：`mvn` 打包后 `java -jar`，`xc-ui` 用 `npm run dev`。

## 2. jar 与 war

| 形态 | 用途 |
|---|---|
| `java -jar xc-admin.jar` | 默认、演示、无中间件要求的项目 |
| `xc-admin.war` | 排除内嵌 Tomcat，部署 TongWeb 7 |

WAR 入口在 `xc-admin` 的 `XcAdminApplication`（继承 `SpringBootServletInitializer`）。业务 Controller 不要 import Servlet。现场 TongWeb 版本与 Boot 线必须匹配：7 → 2.7；8 → `line-3`。

## 3. 现场国产 OS（有单再做）

麒麟 V10、统信 UOS 不在开源 P0 验收里。真机时：

- 使用现场国产 JDK，不装 Oracle JDK
- 路径、权限按 Linux；验证码注意中文字体，缺字体会空白
- 防火墙端口、安全策略按现场
- ARM 鲲鹏标为验证中，直到单独发镜像

## 配置

敏感项（密码、license）走环境变量或 `application-local.yml`（已 gitignore）。示例配置里的密码必须是占位符。
