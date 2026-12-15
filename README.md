# LuoguAI-Watch

An open-source Luogu problem assistant for Xiaomi Smart Band 10, built with Xiaomi Vela Quick Apps and a companion Android app.

当前开发阶段：先验证手环与 Android 手机之间的官方 interconnect 双向通信，再接入洛谷题目和 LiteLLM。尚未宣称已在真机上完成通信验证。

## 目标体验

1. 在手环上输入洛谷题号，例如 P1001。
2. 手机端获取题面，套用用户可编辑的提示词。
3. 手机端调用用户自己的 LiteLLM 网关。
4. 将思路、代码和题解结果传回手环。
5. 手环缓存结果，支持滚动和分页阅读。

## 当前里程碑

- [x] 建立 Vela + Android 配套工程骨架。
- [x] 使用官方 interconnect API 设计 HELLO / WORLD 通信验证。
- [x] 通过构建时下载小米官方 Wearable SDK，避免把第三方二进制库直接提交到仓库。
- [ ] GitHub Actions 成功构建匹配签名的 APK 和 RPK。
- [ ] 在 Xiaomi Smart Band 10 与 Android 真机上完成 HELLO / WORLD 往返验证。
- [ ] 接入题面获取、手机端提示词配置和 LiteLLM。
- [ ] 增加题解来源、结果缓存与代码阅读器。

## 项目结构

- watch/：小米 Vela 手环快应用。
- android/：Android 配套应用，负责 interconnect 和后续联网请求。
- scripts/：获取小米官方 SDK 等辅助脚本。
- docs/：架构、通信、开发和安全说明。
- .github/workflows/：GitHub Actions 构建流程。

## 开发与构建

推荐使用 GitHub Actions 云端构建，不要求在手机上安装 Android Studio，也不要求在 J1800 上安装完整 Android SDK 或 Vela IDE。

工作流会：
1. 下载并校验小米官方 interconnect Demo 压缩包。
2. 从官方 Demo 包中提取 XMS Wearable SDK AAR 到本地构建目录。
3. 构建 Android Debug APK。
4. 从本次构建使用的 Android Debug Keystore 导出临时 Vela 调试证书。
5. 使用同一证书构建 Vela RPK。
6. 将 APK 与 RPK 作为同一构建产物上传。

首次构建完成后，从 GitHub Actions 的构建产物中下载 APK 和 RPK。两者必须来自同一次构建，才能保证签名匹配。

## 重要：签名不是同一把钥匙

Git 提交使用 J1800 上配置的 GPG 密钥签名。Android APK 与 Vela RPK 则必须使用同一份 Android 应用签名证书。两者用途完全不同，绝不能把 GPG 私钥用作 Android 应用签名。

当前 CI 使用临时 Debug Keystore。每次全新构建可能生成不同证书；若安装新构建时出现签名不匹配，需要先卸载旧测试应用和旧快应用，再安装同一轮构建的 APK 与 RPK。正式长期使用前再配置独立、持久且安全保存的 Android 发布证书。

## 官方资料

- Xiaomi Vela interconnect 文档：https://iot.mi.com/vela/quickapp/zh/features/network/interconnect.html
- Xiaomi Vela interconnect FAQ：https://iot.mi.com/vela/quickapp/zh/guide/other/faq.html
- Xiaomi Vela 示例：https://iot.mi.com/vela/quickapp/zh/samples/
- Xiaomi 官方 interconnect 测试 Demo：https://cdn.cnbj3-fusion.fds.api.mi-img.com/quickapp-vela/interconnect_dev_test_demo.zip
- Vela 开发工具参考：https://github.com/oryonatan/xiaomi-band-development

## 安全边界

- 不提交 LiteLLM Master Key、Virtual Key、SSH 密码、数据库密码或其他凭据。
- 不提交 Android Keystore、PEM 私钥、签名证书或本地配置。
- LiteLLM 密钥只保存在手机端安全配置中；未来若引入服务端代理，优先放在服务端环境变量中。
- 不在手环快应用中硬编码任何 API Key。
- 不绕过小米官方 interconnect 的签名与配套应用校验。
