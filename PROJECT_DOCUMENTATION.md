# 人生日历 APP 开发文档

## 项目概述

**项目名称**：人生日历 (LifeRecord)
**开发时间**：2024-12-15
**技术栈**：Kotlin + Jetpack Compose + Room + MVVM
**最低支持版本**：Android 8.0 (API 26)
**目标版本**：Android 14 (API 34)

## 核心功能

### 1. 三种视图模式

- **月视图**：按月份显示，每天一个格子，可左右切换月份，支持快速切换年份，今天的日期用蓝色边框高亮显示
- **年视图**：显示一整年12个月，按月分组展示，使用 LazyColumn 优化性能，今天的日期用蓝色边框高亮显示
- **人生视图**：显示从出生到预期寿命的所有年份，每年一行（52周），包含人生进度条和统计信息，包含今天的周用蓝色边框高亮显示

### 2. 记录功能

- **颜色标记**：三种简化的心情状态
  - 不错（浅红色 #FFB3BA）
  - 普通（淡蓝色 #BAE1FF）
  - 低落（深灰色 #4A4A4A）
- **笔记记录**：支持长文本输入（几千字），对话框占据屏幕90%高度
- **点击编辑**：点击任意日期格子可编辑该天的记录

### 3. 数据导出

- **CSV 格式**：包含 BOM，可用 Excel 直接打开，正确显示中文
- **JSON 格式**：结构化数据，便于程序处理
- **导出内容**：日期、星期、心情/状态、笔记内容
- **分享功能**：通过系统分享菜单发送到微信、邮件等

### 4. 自动填充功能

- **自动触发**：每次打开APP时自动执行，无需手动操作
- **智能填充范围**：从最后一次有记录的日期开始，到昨天为止，填充所有空白日期
- **首次使用特殊处理**：如果是第一次使用APP，不会做任何填充
- **自动标记**：空白日期自动标记为"普通"（淡蓝色 #BAE1FF）
- **自动备注**：自动添加备注"自动记录，似乎无事发生...."
- **使用场景示例**：
  - 12月10日：用户记录了当天 ✅
  - 12月11-13日：没有打开APP ❌
  - 12月14日：用户打开APP → 系统自动填充12月11、12、13日
- **静默执行**：后台自动完成，对用户透明

### 5. 个人配置

- **出生日期**：设置出生日期
- **预期寿命**：设置预期寿命（默认80岁）
- **统计信息**：显示已过天数、剩余天数、总天数

## 项目结构

```
app/src/main/java/com/example/liferecord/
├── data/                           # 数据层
│   ├── AppDatabase.kt             # Room 数据库
│   ├── ColorCategory.kt           # 颜色分类枚举（在 DayRecord.kt 中）
│   ├── Converters.kt              # Room 类型转换器
│   ├── Dao.kt                     # DAO 接口
│   ├── DayRecord.kt               # 日记录实体
│   ├── ExportService.kt           # 导出服务
│   ├── Repository.kt              # 数据仓库
│   ├── UserProfile.kt             # 用户配置实体
│   └── ViewMode.kt                # 视图模式枚举
│
├── ui/                            # UI 层
│   ├── theme/                     # 主题配置
│   │   └── Theme.kt
│   ├── EditDayDialog.kt           # 编辑日期对话框
│   ├── LifetimeView.kt            # 人生视图
│   ├── MainScreen.kt              # 主屏幕（月视图）
│   ├── SettingsScreen.kt          # 设置页面
│   └── YearView.kt                # 年视图
│
├── viewmodel/                     # ViewModel 层
│   └── MainViewModel.kt           # 主 ViewModel
│
└── MainActivity.kt                # 主活动

app/src/main/res/
├── mipmap-*/                      # 应用图标（各种分辨率）
├── values/
│   ├── strings.xml                # 字符串资源
│   └── themes.xml                 # 主题配置
└── xml/
    └── fileprovider_paths.xml     # FileProvider 配置

build.gradle                        # 项目依赖配置
settings.gradle                     # Gradle 设置
gradle.properties                   # Gradle 属性
```

## 关键技术实现

### 1. 数据库设计

#### DayRecord（日记录表）

```kotlin
@Entity(tableName = "day_records")
data class DayRecord(
    @PrimaryKey val date: String,           // 格式: "yyyy-MM-dd"
    val colorCategory: ColorCategory,       // 颜色分类
    val note: String                        // 笔记内容
)
```

#### UserProfile（用户配置表）

```kotlin
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,           // 单用户
    val birthDate: String,                  // 出生日期
    val expectedLifespan: Int = 80         // 预期寿命
)
```

### 2. 性能优化

#### 年视图优化

- 使用 `LazyColumn` 代替 `Column + verticalScroll`
- 按月分组，只渲染可见月份
- 使用 `remember` 缓存计算结果
- 添加 `key` 参数避免不必要的重组

#### 人生视图优化

- 使用 `LazyColumn` 懒加载年份
- 将记录 List 转换为 Map（O(1) 查找）
- 大量使用 `remember` 缓存
- 减小格子尺寸降低渲染压力

### 3. 数据导出

#### CSV 格式

```csv
日期,星期,心情/状态,笔记
2024-12-15,星期日,不错,"今天很开心"
```

#### JSON 格式

```json
{
  "exportDate": "2024-12-15",
  "totalRecords": 1,
  "records": [
    {
      "date": "2024-12-15",
      "dayOfWeek": "星期日",
      "category": "不错",
      "categoryColor": "#FFB3BA",
      "note": "今天很开心"
    }
  ]
}
```

## 依赖配置

### 主要依赖

```gradle
// Compose
implementation platform('androidx.compose:compose-bom:2023.10.01')
implementation 'androidx.compose.material3:material3'
implementation 'androidx.compose.material:material-icons-extended'

// Room 数据库
implementation "androidx.room:room-runtime:2.6.1"
implementation "androidx.room:room-ktx:2.6.1"
ksp "androidx.room:room-compiler:2.6.1"

// Lifecycle
implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2'

// Coroutines
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
```

### 重要配置

- 使用 KSP 代替 KAPT（性能更好）
- Kotlin 版本：1.9.10
- Gradle 版本：8.1.4

## 使用说明

### 基本操作

1. **首次使用**：在设置中配置出生日期和预期寿命
2. **记录日常**：点击日期格子，选择心情，添加笔记
3. **切换视图**：点击右上角日历图标循环切换三种视图
4. **导航**：
   - 月视图：左右箭头切换月份，底部按钮快速切换年份
   - 年视图：左右箭头切换年份
   - 人生视图：滚动查看，显示完整人生进度
5. **导出数据**：设置页面 → 数据管理 → 导出记录

### 颜色含义

- **浅红色**（#FFB3BA）- 不错：心情愉悦的一天
- **淡蓝色**（#BAE1FF）- 普通：平淡普通的一天
- **深灰色**（#4A4A4A）- 低落：情绪低落的一天
- **浅灰色**（#E0E0E0）- 未记录：还没有标记的日期

## 已知特性

### 默认值

- 默认出生日期：当前日期减25年
- 默认预期寿命：80岁
- 默认颜色：未记录（浅灰色）

### 文件位置

- 导出文件：保存在应用缓存目录
- 数据库：`/data/data/com.example.liferecord/databases/life_record_database`

## 后续改进方向

### 可能的功能扩展

1. **数据管理**
   
   - [ ] 导入功能（CSV/JSON）
   - [ ] 数据备份到云端
   - [ ] 自动备份功能

2. **界面优化**
   
   - [ ] 深色主题支持
   - [ ] 自定义颜色主题
   - [ ] 统计图表（心情趋势、记录统计）
   - [ ] 日历热力图

3. **记录增强**
   
   - [ ] 照片附件支持
   - [ ] 标签系统
   - [ ] 搜索功能
   - [ ] 筛选功能（按颜色、日期范围等）

4. **提醒功能**
   
   - [ ] 每日记录提醒
   - [ ] 未记录天数提醒

5. **社交功能**
   
   - [ ] 记录分享（图片形式）
   - [ ] 导出为长图

## 构建和运行

### 构建 APK

```bash
cd /Users/huan.tian/Desktop/record-app
./gradlew assembleDebug   # Debug 版本
./gradlew assembleRelease # Release 版本
```

### APK 位置

```
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release.apk
```

### 安装到设备

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 在 Android Studio 中运行

1. 打开项目：`open -a "Android Studio" /Users/huan.tian/Desktop/record-app`
2. 等待 Gradle 同步
3. 点击 Run 按钮（绿色三角）

## 关键文件说明

### MainViewModel.kt

- 管理所有业务逻辑
- 处理视图状态和数据流
- 导出功能实现

### MainScreen.kt

- 主界面，包含三种视图的切换逻辑
- 导航栏实现
- 视图模式管理

### EditDayDialog.kt

- 编辑对话框
- 颜色选择器（3种颜色）
- 长文本输入支持

### ExportService.kt

- CSV 导出（支持中文）
- JSON 导出
- 文件分享

## 常见问题

### Q: 如何修改颜色？

A: 编辑 `data/DayRecord.kt` 中的 `ColorCategory` 枚举

### Q: 如何增加新的视图模式？

A:

1. 在 `ViewMode.kt` 添加新的枚举值
2. 在 `MainScreen.kt` 的 when 语句中添加对应分支
3. 创建新的视图组件

### Q: 如何修改数据库结构？

A:

1. 修改实体类（DayRecord 或 UserProfile）
2. 更新 `AppDatabase.kt` 中的版本号
3. 添加数据库迁移逻辑（如需要）

### Q: 导出的文件在哪里？

A: 导出功能使用系统分享，文件在缓存目录，通过分享菜单发送

## 开发记录

### 2024-12-15 完成功能

- ✅ 基础项目结构
- ✅ 月视图、年视图、人生视图
- ✅ Room 数据库
- ✅ 三种颜色分类
- ✅ 长文本笔记支持
- ✅ 数据导出（CSV/JSON）
- ✅ 自定义应用图标
- ✅ 性能优化
- ✅ 今天日期高亮显示（蓝色边框）
- ✅ 智能自动填充历史空白（APP启动时自动触发，从最后记录到昨天）

### 技术难点及解决方案

1. **KAPT 兼容性问题** → 改用 KSP
2. **视图卡顿** → LazyColumn + Map 查找优化
3. **FileProvider 配置** → 添加 XML 配置和 Manifest 声明
4. **CSV 中文显示** → 添加 BOM 标记
5. **今天日期高亮** → 使用 Material3 主题色 + 边框高亮（月视图3dp，年视图2dp，人生视图1.5dp）
6. **自动填充历史空白** → ViewModel初始化时自动触发，从最后记录日期+1到昨天，静默执行

## 联系方式

项目位置：`/Users/huan.tian/Desktop/record-app`
构建时间：2024-12-15
最新 APK：`app/build/outputs/apk/debug/app-debug.apk`

---

**注意**：本文档记录了项目的完整实现过程，便于后续维护和功能扩展。
