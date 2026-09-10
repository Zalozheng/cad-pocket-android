# GitHub 发布与手机安装指南

## 上传仓库

1. 登录 GitHub，创建一个公开仓库，例如 `cad-pocket-android`。
2. 不要勾选自动生成 README、许可证或 `.gitignore`，本目录已经包含这些文件。
3. 把本目录中的全部内容上传到仓库根目录，而不是把“GitHub发布包”再套一层。
4. 检查仓库中存在 `LICENSE`、`THIRD_PARTY_NOTICES.md`、`PRIVACY.md`、完整的
   `app` 源码和 `third_party/libredwg-0.13.4` 源码。
5. 确认仓库中不存在私人 DWG/DXF、`local.properties`、`.jks`、`.keystore` 或密码文件。

## 创建 GitHub Release

1. 在仓库右侧选择 **Releases → Create a new release**。
2. 创建标签 `v0.1.0`，标题填写 `CAD Pocket v0.1.0`。
3. 将 `releases/CAD-Pocket-v0.1.0-debug.apk` 作为附件上传。
4. 在说明中注明：这是个人测试用 Debug 构建；源码与 APK 位于同一个 `v0.1.0` 版本。
5. 发布前建议改为使用自己的长期 Release 密钥签名，并替换 Debug APK。

## 手机安装

1. 用手机下载 Release 中的 APK。
2. 打开 APK；首次安装时允许当前浏览器或文件管理器“安装未知应用”。
3. 完成安装后打开“掌上看图”，点击“打开 CAD”并选择 DWG/DXF。
4. 当前 APK 支持 Android 8.0 及以上，并包含 `arm64-v8a` 和 `x86_64`。

## 正式签名的重要事项

Android Studio 中选择 **Build → Generate Signed Bundle / APK → APK**，创建并使用自己的
Release keystore。keystore、别名和密码不要上传 GitHub，并至少制作两份离线备份。后续版本必须
继续使用同一签名密钥，否则手机无法把新版本作为原应用的升级安装。

当前 `releases` 文件夹里的 APK 使用 Android Debug 签名，可以直接用于自己的手机测试，
但不适合作为长期正式版本的签名方案。

