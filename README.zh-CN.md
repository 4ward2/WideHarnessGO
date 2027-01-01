<p align="center"><img src="art/gobal-icon.svg" width="104" alt="WideHarnessGO"></p>

<h1 align="center">WideHarnessGO</h1>

<p align="center">在自己的 Android 手机上用对话操作应用，录制常用步骤，也可以通过 MCP 连接电脑。</p>

<p align="center">
  <a href="https://github.com/4ward2/WideHarnessGO/releases/tag/v0.1.0"><b>下载 v0.1.0</b></a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.md#english">English</a> ·
  <a href="https://github.com/4ward2/WideHarnessGO/issues">问题反馈</a>
</p>

## 下载安装

WideHarnessGO 原名 GoBal。v0.1.0 支持 **Android 10 及以上版本**，基本操作无需 root。安装后，在简体中文系统中找「狗宝」，其他语言下找「GoBal」。

支持 `arm64-v8a` 的手机优先选 **ARM64 包**，下载量更小。其他设备或不确定时选**通用包**。两种包在相同设备上提供相同功能。

| 手机环境 | ARM64 手机 | 通用包 |
| --- | --- | --- |
| 无 Google Play 服务，或不需要 Google 定位 | [FOSS · 82.5 MiB](https://github.com/4ward2/WideHarnessGO/releases/download/v0.1.0/WideHarnessGO-v0.1.0-foss-arm64-v8a-release.apk) | [FOSS · 137.1 MiB](https://github.com/4ward2/WideHarnessGO/releases/download/v0.1.0/WideHarnessGO-v0.1.0-foss-release.apk) |
| 使用 Google 定位或地理围栏 | [GMS · 83.4 MiB](https://github.com/4ward2/WideHarnessGO/releases/download/v0.1.0/WideHarnessGO-v0.1.0-gms-arm64-v8a-release.apk) | [GMS · 138.1 MiB](https://github.com/4ward2/WideHarnessGO/releases/download/v0.1.0/WideHarnessGO-v0.1.0-gms-release.apk) |

下载其中一个 APK，打开文件并按系统提示安装。已安装本项目首发正式版的用户可直接覆盖升级，无需卸载。四个安装包共用包名和签名，不能并排安装。下载后可用 [SHA-256 校验文件](https://github.com/4ward2/WideHarnessGO/releases/download/v0.1.0/SHA256SUMS.txt) 核对文件。

> 如果安装时提示签名冲突，请先检查是否已安装上游 Android Remote Control MCP 或其他来源的同包名版本。它们可能使用不同签名。卸载前请先备份数据，并单独保存需要的服务商配置。

## 第一次使用

1. **添加模型。** 打开应用，点「去添加」→「在线服务商」→「添加服务商」。选择接口格式，填入服务地址和密钥，输入模型 ID 或点「拉取模型列表」，然后保存。
2. **为联系人选模型。** 长按聊天页顶部的头像或标题，切换到「进阶模式」。点头像打开侧栏，再点顶部的当前联系人，在「对话模型」中选择刚添加的模型并保存。
3. **允许操作手机。** 在引导中点「去开启」，按系统提示启用此应用的无障碍服务。只授权本次任务需要的应用和权限。截图功能需要 Android 11 或更高版本。
4. **试一次简单操作。** 在聊天框里输入「打开系统设置，告诉我现在显示的页面标题」，再对照手机屏幕核对结果。

## 用 MCP 连接电脑

只需要电脑上的 MCP 客户端操作手机时，可以直接配置 MCP 服务，无需给手机端的聊天助手配置模型。

1. 长按聊天页顶部头像或标题进入「进阶模式」，点头像打开侧栏，进入「设置」→「其他」→「关于」。
2. 连点**应用版本号 7 次**，直到出现「已进入开发者模式」。这是应用内的设置。
3. 回到「设置」→「服务与连接」→「服务状态」，在「MCP 服务」旁点「启动」。在「连接信息」中查看地址和令牌。
4. 电脑和手机各自有独立的 `127.0.0.1`。使用默认端口时，可通过 USB 连接已开启 USB 调试的手机，在手机上授权这台电脑，然后在电脑上运行以下命令。

```sh
adb forward tcp:8080 tcp:8080
```

在支持 Streamable HTTP 的 MCP 客户端中添加 `http://127.0.0.1:8080/mcp`，用应用提供的 Bearer 令牌认证。连接后先试「读取当前屏幕」。如果自定义了手机端端口，请同步修改转发命令中的第二个端口。

用完后在手机上停止服务，并在电脑上运行 `adb forward --remove tcp:8080`。请勿把令牌贴到聊天记录、截图或公开仓库。

## v0.1.0 的功能范围

- 所有安装包均包含中英文 OCR 数据。使用本地语音识别或语音合成时，需要另行下载相应模型。
- 所有安装包均未包含 `libllama-server-exec.so` 和 `libadbpairing.so`，无法直接运行本地 GGUF 模型或使用应用内无线 ADB 配对。可以使用在线模型和上面的 USB 转发方式。
- 选择在线模型时，服务商会收到用于处理请求的内容。屏幕文字和截图可能包含隐私，请按需授权。涉及登录、付款、验证码等操作时，请本人核对并处理。

## 从源码构建

在 Linux 上准备 JDK 17、Android SDK 36、Android NDK、Make、Go、Rust、Maven 和 Python 3，设置 `JAVA_HOME` 与 `ANDROID_HOME`。首次构建需要联网下载依赖、语音运行库和 DB-IP 数据。

```bash
git clone --recurse-submodules https://github.com/4ward2/WideHarnessGO.git
cd WideHarnessGO
python3 scripts/fetch_sherpa_onnx.py
rustup target add aarch64-linux-android x86_64-linux-android
make build-foss
```

- `make build-foss` 构建 FOSS 调试包，`make build` 构建 GMS 调试包。两者都会先编译隧道依赖。
- `make build-release` 生成两种发布包。自行分发前需用自己的密钥签名，配置模板见 [keystore.properties.example](keystore.properties.example)。
- `ORG_GRADLE_PROJECT_splitApks=true make build-release` 为 FOSS 和 GMS 各生成一个通用包和一个较小的 `arm64-v8a` 包，位于 `app/build/outputs/apk/<flavor>/release/`。已准备好原生依赖时也可直接运行 `./gradlew -PsplitApks=true assembleFossRelease assembleGmsRelease`。
- 如需应用内无线 ADB 配对，请参照 [scripts/build-adb-pairing.sh](scripts/build-adb-pairing.sh) 单独构建配对库。

如果 `adb shell getprop ro.product.cpu.abilist` 的输出含有 `arm64-v8a`，可选 ARM64 包。其他设备或不确定时选通用包。两种包都压缩了 DEX 以减少下载量，系统安装时可能需要额外空间解压。

## 文档与许可

[架构说明](docs/ARCHITECTURE.md) · [MCP 工具清单](docs/MCP_TOOLS.md) · [权限说明](docs/PERMISSIONS.md) · [贡献指南](CONTRIBUTING.md)

项目采用 [MIT 许可](LICENSE.md)。MCP 服务端与无障碍控制基于 Daniele Salvatore Albano 的 [Android Remote Control MCP](https://github.com/danielealbano/android-remote-control-mcp)，原版权声明保留在许可文件中。第三方组件见 [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md)。
