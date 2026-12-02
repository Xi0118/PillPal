# PillPal — Part 3: 业务规则（领域层）

EE5415 个人项目 · 家庭智能药箱 App

本目录为**可独立打开、可构建**的 Android 工程，包含 Part 1（骨架 & 导航）+ Part 2（数据层）+ Part 3（领域层）。

## 本阶段范围（Part 3）

在 Part 2 基础上新增领域层（纯 Kotlin，无 Android 依赖）：

- 过期分类：`Expired` / `Expiring Soon` / `In Date`（`ExpiryClassifier`）
- 表单校验：必填、日期可解析、成员有效、过期警告（`MedicineFormValidator`）
- 提醒状态机：`Pending → Taken / Snoozed`，Snooze +10 分钟（`ReminderStateMachine`）
- 三个枚举上提到领域层（`OccurrenceStatus` / `ResponseAction` / `RecurrenceType`）
- JUnit 单元测试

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

## 领域层目录结构（新增）

```
app/src/main/java/com/pillpal/domain/
├── model/
│   ├── OccurrenceStatus.kt       # PENDING / TAKEN / SNOOZED / MISSED
│   ├── ResponseAction.kt         # TAKEN / SNOOZED
│   ├── RecurrenceType.kt         # ONCE / DAILY / WEEKLY / MONTHLY
│   ├── ExpiryCategory.kt         # EXPIRED / EXPIRING_SOON / IN_DATE
│   ├── MedicineFormInput.kt      # 表单输入
│   ├── MedicineFormValidation.kt # 校验结果（errors + warnings）
│   └── ReminderActionResult.kt   # 状态机结果
├── ExpiryClassifier.kt           # 过期分类
├── MedicineFormValidator.kt      # 表单校验
└── ReminderStateMachine.kt       # 提醒状态机

app/src/test/java/com/pillpal/domain/
├── ExpiryClassifierTest.kt
├── MedicineFormValidatorTest.kt
└── ReminderStateMachineTest.kt
```

## 关键规则

### 过期分类（FR11）

| 条件 | 分类 |
|---|---|
| 过期日期 < 今天 | `EXPIRED` |
| 今天 ≤ 过期日期 ≤ 今天 + 30 天 | `EXPIRING_SOON` |
| 过期日期 > 今天 + 30 天 | `IN_DATE` |

### 提醒状态机（FR09）

- 合法转换：`PENDING → TAKEN`、`PENDING → SNOOZED`（+10 分钟）。
- 其它状态再执行动作 → `Rejected`。

## 如何构建 / 运行 / 测试

1. 用 **Android Studio（Dolphin 2021.3.1 或更新）** 打开 `part3/`，Sync 后运行 `app`。
2. 跑单元测试：
   - Android Studio：右键 `app/src/test` → Run Tests in 'test'
   - 命令行：`.\gradlew.bat test`

## 说明

- 领域层为纯 Kotlin（`java.time`），不依赖 Android / Room，可独立单测。
- 三个枚举从 `data.model` 上提到了 `domain.model`，数据层（实体 / Converter）改为依赖领域层——符合「领域层为核心、数据层依赖领域层」的分层方向。
- 业务规则由 ViewModel / UI（Part 4）调用；过期分类、校验、状态机的具体接 UI 在后续 Part 完成。
