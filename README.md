# 小账本 MoneyBook

一个自用 Android 本地记账 App。数据保存在手机本机 Room 数据库，不需要账号和网络。

## 已实现功能

- 记录收入和支出。
- 每笔记录包含金额、分类、日期、备注。
- 设置每月预计收入和预期储蓄金额。
- 首页自动计算：
  - 本月剩余可花金额 = 预计收入 - 预期储蓄 - 本月已支出
  - 每天平均可支配金额 = 本月剩余可花金额 / 本月剩余天数
- 按月查看收入、支出、目标储蓄、剩余天数。
- 支出分类统计。
- 明细列表支持筛选、编辑、删除。
- 分类管理支持新增和删除。
- 支持上一月/下一月切换。

## 默认分类

支出：餐饮、交通、购物、住房、娱乐、学习、医疗、人情、其他。

收入：工资、兼职、奖金、理财、其他。

## 构建 APK

本机需要安装 Android Studio，并安装 Android SDK Platform 35 与 Build Tools。

当前电脑已经在项目内准备了 Android SDK，并在 `C:\tmp` 准备了 JDK 17。推荐直接执行：

```powershell
.\scripts\build-debug-apk.ps1
```

如果你自己安装了 Android Studio/JDK 17，也可以在项目根目录执行：

```powershell
.\gradlew.bat assembleDebug
```

当前项目的脚本默认使用已缓存依赖离线构建；如果你升级依赖版本，需要先联网执行一次 Gradle 构建刷新缓存。

APK 位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

首版生成的是 debug APK，适合自用安装。手机安装时可能需要允许“安装未知来源应用”。

## 测试

核心预算计算有单元测试：

```powershell
.\gradlew.bat testDebugUnitTest
```
