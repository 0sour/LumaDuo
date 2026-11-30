# 发布流程（首个可发布版）

> 适用范围：`duo` 最小产品（`com.sour.lumaduo`）。`nonRoot`/`root` 仅用于内部对照，
> 不进入公开 release。发布前必须完成本文“真机门槛”和“法务/签名”两节。

## 1. 版本与范围

- `versionName` / `versionCode` 在 `app/build.gradle` 的 `defaultConfig`。
- 首个公开版本建议 `0.1.0`（versionCode 1）；之后每次发布递增 versionCode。
- 公开产物只包含：
  - `app-duo-release.apk`（签名）
  - SHA-256 校验文件
  - 对应源码 tag 与 GPL 声明
- 不发布 debug APK、full/nonRoot APK、测试截图或主机隐私数据。

## 2. 构建环境

- JDK 17
- Android SDK 36、Build Tools 36.0.0
- NDK `28.2.13676358`、CMake `3.22.1`
- Git 子模块（`moonlight-common-c`、`lsfg-vk-android`、`pyrowave`）
- Apache-2.0 audio-haptics SDK：
  ```bash
  git clone https://github.com/AlkaidLab/moonlight-audio-haptics.git ../moonlight-audio-haptics
  ```

CI 已配置在 `.github/workflows/android.yml`：自动跑 duo 单测、lint，构建
debug/release 并上传 APK。CI 产物是**未签名** release，不能直接对外发布。

## 3. 本地构建与验证

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:testDuoDebugUnitTest :app:lintDuoDebug \
  -PaudioHapticsSdkDir=/path/to/moonlight-audio-haptics
./gradlew :app:assembleDuoDebug :app:assembleDuoRelease \
  -PaudioHapticsSdkDir=/path/to/moonlight-audio-haptics
```

验收构建：

- `testDuoDebugUnitTest` 通过（`DualSenseBluetoothHapticsPathTest` 若并行 flake，单独重跑通过）。
- `lintDuoDebug` 无新增 error。
- release APK 不包含 Firebase/analytics、legacy `PcView`/`AppView`/`GameMenu` 入口。
- 安装到 RP Duo 后完成“真机门槛”。

## 4. 签名（需要发布者手动操作）

签名材料不进入仓库。准备 keystore 后，通过环境变量构建：

```bash
export KEYSTORE_PATH=/secure/lumaduo-release.jks
export KEYSTORE_PASSWORD='...'
export KEY_ALIAS=lumaduo
export KEY_PASSWORD='...'
./gradlew :app:assembleDuoRelease -PaudioHapticsSdkDir=...
```

`app/build.gradle` 只在四个变量都存在且 keystore 文件存在时启用 release 签名；
否则产出 `app-duo-release-unsigned.apk`。

验证：

```bash
apksigner verify --print-certs app/build/outputs/apk/duo/release/app-duo-release.apk
sha256sum app/build/outputs/apk/duo/release/app-duo-release.apk
```

保存 keystore 与密码的离线备份；丢失后无法覆盖升级。

## 5. 真机门槛（需要发布者手动操作）

在 RP Duo（Android 16）上至少完成：

- 冷启动 → 发现/配对 → 应用列表 → 启动/继续串流 → 退出/断开。
- 内置手柄两种 ABXY 风格：A/B、D-pad/HAT、摇杆、扳机、直通/本地切换、断流释放。
- 实体键盘与 12 个快捷键；断流/切模式无卡修饰键。
- 摇杆校准：中立位保存中心、重置、串流中死区效果。
- 运行中应用 A → 启动 B 的“退出并启动”确认；A 运行时“继续串流”。
- EasyTier：VPN 授权 → 虚拟 IP → 串流 → 停止。
- 30 分钟以上串流：温度、掉帧、内存、退出后主机显示正常。
- 断流/重连/主机睡眠唤醒；音频输出/声道/麦克风；显示热插拔。
- OLED 安全：长测降亮度，静态页面及时熄屏。

未完成项记录在 `TESTING.md`，不得用“构建通过”替代设备验收。

## 6. 法务与发布

- 保留 `LICENSE`（GPL-3.0）与 `NOTICE`；发布页提供完整对应源码链接。
- 确认新增依赖的许可证已列入 `NOTICE` 或 `docs/LEGAL.md`。
- 不包含 Bilibili/Retroid/AYN 等品牌素材、主机截图、配对证书、账号 UID。
- 生成 release notes：只写用户可见变化、已知限制、校验值。
- 打 tag / 创建 GitHub Release / 上传 APK 必须由发布者明确执行；CI 不自动发布。

## 7. 发布检查清单

- [ ] versionCode 已递增，versionName 符合计划
- [ ] 单测、lint、duo debug/release 构建通过
- [ ] release APK 使用正式 keystore 签名并 `apksigner verify` 通过
- [ ] SHA-256 已记录
- [ ] 真机门槛全部通过（或明确列为已知限制）
- [ ] `NOTICE` / `LEGAL.md` 已审计
- [ ] 源码已推送，tag 指向发布提交
- [ ] Release notes 不含隐私信息
