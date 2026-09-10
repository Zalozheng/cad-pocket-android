# CAD Pocket（掌上看图）

一个不上传图纸、无需账号的 Android CAD 查看与 PDF 导出 MVP。

> 本项目按 GPL-3.0-or-later 开源。发布的 APK 与本仓库源码对应，第三方许可证见
> [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)，隐私说明见 [PRIVACY.md](PRIVACY.md)，
> 使用限制见 [DISCLAIMER.md](DISCLAIMER.md)。

## 当前功能

- 通过 Android 系统文件选择器读取本机、网盘或 U 盘中的文件（不申请全盘存储权限）
- 离线解析 ASCII DXF，以及通过 GNU LibreDWG 读取 DWG
- 支持 `LINE`、`LWPOLYLINE`、`CIRCLE`、`ARC`、`POINT`、`TEXT`、`MTEXT`、`DIMENSION`、`SOLID`、`HATCH` 图元
- 双指缩放、拖动画布、智能适配主体图形（避免远处杂线和图框将主图缩得过小）
- 以矢量方式导出 A4 PDF
- 显示文件名、大小、图元数量及图纸范围

## 格式边界与许可

DWG 是封闭的二进制格式。本项目使用 GPLv3+ 的 GNU LibreDWG 在设备上离线解码，再复用 DXF
矢量渲染流程。LibreDWG 对高级 R2010+ 图元仍可能跳过；二进制 DXF、三维实体、外部参照、
块插入和复杂字体也不在本 MVP 的完整显示范围内。

由于链接了 LibreDWG，分发本应用时必须遵守 GNU GPLv3；其完整对应源码保存在
`third_party/libredwg-0.13.4`。如需闭源商业发行，应改用获得合规授权的 ODA Drawings SDK。

## 构建

1. 使用 Android Studio Ladybug 或更新版本打开本目录。
2. 等待 Gradle 同步完成（需要 Android SDK 35）。
3. 运行 `app`，最低支持 Android 8.0（API 26）。

也可在安装了 Gradle 8.9 的环境执行：

```powershell
gradle :app:assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`。

仓库附带的个人测试 APK 位于 `releases/CAD-Pocket-v0.1.0-debug.apk`，SHA-256 校验值见
`releases/SHA256SUMS.txt`。正式公开发行前，请按照 [RELEASE_GUIDE_CN.md](RELEASE_GUIDE_CN.md)
生成并妥善保存自己的 Release 签名密钥。

## 隐私

应用没有网络权限；文件只通过系统授权的 URI 在本地读取。导出 PDF 同样由用户选择保存位置。

## 版权和免责声明

Copyright (C) 2026 CAD Pocket contributors

本程序是自由软件；你可以依据自由软件基金会发布的 GNU General Public License 第 3 版
或任何后续版本重新发布和/或修改。本程序按“现状”提供，不附带任何担保。DWG 是 Autodesk,
Inc. 创建的专有格式；本项目与 Autodesk, Inc. 不存在隶属、认可或赞助关系。
