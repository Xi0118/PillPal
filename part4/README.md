# PillPal — Part 4: UI 界面

EE5415 个人项目 · 家庭智能药箱 App

本目录为**可独立打开、可构建**的 Android 工程，包含 Part 1（骨架 & 导航）+ Part 2（数据层）+ Part 3（领域层）+ Part 4（UI 界面）。

## 本阶段范围（Part 4）

在 Part 3 基础上新增 UI 层（Compose + ViewModel + StateFlow）：

- **Home**：风险摘要条（过期/临期/有效三色计数）+ 今日用药列表 + 3 快捷磁贴
- **Drug Form**：三张可折叠卡片（药品信息 / 过期与存放 / 成员与提醒）+ 过期红色警告 + 绿色保存按钮
- **Expiry Centre**：三色摘要 + 按过期风险降序的药品列表
- **Family Profiles**：横向头像卡片 + 选中态 + 成员增删改
- ViewModel + UI State、空状态

## 技术栈与版本

| 技术 | 版本 |
|---|---|
| Android Gradle Plugin | 7.3.1 |
| Gradle | 7.5.1 |
| Kotlin | 1.8.22 |
| Compose Compiler | 1.4.8 |
| Compose BOM | 2023.06.01 |
| Navigation Compose | 2.6.0 |
| Room | 2.5.2 |
| Hilt | 2.48 |
| JUnit | 4.13.2 |
| compileSdk / targetSdk | 33 |
| minSdk | 26 |
| Java | 11 |

## UI 层目录结构（新增）

```
app/src/main/java/com/pillpal/ui/
├── components/
│   └── Components.kt            # MemberAvatar / EmptyState / ScreenHeader
├── navigation/
│   ├── Screen.kt                # 路由定义
│   └── AppNavHost.kt            # NavHost + 参数传递
├── theme/
│   ├── Color.kt                 # PillPalRed / PillPalAmber / PillPalGreen / PillPalTeal
│   └── Theme.kt                 # Material 3 主题
└── screens/
    ├── home/                    # HomeScreen + HomeViewModel
    ├── drugform/                # DrugFormScreen + DrugFormViewModel
    ├── expiry/                  # ExpiryCentreScreen + ExpiryCentreViewModel
    ├── family/                  # FamilyProfilesScreen + FamilyProfilesViewModel
    └── scan/                    # 占位屏（Part 5 实现）
```

## 关键实现说明

- **风险色语义**：`PillPalRed`（过期）/ `PillPalAmber`（临期）/ `PillPalGreen`（有效）。
- **过期中心排序**：按分类风险降序（过期 → 临期 → 有效），同类内按过期日期升序。
- **药品表单**：必填项（药品名 / 过期日期 / 成员）为硬错误，过期日期早于今天为警告（不阻止保存）。
- **家庭档案**：删除成员会级联删除其名下药品（Room 外键 `CASCADE`）。

## 如何构建 / 运行 / 测试

1. 用 **Android Studio** 打开 `part4/`，Sync 后运行 `app`。
2. 跑单元测试：
   - Android Studio：右键 `app/src/test` → Run Tests in 'test'
   - 命令行：`.\gradlew.bat test`

## 说明

- UI 通过 `collectAsStateWithLifecycle()` 订阅 ViewModel 的 `StateFlow`，业务规则（过期分类 / 表单校验）复用 Part 3 的领域层。
- PDF 导出（FR13）为可选功能，本阶段未实现，归入 Part 7。
- 扫描（FR03/04）仍在 Part 5 实现，当前为占位屏。
