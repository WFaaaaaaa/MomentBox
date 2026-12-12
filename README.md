# 念匣 MomentBox

个人临时记忆助手。每条记录都有自己的生命周期：记下 → 到期自动归档 → 需要时仍能搜回。

所有数据只存在本机，**应用不声明 `INTERNET` 权限**，记录在物理上无法离开这台手机。

---

## 当前进度

| 阶段 | 内容 | 状态 |
|---|---|---|
| 1 | 产品与架构设计（[docs/phase1-design.md](docs/phase1-design.md)） | 完成 |
| 2 | 工程搭建、主题系统、导航、数据库、首页、详情（只读）、快速记录 | 进行中 → 已提交 |
| 3 | 完整编辑器、图片/语音、标签 | 待开始 |
| 4 | 有效期管理、自动归档、回收站、时间线、搜索、通知 | 待开始 |
| 5 | 桌面小组件、导入导出、设置、引导 | 待开始 |
| 6 | 测试与优化 | 待开始 |

第二阶段已实现：Kotlin + Compose + Material 3 工程骨架、手写设计系统（浅色/深色）、
Room 五张表与分类种子、DataStore 设置、底部导航与页面转场、首页（含空状态、分类筛选、
真实数据卡片）、快速记录底部面板、只读详情页（置顶/删除/归档状态）。

调试版「我的」页提供「插入 3 条示例记忆」，用于在正式编辑器上线前验证卡片与归档。

## 技术栈

- Kotlin 2.0.21 / Jetpack Compose（BOM 2024.12.01）/ Material 3
- MVVM：Screen → ViewModel(StateFlow) → UseCase → Repository → Room / DataStore
- Room 2.6.1（KSP1）、DataStore Preferences、Navigation Compose、Coroutines + Flow
- minSdk 26 / targetSdk 35 / JDK 17 / AGP 8.7.3 / Gradle 8.11.1

刻意不引入：Hilt、Retrofit、Firebase、任何统计或广告 SDK。

## 构建

### 云端（推荐，手机上没有 Android SDK 也能出包）

仓库自带 `.github/workflows/android.yml`：推送到 `main` 后自动
跑单元测试 → 构建 debug 与 release APK → 作为 artifact 上传。

签名需要 4 个 Secrets（不配也能构建，只是 release 产物未签名）：

| Secret | 说明 |
|---|---|
| `KEYSTORE_BASE64` | keystore 文件的 base64（`base64 -w0 momentbox.jks`） |
| `KEYSTORE_PASSWORD` | keystore 密码 |
| `KEY_ALIAS` | 密钥别名 |
| `KEY_PASSWORD` | 密钥密码 |

> **必须使用同一把 keystore**：换签名后新版本无法覆盖安装，只能卸载重装，本地数据会丢失。

### 本地

需要 JDK 17 + Android SDK（compileSdk 35）：

```bash
./gradlew :app:assembleDebug
```

仓库未提交 Gradle Wrapper 的二进制（`gradle-wrapper.jar`），
本地请先执行一次 `gradle wrapper --gradle-version 8.11.1`，
或用 Android Studio 打开工程由它自动生成。

## 目录

```
app/src/main/java/com/momentbox/app/
├─ core/       时间、文本等纯逻辑（可单测，不依赖 Android）
├─ data/       Room、DataStore、Repository 实现
├─ domain/     模型、仓库接口、UseCase
├─ di/         手写依赖容器与 ViewModel 工厂
├─ ui/         主题、通用组件、导航、各页面
└─ work/       （第四阶段）归档与提醒的后台任务
```

## 隐私

- 不申请 `INTERNET`，不接广告/统计 SDK，不强制登录
- `allowBackup=false` + 备份规则排除，记录不会被传到云端
- 相机走系统相机、相册走 Photo Picker，不申请存储与相机权限
- 录音权限在第三阶段按需申请
