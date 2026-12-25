# 新增 Seedance 2.6 Flash 模型

## 需求

- 在系统中补充 `doubao-seedance-2-6-flash-261215`（Seedance 2.6 Flash）可选视频模型。

## 依据

- 方舟 `/api/v3/models` 返回该模型状态为 `Published`，支持 `contents/generations`，输入模态含文本、图片、视频、音频。
- 参数沿用同代 Seedance 2.6：6 种画幅、720P/1080P/4K、4–30 秒，默认 16:9、5 秒。

## 改动清单

- `server/src/main/resources/application.yml`：`ark` 平台 `video-models` 新增 Seedance 2.6 Flash。
- `server/src/main/resources/application-local.yml`：本地模型清单同步新增，保证本地可选。
- 多用户分支 `feature/multi-user-membership` 另含积分成本配置 `ark/doubao-seedance-2-6-flash-261215: 60`，见该分支任务记录。

## 验证结果

- 方舟模型列表确认模型存在且可用。
- 后端以 `local` Profile 重新构建并启动，`/api/meta` 视频模型清单包含两项 Seedance 2.6。

## 影响面

- 仅新增一个可选模型，默认模型不变。
- 实际可用性取决于方舟账号是否开通该模型；未开通时提交会返回 404。

## 遗留问题

- 无。
