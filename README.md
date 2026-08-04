# 到期了（Expired）

一个简洁的安卓到期提醒 app，用 Kotlin + Jetpack Compose 写。圆环式可视化过期进度，长按卡片可快速操作。

## 功能

- 📦 **首页**：按到期时间从近到远展示所有物品，每张卡片都有圆环进度
- 🕒 **到期圆环**：环内红色部分代表已经过去的时长，整圈红 = 已过期
- ➕ **快速添加**：输入名称 + 数字 + 单位（分钟/小时/天/月/年），实时预览到期时间
- 🔁 **重新计时**：过期物品的详情页可一键重新计时，旧记录自动进历史
- 📜 **历史记录**：每次重新计时、删除都会留下"开始时间→结束时间"的历史
- 🖐️ **长按操作**：在首页长按任意卡片弹出"详情 / 重新计时 / 删除"
- 🔔 **到点通知**：通过精确闹钟在到期时间点响铃
- 🌙 **Material 3 主题**：干净、明亮、易操作

## 技术栈

- Kotlin 2.0 + Jetpack Compose + Material 3
- Hilt（DI）
- Room（数据库）
- Navigation Compose
- WorkManager（已集成，便于后续定时刷新）
- AlarmManager（精确闹钟）
- Coroutines + Flow（响应式数据流）

## 项目结构

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── kotlin/com/mavis/expired/
│   │   ├── ExpiredApp.kt              # Application + 通知通道
│   │   ├── MainActivity.kt            # Compose 入口
│   │   ├── data/
│   │   │   ├── model/                 # 实体（ExpireItem / HistoryRecord / ExpireUnit）
│   │   │   ├── db/                    # Room（DAO / Database / Converters）
│   │   │   └── repository/            # ExpireRepository
│   │   ├── di/                        # Hilt AppModule
│   │   ├── ui/
│   │   │   ├── theme/                 # Color / Typography / Theme
│   │   │   ├── components/            # 圆环 ExpireRing / 卡片 ExpireItemCard
│   │   │   ├── home/                  # 首页
│   │   │   ├── add/                   # 添加页
│   │   │   ├── detail/                # 详情页
│   │   │   ├── history/               # 历史页
│   │   │   └── permission/            # 权限引导
│   │   ├── notification/              # ExpireNotifier / AlarmReceiver / BootReceiver
│   │   ├── navigation/                # NavGraph
│   │   └── util/                      # TimeFormatter
│   └── res/                           # 资源（颜色、主题、图标、字符串）
├── build.gradle.kts
└── proguard-rules.pro
```

## 需要的权限

启动后会在引导页提示用户开启：

| 权限 | 用途 |
|---|---|
| `POST_NOTIFICATIONS` | 弹出到期通知（Android 13+ 需运行时授权） |
| `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` | 设置精确闹钟，确保准点提醒 |
| `RECEIVE_BOOT_COMPLETED` | 开机后自动恢复所有提醒 |
| `VIBRATE` | 通知震动 |
| `WAKE_LOCK` | 锁屏下能按时响铃 |
| `FOREGROUND_SERVICE` | 预留（后续可用于常驻检查） |

> ⚠️ Android 12+ 的"精确闹钟"权限在系统设置里是**单独的开关**，引导页会跳过去。
> 部分国产 ROM（小米/华为/OPPO/vivo）会**默认杀后台**，建议在系统设置里把 app 加到"电池白名单"和"自启动"。

## 如何运行

### 用 Android Studio（推荐）

1. Android Studio Hedgehog (2023.1.1) 或更新
2. 打开本目录，等待 Gradle Sync 完成（首次会下载依赖，比较久）
3. 选个 API 26+ 的设备/模拟器，点 ▶ Run

### 用命令行

```bash
# 需要本机有 Android SDK + JDK 17
./gradlew :app:installDebug      # 编译并安装 debug
./gradlew :app:assembleRelease   # 打 release 包
```

> 第一次打开项目时 Android Studio 会自动生成 `gradle/wrapper/`，无需手动放 wrapper jar。

## 数据库说明

- `expire_items`：当前所有到期提醒
- `history_records`：历史记录（重新计时 / 删除 时写入）
- 数据库文件 `expired.db` 位于 `getDatabasesDir()`，支持云备份

## 关键设计点

1. **圆环是动画的**：`ExpireRing` 用 `Animatable` 在 800ms 内从 0 滚动到当前进度，切换页面有"咕咚"一下的感觉。
2. **过期变红**：圆环用 sweep gradient 画，过期时整圈变为红→深红渐变。
3. **重新计时**：把当前 `startTime~expireAt` 这一段写入历史，再以 `now` 为新的 `startTime` 重算 `expireAt`。
4. **去重通知**：用 SharedPreferences 记一个 token，避免 BootReceiver 启动时重复弹已过期的通知。
5. **去抖**：添加页的到期时间会随分钟刷新（30s 一次），不用保存按钮也能预览。

## 后续可加

- [ ] 小组件（桌面 Glance）
- [ ] 重复周期（每周/每月自动重新计时）
- [ ] 标签 / 分类
- [ ] 主题切换
- [ ] 数据导出 JSON
- [ ] 国际化（i18n）
