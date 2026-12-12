# 念匣 MomentBox — 第一阶段：产品与架构设计

> 版本 v1.0 · 阶段产出物（不含业务代码）
> 目标读者：产品 / 客户端开发 / 后续接手的工程师

---

## 0. 一句话结论

「念匣」不是笔记 App，而是一个**带生命周期的临时信息收纳盒**：
记录 -> 到期自动归档 -> 需要时仍能搜回。所有数据只存在本机，App 不申请联网权限。

这个定位决定了三个技术重点，也是本方案的核心：

1. **过期判定必须以数据库字段为准**，任何定时任务只是"加速器"，不是"真相源"。
2. **记录创建必须 3 秒内完成**，因此默认值、智能分类、默认有效期是产品功能而不是技术细节。
3. **归档不可丢数据**，删除只是软删除，过期只是改状态。

---

## 1. 功能清单（按优先级）

### P0 — 首版必须可用（第一版 APK 就要有）

| # | 功能 | 说明 | 验收标准 |
|---|---|---|---|
| 1 | 新建文字记录 | 标题/内容/分类/有效期/标签 | 3 秒内保存成功，写入 Room |
| 2 | 新建图片记录 | 相册选图(系统 Photo Picker)、拍照(系统相机)、多图、图注、排序 | 图片落到私有目录，不进相册 |
| 3 | 新建语音记录 | 录制/暂停/继续/试听/删除/时长展示 | 保存为 m4a，进程被杀不丢已保存文件 |
| 4 | 有效期设置 | 1h/6h/12h/1d/3d/7d/30d/永久/自定义 | 默认 7 天，可在设置改 |
| 5 | 智能分类推荐 | 关键词 -> 推荐分类，可改 | 命中「快递/取件码」等规则，准确率可接受 |
| 6 | 首页有效记忆列表 | 卡片：标题、摘要、类型、创建时间、剩余时间、缩略图、置顶 | 到期记录自动消失 |
| 7 | 记忆详情 | 全字段 + 附件播放/预览 | 编辑、置顶、延长、删除、复制、分享均可用 |
| 8 | 自动归档 | 打开 App / Worker 触发时扫描过期 | 改状态为已归档，不删数据 |
| 9 | 时间线 | 今天/昨天/近 7 天/更早，按分类筛选 | 分组边界正确（以本机时区自然日计算） |
| 10 | 搜索 | 标题/内容/标签/分类，实时搜索，结果高亮 | 中文子串可命中，300ms 防抖 |
| 11 | 我的 | 默认有效期、默认分类、提醒、深色模式、归档、回收站、导出、导入、清理缓存、关于 | 每个入口都有真实功能 |
| 12 | 到期通知 | 或 1 小时前 / 1 天前 / 到期时 / 不提醒 | 单条可关，全局可关，不同时炸屏 |
| 13 | 深色模式 | 浅色/深色/跟随系统 | 三态即时生效，无需重启 |
| 14 | 新手引导 | 3 屏以内，可跳过 | 只出现一次（DataStore 标记） |

### P1 — 首个稳定版补齐

| # | 功能 | 说明 |
|---|---|---|
| 15 | 桌面小组件 ×2 | 快速记录 + 最近记忆（Glance） |
| 16 | 回收站 | 软删除，保留 30 天，支持恢复 / 彻底删除 / 一键清空 |
| 17 | 数据导出 | 生成 zip（JSON + 附件），走系统文件选择器 |
| 18 | 数据导入 | 校验版本号，支持"合并"和"覆盖"两种模式 |
| 19 | 归档页重新激活 | 延长有效期后回到首页 |
| 20 | 搜索历史 | 最近 10 条，可单条/整体清除 |
| 21 | 分类管理 | 新增/改名/排序/删除自定义分类 |

### P2 — 后续版本（本阶段不实现，但结构上预留）

- 全局标签筛选面板、统计页（每月记录量/类型分布）
- 置顶拖拽排序、批量操作
- 精确提醒（AlarmManager + SCHEDULE_EXACT_ALARM 授权）
- 导入导出加密、应用锁（BiometricPrompt）
- 平板/折叠屏双栏布局

### 明确不做（守住定位）

- 账号体系、云同步、多端
- Markdown 富文本、附件（非图片音频）编辑
- 提醒重复、待办勾选、日历视图
- 任何广告 / 统计 / 推送 SDK
- `INTERNET` 权限（见 §8.5）

---

## 2. 页面结构与跳转关系

### 2.1 页面树

```
启动
├─ 首次启动 -> 新手引导（3 屏，可跳过）-> 首页
└─ 之后     -> 首页
   └─ 主框架（底部导航 4 个 tab，各自保留返回栈）
      ├─ 首页 Home
      │   ├─ 设置入口 -> 设置
      │   ├─ 分类筛选（同页内切换）
      │   ├─ 快速记录（文字/图片/语音）-> 新建记忆
      │   └─ 卡片点击 -> 记忆详情
      ├─ 时间线 Timeline
      │   ├─ 分类筛选（底部弹出面板）
      │   └─ 条目点击 -> 记忆详情
      ├─ 搜索 Search
      │   ├─ 历史/热词 -> 填入搜索框
      │   └─ 结果点击 -> 记忆详情
      └─ 我的 Profile
          ├─ 默认有效期 / 默认分类 / 默认提醒 -> 设置-记录默认值
          ├─ 外观（浅色/深色/跟随系统）-> 设置-外观
          ├─ 已归档 -> 归档页 -> 详情
          ├─ 回收站 -> 回收站页
          ├─ 数据导出 / 数据导入 -> 系统文件选择器
          ├─ 清理缓存 -> 确认弹窗
          └─ 关于 -> 关于页 -> 隐私政策 / 用户协议 / 开源许可 / 意见反馈

新建记忆 Editor（全屏，非 tab）
记忆详情 Detail
设置 Settings（分组列表 + 子页）
```

### 2.2 关键跳转规则

| 场景 | 行为 |
|---|---|
| 保存新记录 | 返回来源页（首页或详情）并 Toast/Snackbar「已收纳，7 天后自动归档」 |
| 编辑已有记录 | 返回详情，内容即时刷新 |
| 删除记录 | 当前页弹确认 -> 删除后返回上一页 + Snackbar「已移入回收站 · 撤销」 |
| 详情页记录被删除 | 自动退回上一页，不留在空白页 |
| 到期记录被打开 | 详情页顶部显示「已归档」状态条 + 「重新激活」按钮 |
| 系统返回键 | 编辑页有未保存内容时二次确认「放弃修改？」 |
| 小组件点击 | `momentbox://new`、`momentbox://memory/{id}` 深链直达 |

底部导航使用 `NavigationBar` + 每 tab 独立 `NavHost` 返回栈（`saveState/restoreState`），tab 切换不做转场，进入二级页用 `slideInHorizontally`。

---

## 3. UI 设计规范

### 3.1 设计语言（一句话）

> 白纸上摊开的便签纸：大量留白、一根 1dp 细线分隔、一种蓝做强调、信息密度低但层级清楚。

四条硬规则（评审时用来卡住"AI 模板感"）：

1. **不用渐变**，不用大面积彩色容器；彩色只出现在小面积状态点、标签、图标。
2. **一个页面最多一个浮起层**（一张白卡 / 一个底部面板），其余靠留白和分割线。
3. **阴影几乎不用**：卡片用 `1dp` 描边 + 极浅背景区分层级，仅悬浮按钮和底部面板给阴影。
4. **动效只服务空间关系**：内容从哪里来、到哪里去，不做装饰性弹跳。

### 3.2 颜色令牌

浅色模式

| 令牌 | 值 | 用途 |
|---|---|---|
| `brandPrimary` | `#7A9CC6` | 主按钮、选中态、强调 |
| `brandPrimaryPressed` | `#6B8DB8` | 按下 |
| `brandContainer` | `#EDF3FA` | 选中 chip、图标底 |
| `bgCanvas` | `#FBFBFC` | 页面背景 |
| `bgSurface` | `#FFFFFF` | 卡片、输入框 |
| `bgSurfaceAlt` | `#F4F6F8` | 分组底、占位图 |
| `lineHairline` | `#E8EAED` | 1dp 分割线/描边 |
| `textPrimary` | `#1E2226` | 标题、正文 |
| `textSecondary` | `#6B7280` | 摘要、说明 |
| `textTertiary` | `#9CA3AF` | 时间戳、占位符 |
| `stateSuccess` | `#6BA885` | 有效期内 / 保存成功 |
| `stateWarning` | `#D3A05F` | 剩 < 24h |
| `stateDanger` | `#C97C76` | 剩 < 1h、删除 |
| `stateDangerText` | `#B25E58` | 深一档，用于文字（对比度） |
| `overlayScrim` | `#33202626` | 弹窗遮罩 |

深色模式

| 令牌 | 值 |
|---|---|
| `brandPrimary` | `#9CB9DA` |
| `brandPrimaryPressed` | `#8AA8CB` |
| `brandContainer` | `#243140` |
| `bgCanvas` | `#111315` |
| `bgSurface` | `#191C1F` |
| `bgSurfaceAlt` | `#22262A` |
| `lineHairline` | `#2C3136` |
| `textPrimary` | `#E9EBEE` |
| `textSecondary` | `#9BA3AD` |
| `textTertiary` | `#767E88` |
| `stateSuccess` | `#7FB79A` |
| `stateWarning` | `#DDB07A` |
| `stateDanger` | `#D08C86` |

深色模式**不使用纯黑**（#000），也不用 Material 3 默认 tonal 自动生成 —— 令牌手写，保证对比度（正文 ≥ 4.5:1）。

### 3.3 字体层级

不打包自定义字体（体积 + 授权），使用系统字体（小米 MiSans / 华为 HarmonyOS Sans / 其他设备 Roboto），通过字重和字距做层级。

| 令牌 | 字号 / 行高 / 字重 | 用途 |
|---|---|---|
| `displayBrand` | 28 / 36 / 600，字距 -0.4 | 首页「念匣」 |
| `titleLarge` | 20 / 28 / 600 | 页面标题 |
| `titleMedium` | 16 / 24 / 600 | 卡片标题、弹窗标题 |
| `bodyLarge` | 15 / 24 / 400 | 详情正文 |
| `bodyMedium` | 14 / 22 / 400 | 卡片摘要、设置项说明 |
| `labelMedium` | 12 / 16 / 500 | 时间、剩余时间、chip |
| `labelSmall` | 11 / 14 / 500，字距 0.2 | 分类标签、徽标 |

字体缩放：跟随系统，上限 1.3×；`label` 类不缩放（避免卡片撑破），`body` 与 `title` 缩放。

### 3.4 间距与形状

- 栅格：4dp 基准；页面左右边距 **20dp**；区块间距 24dp；列表项间距 **12dp**。
- 卡片圆角 **16dp**，输入框 **14dp**，Chip/按钮 **12dp**（按钮 48dp 高度全圆角会显得廉价，用 12dp），底部面板顶部 24dp，弹窗 20dp。
- 主按钮高度 **50dp**，次按钮 44dp，图标按钮热区 ≥ 48dp。
- 图标：Material Symbols Rounded，线性，`stroke` 风格，尺寸 20/24dp，不用彩色填充图标。
- 点击热区最小 48×48dp；列表项整行可点。

### 3.5 核心组件（统一封装，禁止各页自己写一份）

| 组件 | 规格要点 |
|---|---|
| `MemoryCard` | 白底 + 1dp 描边，圆角 16，内边距 16；上排：类型图标 + 标题（1 行省略）+ 置顶针；中排：摘要 2 行；下排：剩余时间 pill + 分类 chip + 时间。有图时右侧 64×64 圆角 12 缩略图 |
| `ExpiryPill` | 胶囊，按剩余时间换色：>24h 中性灰 / <24h 橙 / <1h 红 / 已归档 灰；文案规则见 §7.3 |
| `CategoryChip` | 未选：透明底 + 描边；选中：`brandContainer` 底 + `brandPrimary` 文字；高度 32dp |
| `QuickCaptureBar` | 首页顶部一组：一个大按钮「记一笔」+ 两个图标按钮（图片 / 语音） |
| `EmptyState` | 自绘矢量图形（见 §3.7）+ 标题 + 一句文案 + 主按钮，整体垂直居中偏上 1/3 |
| `ConfirmDialog` | 标题 + 说明 + 「取消」/ 危险色确认，危险操作按钮文字用动词（「删除」「清空」） |
| `UndoSnackbar` | 底部浮出，圆角 12，3.5 秒，带「撤销」 |
| `SectionHeader` | 12sp 全大写风格中文标题 + 可选右侧「管理」 |
| `BottomSheetPanel` | 筛选/分类选择统一用 `ModalBottomSheet`，顶部 24dp 圆角，带拖拽手柄 |
| `AudioPlayerBar` | 播放/暂停 + 波形状进度条 + 时长，拖动 seek |
| `ImageThumb` | Coil 加载，加载中 `bgSurfaceAlt` 占位 + 居中细环，失败显示断链图标 |

### 3.6 动效规范

| 场景 | 时长 / 曲线 |
|---|---|
| 页面进入 | 260ms `FastOutSlowInEasing`，横向 24dp + 淡入 |
| 页面退出 | 200ms |
| 卡片展开详情 | 共享元素（标题/图片）300ms |
| 列表项新增 | `animateItemPlacement`，淡入 + 上移 8dp，220ms |
| 删除 | 高度收缩 + 淡出，180ms |
| 按钮按下 | scale 0.97，80ms |
| 底部面板 | 系统默认 spring（medium），不覆盖 |
| 剩余时间数字变化 | 交叉淡入 150ms，不做跳动 |

系统开启「移除动画」时全部降级为直接切换。

### 3.7 空状态插画

不用第三方插画库。用 Canvas 画极简线稿：一个半开的盒子 + 两张飘出的纸片，`brandPrimary` 描边 1.5dp，透明度 60%。四个空状态各换文案与细微差别（首页/搜索无结果/归档为空/回收站为空），同一条线稿复用，避免风格不一。

### 3.8 深色模式与主题实现

- 单一 `MomentBoxTheme(themeMode, content)`，内部读取 DataStore 的 `themeMode`（LIGHT/DARK/SYSTEM）。
- 关闭 Material 3 动态取色（`dynamicColor = false`）：品牌色不能被用户壁纸冲掉。
- `EdgeToEdge` + `WindowInsets` 正确处理状态栏/导航栏；状态栏图标颜色随主题切换。

---

## 4. 数据库设计（Room）

数据库名 `momentbox.db`，版本 `1`，开启 `exportSchema = true`，schema 目录纳入版本库（用于后续迁移测试）。

### 4.1 `memory` 记忆表

| 列 | 类型 | 约束 | 说明 |
|---|---|---|---|
| `id` | TEXT | PK | UUID v4 |
| `title` | TEXT | NOT NULL, 默认 '' | 允许空标题，UI 用内容首行兜底 |
| `content` | TEXT | NOT NULL, 默认 '' | 纯文本 |
| `recordType` | TEXT | NOT NULL | `TEXT` / `IMAGE` / `AUDIO`（主类型） |
| `categoryId` | TEXT | NOT NULL, FK -> `category.id` | 删除分类时迁移到「其他」 |
| `status` | TEXT | NOT NULL, 默认 `ACTIVE` | `ACTIVE` / `ARCHIVED` / `TRASHED` |
| `isPinned` | INTEGER | NOT NULL, 默认 0 | 置顶 |
| `createdAt` | INTEGER | NOT NULL | epoch millis |
| `updatedAt` | INTEGER | NOT NULL | epoch millis |
| `expiresAt` | INTEGER? | 可空 | **null = 永久**；否则为 epoch millis |
| `archivedAt` | INTEGER? | 可空 | 实际归档时刻 |
| `reminderAt` | INTEGER? | 可空 | 绝对提醒时刻（保存时按偏移算好） |
| `reminderEnabled` | INTEGER | NOT NULL, 默认 1 | 单条提醒开关 |
| `trashedAt` | INTEGER? | 可空 | 软删除时刻，30 天后清理 |
| `searchText` | TEXT | NOT NULL, 默认 '' | 冗余小写聚合（标题+内容+标签+分类名），供 LIKE 搜索 |
| `summary` | TEXT | NOT NULL, 默认 '' | 列表摘要，保存时截断到 120 字 |

索引：`(status, expiresAt)`、`(createdAt)`、`(categoryId)`、`(isPinned, createdAt)`。

> `searchText` 是刻意的反范式：中文全文检索用 FTS 需要分词器（`simple`/`unicode61` 对中文无效，会把整段当一个 token），引入 ICU 或 trigram 会显著增加复杂度与体积。个人量级（数千条）用 `LIKE '%q%'` 完全够用，且中文子串命中准确。数据量增长后再平滑升级到 FTS4 trigram，不影响上层接口。

### 4.2 `category` 分类表

| 列 | 类型 | 说明 |
|---|---|---|
| `id` | TEXT PK | 系统分类用固定 id：`life` `travel` `express` `shopping` `work` `other` |
| `name` | TEXT NOT NULL | 显示名 |
| `iconKey` | TEXT NOT NULL | 图标键，映射到内置图标表 |
| `colorKey` | TEXT NOT NULL | 色令牌键，如 `blue` `green` `amber` |
| `sortOrder` | INTEGER NOT NULL | 自定义排序 |
| `isSystem` | INTEGER NOT NULL | 1 = 不可删除、不可改名 |
| `createdAt` | INTEGER NOT NULL | |

唯一索引：`(name)` 不区分大小写（或写入时规范化后唯一）。预置 6 个系统分类（生活/出行/快递/购物/工作/其他）。

### 4.3 `tag` + `memory_tag`

- `tag(id TEXT PK, name TEXT NOT NULL, normalized TEXT NOT NULL UNIQUE, usageCount INTEGER NOT NULL, createdAt INTEGER NOT NULL)`
- `memory_tag(memoryId TEXT, tagId TEXT, PRIMARY KEY(memoryId, tagId))` + 外键级联删除
- 用途：标签云、按标签搜索、改名不丢关联。保存记录时在事务里 upsert 标签并更新 `usageCount`，清理 `usageCount = 0` 的孤儿标签。
- 界面上标签以 `#停车位` 形式展示，最多显示 3 个。

### 4.4 `attachment` 附件表

| 列 | 类型 | 说明 |
|---|---|---|
| `id` | TEXT PK | UUID |
| `memoryId` | TEXT NOT NULL, FK 级联 | |
| `kind` | TEXT NOT NULL | `IMAGE` / `AUDIO` |
| `relativePath` | TEXT NOT NULL | 相对 `filesDir` 的路径，**绝不存绝对路径**（重装/迁移后仍有效） |
| `mimeType` | TEXT NOT NULL | `image/jpeg`、`audio/mp4` |
| `sizeBytes` | INTEGER NOT NULL | |
| `width` / `height` | INTEGER? | 仅图片 |
| `durationMs` | INTEGER? | 仅音频 |
| `caption` | TEXT NOT NULL 默认 '' | 图注 |
| `sortOrder` | INTEGER NOT NULL | 图片排序 |
| `state` | TEXT NOT NULL | `READY` / `PENDING`（录制中/拷贝中临时态，崩溃后清理） |
| `createdAt` | INTEGER NOT NULL | |

索引：`(memoryId, sortOrder)`。

### 4.5 删除与生命周期的状态机

```
          保存                 到期(自动)             用户恢复/延长
  [新建] ------> ACTIVE ------------------> ARCHIVED -----------> ACTIVE
                  |                            |
                  | 用户删除                    | 用户删除
                  v                            v
              TRASHED <------------------------+
                  |
                  | 30 天后 / 手动清空
                  v
             [物理删除：行 + 附件文件]
```

规则：
- 只有 `TRASHED` 会被物理删除，`ARCHIVED` 永久保留。
- 物理删除必须同时删附件文件；反过来，附件文件删失败不能留下脏指针（删除走"先事务删行，再异步删文件，失败进 `pendingDelete` 队列重试"）。
- 归档是**幂等**操作，重复执行不改变 `archivedAt`。

### 4.6 迁移策略

- `version = 1` 起步，`exportSchema = true`，schema JSON 提交到仓库。
- 纯加列/加表：`AutoMigration(from, to)`（Room 2.6 支持）。
- 涉及数据改写（例如以后把 `searchText` 换成 FTS）：写 `Migration` 的手写 SQL + 迁移测试（`MigrationTestHelper`，instrumented）。
- **任何情况下不 `fallbackToDestructiveMigration()`**（会清空用户数据，违背"可靠"要求）。
- 应用内提供 `PRAGMA user_version` 校验失败时的兜底：复制数据库到 `db_corrupt_backup/` 再重建空库，保证不闪退、数据可人工恢复。

---

## 5. 项目目录结构

单模块（`:app`）+ 清晰分包。不上多模块：手机 CI 上多模块只会拖慢构建、增加失败面，收益为 0。

```
MomentBox/
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle/libs.versions.toml          # 版本统一管理
├─ gradle.properties
├─ .github/workflows/android.yml      # GitHub Actions 构建
├─ keystore.properties.example
├─ docs/
│  └─ phase1-design.md                # 本文档
└─ app/
   ├─ build.gradle.kts
   ├─ proguard-rules.pro
   └─ src/main/
      ├─ AndroidManifest.xml
      ├─ res/
      │  ├─ values/strings.xml  (默认中文)
      │  ├─ values-en/strings.xml       # 预留，P2 才补齐
      │  ├─ drawable/                   # 图标、空状态矢量图
      │  ├─ xml/                        # widget info、backup rules、file_paths
      │  └─ mipmap-anydpi-v26/          # adaptive icon
      └─ java/com/momentbox/app/
         ├─ MomentBoxApp.kt             # Application、DI 容器、全局协程作用域
         ├─ MainActivity.kt             # 单 Activity + 深链接收
         ├─ core/
         │  ├─ time/Clock.kt            # 可注入时钟（测试用）
         │  ├─ time/TimeFormatter.kt    # 剩余时间/相对时间文案
         │  ├─ text/TextUtils.kt        # 摘要截断、高亮切分
         │  ├─ result/UiState.kt        # Loading/Empty/Content/Error 包装
         │  └─ ext/                     # Flow/Density/Context 扩展
         ├─ data/
         │  ├─ local/
         │  │  ├─ MomentBoxDatabase.kt
         │  │  ├─ entity/  (MemoryEntity, CategoryEntity, TagEntity, MemoryTagCrossRef, AttachmentEntity)
         │  │  ├─ dao/     (MemoryDao, CategoryDao, TagDao, AttachmentDao, SearchDao)
         │  │  ├─ converter/TypeConverters.kt
         │  │  └─ seed/CategorySeeder.kt
         │  ├─ prefs/SettingsDataStore.kt      # 主题、默认值、引导标记、搜索历史
         │  ├─ file/AttachmentStore.kt         # 私有目录读写、缩略图、容量统计、清理
         │  ├─ audio/AudioRecorder.kt          # MediaRecorder 封装（暂停/继续/计时）
         │  ├─ audio/AudioPlayer.kt            # MediaPlayer 封装 + 进度流
         │  ├─ backup/BackupManager.kt         # 导出/导入 zip
         │  ├─ repository/MemoryRepositoryImpl.kt
         │  ├─ repository/CategoryRepositoryImpl.kt
         │  └─ mapper/Mappers.kt
         ├─ domain/
         │  ├─ model/    (Memory, Category, Attachment, Tag, RecordType, MemoryStatus, ExpiryOption, ReminderOption)
         │  ├─ repository/ (MemoryRepository, CategoryRepository, SettingsRepository 接口)
         │  ├─ usecase/
         │  │  ├─ CreateMemoryUseCase.kt
         │  │  ├─ UpdateMemoryUseCase.kt
         │  │  ├─ ArchiveExpiredUseCase.kt      # 核心
         │  │  ├─ RestoreMemoryUseCase.kt
         │  │  ├─ ExtendExpiryUseCase.kt
         │  │  ├─ TrashMemoryUseCase.kt
         │  │  ├─ PurgeTrashUseCase.kt
         │  │  ├─ SearchMemoriesUseCase.kt
         │  │  ├─ PredictCategoryUseCase.kt     # 智能分类
         │  │  └─ ScheduleReminderUseCase.kt
         │  └─ classify/CategoryRules.kt        # 关键词规则表
         ├─ work/
         │  ├─ ExpiryWorker.kt          # 每小时 + 打开 App 时
         │  ├─ ReminderWorker.kt        # 单条提醒，唯一任务
         │  ├─ TrashPurgeWorker.kt      # 每天
         │  └─ WorkerScheduler.kt
         ├─ widget/
         │  ├─ QuickCaptureWidget.kt    # Glance
         │  ├─ RecentMemoriesWidget.kt  # Glance
         │  └─ WidgetUpdater.kt
         ├─ ui/
         │  ├─ theme/  (Color.kt, Type.kt, Shape.kt, Spacing.kt, Theme.kt)
         │  ├─ component/ (MemoryCard, ExpiryPill, CategoryChip, EmptyState, ConfirmDialog, ...)
         │  ├─ navigation/ (MomentBoxNavHost.kt, Routes.kt, DeepLinks.kt, BottomBar.kt)
         │  └─ screen/
         │     ├─ onboarding/
         │     ├─ home/
         │     ├─ editor/
         │     ├─ detail/
         │     ├─ timeline/
         │     ├─ search/
         │     ├─ profile/
         │     ├─ archive/
         │     ├─ trash/
         │     ├─ settings/
         │     └─ about/
         └─ di/ServiceLocator.kt
```

每个 `screen` 目录内固定三件套：`XxxScreen.kt`（纯 UI，无 ViewModel 依赖外的逻辑）、`XxxViewModel.kt`、`XxxUiState.kt`。

依赖注入：**不引入 Hilt**。理由：单人项目 + 单模块，Hilt 的 KSP 增量编译和 CI 首次构建开销明显，出错信息晦涩。改用 `ServiceLocator`（Application 暴露，ViewModel 用 `viewModelFactory` 构造）。这是明确的取舍，不是偷懒。

---

## 6. 技术架构

### 6.1 分层与数据流

```
Compose Screen
     │ 事件
     ▼
ViewModel (StateFlow<UiState>)
     │
     ▼
UseCase（业务规则：过期判定、分类推断、提醒排期）
     │
     ▼
Repository（接口在 domain，实现在 data）
     ├─ Room DAO (Flow)
     ├─ DataStore (Flow<Settings>)
     └─ AttachmentStore (文件 IO, Dispatchers.IO)
```

- 单向数据流：UI 只发事件，状态只从 ViewModel 流出。
- 所有耗时操作在 `Dispatchers.IO`；文件写入用 `withContext(IO)`。
- 错误不吞：Repository 返回 `Result` 或抛异常由 ViewModel 捕获转为 `UiState.Error` + 可读文案。

### 6.2 过期判定的双保险（核心机制）

1. **读时算**：所有"有效列表"查询条件为
   `status = 'ACTIVE' AND (expiresAt IS NULL OR expiresAt > :now)`。
   即使归档任务从未运行（手机长期关机、后台被杀），首页也不会出现过期记录。
2. **写时归档**：`ArchiveExpiredUseCase` 把 `status='ACTIVE' AND expiresAt <= now` 的行改为 `ARCHIVED` 并写 `archivedAt`（`WHERE` 条件里带状态，保证幂等）。
   触发点：App 冷启动、`ON_START`、每小时 `ExpiryWorker`、系统时间/时区变化广播。
3. **UI 计时**：ViewModel 内 `tick = flow { while(true) { emit(now); delay(30s) } }`，
   用 `combine(dataFlow, tick)` 让"剩余 5 分钟"这类文案自然翻页；页面退到后台时自动停止（`stateIn(WhileSubscribed(5s))`），不耗电。

时间来源统一走 `Clock` 接口（`SystemClock` 实现 + `FakeClock` 测试实现），**不允许**在业务代码里直接 `System.currentTimeMillis()`。

### 6.3 提醒调度

- 每条形如 `ReminderWorker` 的 `OneTimeWorkRequest`，`uniqueWorkName = "reminder_${id}"`，`ExistingWorkPolicy.REPLACE`。
- 初始延迟 = `reminderAt - now`；记录保存/编辑/改有效期时重排；关闭提醒或删除时 `cancelUniqueWork`。
- Worker 内**再校验一次**：记录是否还存在、是否已归档/删除、`reminderAt` 是否仍匹配。不符则直接退出（避免幽灵通知）。
- 通知渠道 `expiry_reminder`，重要性 `DEFAULT`；同一分钟的多条提醒合并为一条摘要式通知（`InboxStyle`）。
- 精度说明：WorkManager 在 Doze 下可能延迟数分钟到十几分钟。v1 接受此精度，并在设置页写明「提醒可能会有几分钟误差」；P2 再提供「精确提醒」开关（申请 `SCHEDULE_EXACT_ALARM`）。
- 首次保存记录后，若通知权限未授予，用一次性说明卡片引导开启（而不是冷启动就弹）。

### 6.4 附件与文件管理

- 目录：`filesDir/attachments/images/yyyyMM/uuid.jpg`、`filesDir/attachments/audio/uuid.m4a`。
- 拍照/选图后**复制**进私有目录（不保留 content:// 引用，避免授权失效导致图裂）。
- 单图压缩：长边 ≤ 1920px，JPEG 质量 85；生成 300px 缩略图用于列表（`thumb_` 前缀）。
- 录音：`MediaRecorder`，`AAC 44.1kHz 96kbps / .m4a`；暂停用 `pause()/resume()`（API 24+），录制中每 1s 更新时长。
- 容量：设置页显示占用（数据库 + 图片 + 音频），「清理缓存」= 删缩略图 + 压缩临时目录，不删原图。

### 6.5 权限清单（最少必要）

| 权限 | 时机 | 拒绝后的表现 |
|---|---|---|
| `RECORD_AUDIO` | 首次点"语音"时 | 提示卡片 + 引导去设置，文字/图片仍可用 |
| `POST_NOTIFICATIONS` (33+) | 首次保存后 | 设置页显示"提醒已关闭"可跳系统设置 |
| 相机 | **不申请权限**，走 `ACTION_IMAGE_CAPTURE` + FileProvider | 无相机应用时提示 |
| 相册 | **不申请权限**，走系统 Photo Picker (`PickVisualMedia`) | 旧系统自动回退到 SAF |
| `INTERNET` | **不申请** | — |

无网络的直接结果：App 没有联网能力，记录在物理上无法离开设备。这是最强的隐私承诺，也省掉所有合规纠结。

`android:allowBackup="false"` + `dataExtractionRules` 同时排除（避免记录被备份到云端），数据迁移依靠导出功能。

### 6.6 构建与 CI（GitHub Actions）

本地在手机 proot 里跑 Android SDK 不可行（无 KVM、内存不足、Gradle 下载数 GB）。所以构建固定在 GitHub Actions：

- 触发：`push` 到 `main`、`workflow_dispatch`。
- 环境：`ubuntu-latest` + JDK 17（temurin）+ `gradle/actions/setup-gradle`。
- 任务：`./gradlew ktlintCheck testDebugUnitTest assembleRelease`
- 签名：从 Secrets 读取 `KEYSTORE_BASE64` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` / `KEY_PASSWORD`，解出 keystore 后签名。**必须用固定 keystore**，否则每次 CI 生成的签名不同，装新版本要卸载重装、数据全丢。
- 产物：`app/build/outputs/apk/release/app-release.apk` 上传为 artifact，同时可用于 `gh run download`。
- 下载路径：最终 APK 落到 `/sdcard/Download/DSH-Go/`（按本机约定）。

### 6.7 测试范围

| 层 | 内容 | 工具 |
|---|---|---|
| 单元 | `ArchiveExpiredUseCase`（过期/未过期/永久/幂等/批量）、`PredictCategoryUseCase`（规则命中/无命中/多规则优先级）、`TimeFormatter`（各区间文案）、摘要截断、导入版本校验 | JUnit4 + coroutines-test + FakeClock + Room in-memory |
| UI | 首页空/有数据、卡片点击、保存流程 | Compose UI Test（Phase 6 补，非必须上 CI） |
| 迁移 | `MigrationTestHelper` | instrumented（本地/模拟器跑，CI 可选） |

CI 至少保证：编译通过 + 单元测试全绿。

---

## 7. 关键细节规格

### 7.1 有效期选项到 `expiresAt` 的映射

`expiresAt = now + offset`；「永久」写 `null`；「自定义」用 `DatePicker` + `TimePicker`，选择过去时间时禁用确认并提示。

### 7.2 智能分类规则（按顺序匹配，先命中先用）

| 优先级 | 分类 | 关键词（任一命中） |
|---|---|---|
| 1 | 快递 | 快递、取件码、驿站、丰巢、菜鸟、包裹、柜子、取件 |
| 2 | 出行 | 停车、车位、车牌、地铁、机场、高铁、航班、酒店房间、房卡、登机 |
| 3 | 购物 | 型号、价格、比价、链接、优惠、尺码、下单、库存 |
| 4 | 工作 | 会议、工位、密码、账号、对接、需求、周报、客户 |
| 5 | 生活 | Wi-Fi、wifi、密码、门禁、借用、借出、物业、钥匙 |
| 6 | 其他 | 无命中时的兜底（不显示"推荐"，静默选中默认分类） |

- 匹配文本 = 标题 + 内容，转小写；英文关键词做词边界判断（避免 `price` 命中 `priceless` 之类的误伤）。
- 只在**标题或内容变化且用户未手动改过分类**时触发（记录一个 `categoryTouched` 标志），避免边打字边跳分类。
- 无命中时使用设置里的"默认分类"。

### 7.3 剩余时间文案

| 剩余 | 文案 |
|---|---|
| 永久 | 「永久保存」 |
| > 1 天 | 「2 天后归档」 |
| 1~24 小时 | 「5 小时后归档」 |
| 1~60 分钟 | 「还剩 23 分钟」 |
| < 1 分钟 | 「即将归档」 |
| 已过期 | 「已归档」 |

分钟级文案只在详情页显示，列表页最小粒度到小时，减少视觉噪音。

### 7.4 回收站与撤销

- 删除 = 置 `status=TRASHED` + `trashedAt`，立即从所有列表消失，Snackbar 提供 3.5s 撤销。
- 回收站按删除时间倒序，顶部提示「将在 30 天后永久删除」。
- 每日 `TrashPurgeWorker` 清理 `trashedAt < now - 30d`；「清空回收站」需二次确认。

### 7.5 导出 / 导入格式

```
momentbox-backup-20261212-1930.zip
├─ meta.json        {"formatVersion":1,"appVersion":"1.0.0","exportedAt":..., "counts":{...}}
├─ memories.json    [{...memory 全字段, "tags":["..."], "attachments":[{...}]}]
├─ categories.json  [...]
└─ files/images/xxx.jpg
   files/audio/xxx.m4a
```

- 导出用 `ActivityResultContracts.CreateDocument("application/zip")`，用户选位置，不需要存储权限。
- 导入用 `OpenDocument`；先读 `meta.json` 校验 `formatVersion`，再让用户选「合并（保留现有，同 id 覆盖）」或「覆盖（清空现有）」。
- 导入全程在 IO 线程，显示进度；中途失败要回滚（先导入到临时库/临时目录，成功后再换入）。

### 7.6 小组件

- `QuickCaptureWidget`：一张 4×2 卡，品牌名 + 一句「记一笔」，点击整块进入空白编辑页（默认分类/有效期取设置）。
- `RecentMemoriesWidget`：4×3，标题栏 + 最多 3 条（标题 + 剩余时间），底部「查看全部」；点击条目深链到详情。
- 刷新：`updatePeriodMillis = 0`（关系统轮询），由 App 内数据变更时主动 `updateAll`，加上每小时 Worker 兜底；`onUpdate` 里用 `goAsync` 或 Glance 的 suspend 加载。

---

## 8. 依赖与版本建议

固定版本，用 `libs.versions.toml` 管理。这套组合是互相兼容的稳定组合（AGP 8.7.3 ↔ Gradle 8.11 ↔ Kotlin 2.0.21 ↔ KSP 2.0.21-1.0.28）。

| 依赖 | 版本 | 用途 |
|---|---|---|
| JDK | 17 | 构建 |
| Gradle | 8.11.1 | |
| AGP | 8.7.3 | |
| Kotlin | 2.0.21 | |
| Compose Compiler Gradle Plugin | 2.0.21 | Kotlin 2.0 起由该插件提供 |
| KSP | 2.0.21-1.0.28 | Room 注解处理 |
| compileSdk / targetSdk | 35 | |
| minSdk | **26**（Android 8.0） | 原生 `java.time`、通知渠道，覆盖面 > 98% |
| Compose BOM | 2024.12.01 | |
| `androidx.activity:activity-compose` | 1.9.3 | |
| `androidx.core:core-ktx` | 1.15.0 | |
| `androidx.lifecycle:lifecycle-*` | 2.8.7 | ViewModel、`collectAsStateWithLifecycle` |
| `androidx.navigation:navigation-compose` | 2.8.5 | 类型安全路由 |
| `androidx.room:room-*` | 2.6.1 | |
| `androidx.datastore:datastore-preferences` | 1.1.1 | |
| `androidx.work:work-runtime-ktx` | 2.10.0 | |
| `androidx.glance:glance-appwidget` | 1.1.1 | 小组件 |
| `io.coil-kt:coil-compose` | 2.7.0 | 图片 |
| `androidx.core:core-splashscreen` | 1.0.1 | 启动图 |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.7.3 | 类型安全路由 + JSON |
| `androidx.exifinterface:exifinterface` | 1.3.7 | 拍照方向修正 |
| 测试 | junit 4.13.2 / coroutines-test 1.9.0 / room-testing | |

刻意**不引入**：Hilt、Retrofit/OkHttp、Firebase、Accompanist、Media3（本地音频 `MediaPlayer` 足够，省 3MB）、任何统计分析 SDK。

---

## 9. 阶段划分与验收

| 阶段 | 交付 | 验收方式 |
|---|---|---|
| 1 设计与架构（本阶段） | 本文档 | 你确认，或提出修改（见 §10） |
| 2 基础搭建 | Gradle 工程、主题系统、导航骨架、Room 建库 + 6 个分类、首页 UI（真实数据） | 云端构建出 APK，可安装，可冷启动不崩，首页显示空状态 |
| 3 核心记录 | 文字/图片/语音新建、编辑、删除、详情页、分类与标签 | 真机全流程走通：拍 2 张图 + 录音 -> 保存 -> 详情播放 -> 编辑 -> 删除 -> 撤销 |
| 4 记忆管理 | 有效期、自动归档、回收站、时间线、搜索、通知 | 手改系统时间验证过期；杀进程后打开仍正确归档；通知能到 |
| 5 增强 | 两个小组件、导入导出、深色模式、设置、引导 | 桌面添加两种尺寸小组件、导出后清空再导入数据一致 |
| 6 测试优化 | 修编译/运行问题、权限与适配、构建说明 | CI 全绿，提供构建与安装文档 |

每个阶段结束都会给出：已完成 / 待完成 / 验证步骤 + 可安装 APK。

---

## 10. 需要你确认的 6 件事

1. **包名**：建议 `com.momentbox.app`。你有自己的域名前缀吗？包名一旦发版就不能改。
2. **最低系统版本**：建议 Android 8.0（minSdk 26）。如果要支持 7.x，得为时间处理引入 desugaring，代价是构建更复杂。
3. **语言**：界面先只做简体中文（字符串仍走资源文件，以后加英文容易）。要不要现在就做中英双语？
4. **签名 keystore**：CI 需要一个固定 keystore 才能保证后续版本能覆盖安装。我可以在本机生成一份给你保管，你把它存进 GitHub Secrets。是否同意？私钥不会出现在对话里。
5. **GitHub 仓库**：需要你提供仓库名（或让我用 `MomentBox` 新建），以及一个有 `repo` + `workflow` 权限的 PAT。这个在第二阶段开始前给我即可。
6. **构建产物形态**：默认出 `release` 签名 APK（更适合日常用，体积小）；如果你更想要 `debug` 版便于以后接日志排错，也可以两个都出。

---

## 11. 主要风险与对策

| 风险 | 影响 | 对策 |
|---|---|---|
| CI 首次构建依赖下载慢/失败 | 拿不到 APK | 配置 Gradle 缓存 + 重试；本地准备 `gradle-wrapper.jar` 提交入库 |
| 提醒精度不足 | 用户觉得"不准" | 设置页明说误差；读时算保证状态正确；P2 加精确提醒开关 |
| 录音中途被来电/被杀 | 音频损坏 | 录制中定期 flush；`state=PENDING` 附件在启动时清理并提示 |
| 图片选原图导致存储膨胀 | 占空间 | 保存时压缩 + 缩略图；设置页可视化占用 |
| 中文搜索用 LIKE 在超大数据量下变慢 | 卡顿 | 量级评估（万条内无感）；预留 FTS 升级路径 |
| 小组件被系统杀更新 | 显示旧数据 | 数据变更主动刷新 + Worker 兜底 + 显示"刚刚/5分钟前" |
| 手改系统时间 | 归档误判 | 时间统一走 `Clock`；监听 `ACTION_TIME_CHANGED` 重算；仅以 `expiresAt` 与当前时间比较，不做增量计算 |

---

## 12. 下一步

你确认 §10 的 6 个点（或直接说「按建议来」），我进入**第二阶段**：
初始化 Gradle 工程 -> 主题系统 -> 导航骨架 -> Room 建库与分类种子数据 -> 首页 UI（接真实 Flow，展示空状态与卡片）。
阶段二结束时交付一个能在 GitHub Actions 构建成功、可安装运行的 APK。
