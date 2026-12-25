# 本地画布补充 Seedance 2.6

## 需求

- 修复本地前端画布的视频模型下拉列表中没有 Seedance 2.6 的问题。

## 改动清单

- `server/src/main/resources/application-local.yml`：在火山方舟 `video-models` 中补充 `doubao-seedance-2-6-261215`，参数与默认配置一致，支持 16:9、9:16、1:1、4:3、3:4、21:9，以及 720P、1080P、4K 和 4–30 秒时长。
- `docs/task-records/2026-12-25-local-seedance-2-6-model.md`：新增本任务记录。

## 验证结果

- 本地源配置及 `server/target/classes/application-local.yml` 均包含 Seedance 2.6。
- 后端已使用 JDK 17 和 `local` Profile 重启，启动日志确认服务正常监听 8080。
- 自动化浏览器访问本地前端时停留在登录页，因无可用登录态，未自动完成画布下拉列表的 UI 验证。
- CLI 当前会话连接远程服务，其模型列表不作为本地验证依据。

## 影响面

- 仅影响本地 `local` Profile 的视频模型清单，不修改远程服务和前端代码。
- 默认视频模型仍为 Seedance 2.0 Fast，本次仅新增可选项。
- 不涉及数据库结构和生成逻辑改动。

## 遗留问题

- 浏览器需要刷新页面以重新获取模型元数据；真实视频生成未提交测试。
