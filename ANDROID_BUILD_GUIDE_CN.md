# 掌上看图：Android 环境安装与 APK 打包教程

本教程针对当前电脑空间情况编写：**C 盘只剩约 20GB**，因此 Android Studio、Android SDK 和 Gradle 缓存尽量放在 D 盘；不安装安卓模拟器，使用真实手机测试。

## 一、安装前准备

在 D 盘创建以下文件夹：

```text
D:\Android\AndroidStudio
D:\Android\Sdk
D:\Android\GradleCache
```

它们分别用于保存 Android Studio、Android SDK 和 Gradle 下载的构建文件。

建议安装前关闭不需要的软件，并确保 C 盘仍有至少 15GB 空闲空间。即使安装位置选择 D 盘，安装程序和 Windows 临时目录仍可能短暂使用一部分 C 盘空间。

## 二、下载 Android Studio

1. 打开 Android 官方下载页面：<https://developer.android.com/studio/>。
2. 下载 Windows 64 位安装程序。
3. 不要从网盘或不明镜像下载 SDK，以免得到过时或被修改的安装包。

## 三、将 Android Studio 安装到 D 盘

1. 双击下载的安装程序。
2. 点击 `Next`。
3. 在组件选择页面：
   - 保留 `Android Studio`。
   - 如果出现 `Android Virtual Device`，取消勾选。
4. 将安装目录改为：

   ```text
   D:\Android\AndroidStudio
   ```

5. 继续安装并启动 Android Studio。

> 不安装 Android Virtual Device 是为了避免模拟器镜像占用大量磁盘。后面直接连接安卓手机测试。

## 四、首次启动和设置 SDK 位置

首次启动 Android Studio 时：

1. 如果询问是否导入旧设置，选择 `Do not import settings`。
2. 如果可以选择安装类型，选择 `Custom`，不要选择自动安装全部组件的 Standard 模式。
3. 将 Android SDK Location 设置为：

   ```text
   D:\Android\Sdk
   ```

4. 如果组件列表中出现 Emulator、Android Virtual Device、虚拟设备镜像或 Intel/Google Emulator Accelerator，取消选择。
5. 完成设置。

如果首次向导没有提供 SDK 路径选项，可以进入欢迎页的：

```text
More Actions → SDK Manager
```

已经打开项目时，也可以进入：

```text
File → Settings → Languages & Frameworks → Android SDK
```

然后把 Android SDK Location 改为 `D:\Android\Sdk`。

## 五、只安装项目必需的 SDK 组件

打开 `SDK Manager`。

### 1. SDK Platforms 页面

勾选：

```text
Android 15 / API Level 35 → Android SDK Platform 35
```

不要勾选：

- Google APIs 系统镜像
- Google Play 系统镜像
- Sources for Android（不是编译必需）
- 其他旧版 Android 平台

### 2. SDK Tools 页面

勾选：

- Android SDK Build-Tools
- Android SDK Platform-Tools
- Android SDK Command-line Tools (latest)

不要勾选：

- Android Emulator
- NDK (Side by side)
- CMake
- LLDB
- Google Play services
- USB Driver 以外的大型附加组件

如果需要让 Windows 识别部分品牌的手机，可额外安装 `Google USB Driver`；多数手机也可以安装厂商提供的 USB 驱动。

点击 `Apply`，接受官方许可协议并等待安装完成。

## 六、把 Gradle 缓存放到 D 盘

Gradle 构建缓存默认会不断占用用户目录所在的 C 盘。按下面步骤移动它：

1. 按 `Win + R`。
2. 输入 `sysdm.cpl`，按回车。
3. 打开 `高级 → 环境变量`。
4. 在“用户变量”区域点击“新建”。
5. 填写：

   ```text
   变量名：GRADLE_USER_HOME
   变量值：D:\Android\GradleCache
   ```

6. 确定保存。
7. 完全退出并重新打开 Android Studio。

## 七、配置 Android SDK 环境变量

仍在“环境变量”窗口中，在用户变量区域新建：

```text
变量名：ANDROID_HOME
变量值：D:\Android\Sdk
```

双击用户变量中的 `Path`，添加：

```text
%ANDROID_HOME%\platform-tools
%ANDROID_HOME%\cmdline-tools\latest\bin
```

不要添加旧教程中的 `%ANDROID_HOME%\tools`，新版本 SDK 已不再使用该目录。

保存后，重新打开 PowerShell，运行：

```powershell
adb version
```

能够显示版本号就说明 Platform-Tools 配置成功。

## 八、打开掌上看图项目

1. 启动 Android Studio。
2. 点击 `Open`。
3. 选择项目目录：

   ```text
   C:\Users\AAA\Desktop\CAD APP
   ```

4. 如果询问是否信任项目，选择 `Trust Project`。
5. 等待右下角的 Gradle Sync 完成。

项目第一次同步会下载 Android Gradle Plugin 和 Gradle 8.9，因此需要联网，并会在 `D:\Android\GradleCache` 中产生缓存。

如果 Android Studio 提示安装缺少的 `Android SDK Platform 35` 或 Build Tools，可以允许安装，但请确认目标位置仍是 `D:\Android\Sdk`。

## 九、生成 APK

同步成功后，在 Android Studio 顶部菜单选择：

```text
Build → Build Bundle(s) / APK(s) → Build APK(s)
```

新版本 Android Studio 的菜单文字可能略有不同，也可以使用：

```text
Build → Generate App Bundles or APKs → Generate APKs
```

构建完成后，右下角会出现提示。点击 `Locate`，或者直接打开：

```text
C:\Users\AAA\Desktop\CAD APP\app\build\outputs\apk\debug\app-debug.apk
```

这个 `app-debug.apk` 可以直接安装到自己的安卓手机进行测试。

## 十、使用真机运行和调试

### 1. 手机开启开发者选项

不同品牌的菜单略有不同，常见操作如下：

1. 打开手机的 `设置 → 关于手机`。
2. 连续点击“版本号”约 7 次。
3. 返回设置，进入“开发者选项”。
4. 开启“USB 调试”。

### 2. 连接电脑

1. 使用支持数据传输的 USB 线连接手机。
2. 手机出现“是否允许 USB 调试”时，选择允许。
3. 在 PowerShell 中运行：

   ```powershell
   adb devices
   ```

4. 如果能看到设备序列号和 `device`，说明连接成功。

### 3. 安装 APK

可以把 APK 发送到手机后点击安装，也可以在项目目录运行：

```powershell
adb install -r ".\app\build\outputs\apk\debug\app-debug.apk"
```

参数 `-r` 表示保留数据并覆盖安装已有测试版本。

## 十一、首次测试建议

应用打开后：

1. 点击“打开 CAD”。
2. 从手机中选择一个 ASCII DXF 文件。
3. 检查直线、圆、圆弧、多段线和文字是否正确显示。
4. 测试拖动、双指缩放和“适配全图”。
5. 点击“导出 PDF”，选择保存位置。
6. 使用手机 PDF 阅读器检查导出结果。

仓库中带有测试图纸：

```text
C:\Users\AAA\Desktop\CAD APP\fixtures\simple.dxf
```

可以先将它发送到手机进行首次测试。

## 十二、常见问题

### Gradle 下载很慢或同步失败

先检查网络并重试 `File → Sync Project with Gradle Files`。不要随意使用来源不明的 Gradle 或 SDK 压缩包。

### 提示 SDK location not found

确认 Android Studio 中的 SDK Location 是：

```text
D:\Android\Sdk
```

也可以在项目根目录新建 `local.properties`，内容为：

```properties
sdk.dir=D\:\\Android\\Sdk
```

`local.properties` 只用于当前电脑，不应上传到代码仓库。

### 提示 Android SDK Platform 35 缺失

打开 SDK Manager，在 SDK Platforms 页面安装 Android SDK Platform 35。

### 手机显示 unauthorized

解锁手机，在 USB 调试授权弹窗中选择“允许”。如果没有弹窗，可以撤销 USB 调试授权后重新连接。

### C 盘空间仍在减少

检查环境变量 `GRADLE_USER_HOME` 是否正确设置为 D 盘，并确认 SDK Location 不是默认的：

```text
C:\Users\AAA\AppData\Local\Android\Sdk
```

还要避免创建安卓模拟器，因为每个虚拟设备可能继续占用数 GB 空间。

## 最终安装清单

完成后应满足：

- Android Studio 位于 `D:\Android\AndroidStudio`
- SDK 位于 `D:\Android\Sdk`
- Gradle 缓存位于 `D:\Android\GradleCache`
- 已安装 Android SDK Platform 35
- 已安装 Build-Tools、Platform-Tools 和 Command-line Tools
- 未安装 Emulator、AVD、NDK、CMake
- `adb version` 可以正常运行
- 项目可以生成 `app-debug.apk`
