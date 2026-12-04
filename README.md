# GameBoost 2.4 源码预览（未编译）

使用 Java / Android SDK 的标准项目，不再手工拼接 DEX。仅针对已验证的 vivo X200 Pro mini / OriginOS 7 入口设计。**不是可直接安装的 APK**；没有真机验证，也没有旧签名私钥。

## 本版代码
- 磁贴处于监听状态时注册 ContentObserver 并每 800ms 补读实际状态，离开时取消；重新打开控制中心时刷新。值 2 高亮，0 熄灭，其他值显示不可用。不写入组网状态数据库。
- 自定义长按玻璃面板、渐变、圆角、边框；Android 12+ 支持跨窗口模糊时启用背景模糊和 blur-behind，系统关闭模糊时使用不透明渐变回退。
- 继续使用已实测的 `vivo_net_mutual_action` 1/2；WLAN 关闭尝试失败时仍进入原生流程。首次授权说明可跳到应用详情，不能自动授予永久厂商权限。
- 组网状态为 2 时短按标准磁贴，直接调用 WifiManager.setWifiEnabled(true)，不启动 Activity；等待真实状态变成 0 后熄灭，10 秒内未确认则提示。退出时统一开启 WLAN，不恢复原先的关闭状态。用户已通过 ADB 验证创建者开启 WLAN 会自动解散群组（2 / GroupCreated → 0 / Inactive）；普通 APK 调用及加入者退出仍需真机验证。
- 状态为 0 时短按磁贴仍通过 MainActivity 调用 vivo 原生创建界面；完全后台创建尚未实现。加入复用原生口令界面。不会写入组网状态数据库。

## 无需安装 Android Studio 的构建办法
如果使用 GitHub：创建自己的仓库，上传本目录全部文件（包含隐藏的 `.github/workflows/build.yml`），启用 Actions。工作流在 GitHub 的构建环境安装 Android SDK、Gradle 并生成 debug APK；完成后到对应 Actions 运行页面的 Artifacts 下载。下载包内含 `app-debug.apk`。仓库及工作流由用户自行创建，本次未运行。

如果本机已有 JDK 17、Gradle 8.9 和 Android SDK 35，则在此目录运行 `gradle :app:assembleDebug`。

## 注意
旧版签名私钥不可用，新的 debug 签名可能无法覆盖安装旧版本。若编译成功且确需安装，先退出原生组网、恢复 WLAN，再仅卸载自制助手，不能卸载系统 TeleService。需要重新添加磁贴及授权。不要删除系统应用。

待验证：加入者开启 WLAN 后是否正常退出；普通 APK 开启 WLAN 和短按退出是否成功；OriginOS 是否按标准 TileService 生命周期刷新；模糊开关是否启用；各个 Activity 与权限提示。未通过构建、签名或运行验证前，不应发布为正式 APK。
