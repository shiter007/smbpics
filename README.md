# SMB图片查看器 (SMB Pics Viewer)

一个专为Android TV和移动设备设计的SMB网络共享图片浏览应用。通过SMB协议连接网络共享文件夹，以双图模式或网格浏览模式查看图片。

## 🌟 功能特性

### 核心功能
- **SMB协议支持**: 连接Windows、NAS等设备的网络共享
- **双图浏览模式**: 左右对比查看图片，适合大屏体验
- **网格浏览模式**: 4列网格布局，快速浏览图片缩略图
- **智能搜索**: 实时搜索图片文件
- **多种排序**: 支持按名称、大小、日期升序/降序排列

### 用户体验
- **Android TV优化**: 适配遥控器操作，支持Leanback模式
- **横屏设计**: 专为电视和横屏设备优化
- **连接记忆**: 保存连接设置，下次自动填充
- **流畅导航**: 支持分页浏览和快速切换

## 🚀 技术栈

- **开发语言**: Kotlin
- **构建工具**: Gradle 8.2+
- **最低支持**: Android API 21 (Android 5.0)
- **目标SDK**: Android API 34

### 主要依赖
```kotlin
// SMB协议支持
implementation 'com.hierynomus:smbj:0.11.5'

// 图片加载
implementation 'com.github.bumptech.glide:glide:4.16.0'

// 协程支持
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'

// UI组件
implementation 'androidx.leanback:leanback:1.0.0'  // TV支持
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
```

## 📱 应用架构

### 主要组件
- **MainActivity**: 主界面，管理双图/网格模式切换
- **SmbClient**: SMB连接和文件操作核心类
- **FileAdapter**: 网格浏览的RecyclerView适配器
- **ConnectionSettings**: 连接设置管理

### 文件结构
```
app/src/main/java/com/smbpics/
├── MainActivity.kt          # 主活动，UI控制
├── SmbClient.kt             # SMB客户端核心
├── FileAdapter.kt             # 文件列表适配器
└── ConnectionSettings.kt      # 连接配置管理
```

## 🔧 开发环境配置

### 环境要求
- Android Studio Arctic Fox 或更高版本
- JDK 8 或更高版本
- Gradle 8.2+

### 构建步骤
1. 克隆项目到本地
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接设备或启动模拟器
5. 点击运行按钮构建并安装

## 📋 使用说明

### 连接设置
1. 点击"连接"按钮
2. 填写SMB服务器信息：
   - 服务器地址: 如 `192.168.1.100`
   - 共享名称: 如 `photos`
   - 用户名: SMB用户名（可选）
   - 密码: SMB密码（可选）
3. 点击"连接"建立连接

### 浏览模式
- **双图模式**: 左右显示两张图片，适合大屏对比查看
- **网格模式**: 4列缩略图网格，快速浏览和选择

### 导航操作
- 上一页/下一页: 在双图模式中切换图片
- 搜索功能: 实时过滤图片文件
- 排序选项: 多种排序方式可选

## 🔒 权限说明

应用需要以下权限：
- **INTERNET**: 网络访问权限，用于SMB连接
- **ACCESS_NETWORK_STATE**: 网络状态检测

## 🎯 适配说明

### Android TV适配
- 支持Leanback Launcher
- 遥控器友好操作
- 横屏布局优化
- 大字体和高对比度显示

### 移动设备
- 支持触摸操作
- 自适应不同屏幕尺寸
- 支持横竖屏切换

## 🐛 已知问题

- 大文件加载可能需要较长时间
- 某些SMB服务器版本可能存在兼容性问题
- 网络不稳定时连接可能中断

## 📝 更新日志

### v1.0.0 (初始版本)
- ✨ SMB网络共享连接
- ✨ 双图浏览模式
- ✨ 网格浏览模式
- ✨ 图片搜索和排序
- ✨ Android TV支持

## 🤝 贡献指南

欢迎提交Issue和Pull Request来改进这个项目！

### 开发建议
1. 保持代码简洁和可读性
2. 添加适当的注释
3. 遵循Kotlin编码规范
4. 测试不同设备和Android版本

## 📄 开源协议

本项目采用MIT许可证 - 查看[LICENSE](LICENSE)文件了解详情。

## 🙏 致谢

- [SMBJ](https://github.com/hierynomus/smbj) - SMB协议Java实现
- [Glide](https://github.com/bumptech/glide) - 图片加载库
- Android Jetpack组件

---

**SMB图片查看器** - 让网络图片浏览变得简单高效！