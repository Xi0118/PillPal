# PillPal — Part 2: 数据层（本地存储）

EE5415 个人项目 · 家庭智能药箱 App

本目录为**可独立打开、可构建**的 Android 工程，包含 Part 1（骨架 & 导航）+ Part 2（数据层）。

## 本阶段范围（Part 2）

在 Part 1 基础上新增：

- Room 实体：`FamilyProfile`、`MedicineRecord`、`ReminderSchedule`、`ReminderOccurrence`、`ReminderResponse`
- 关系：profile 1—N medicine；medicine 1—N schedule；schedule 1—N occurrence；occurrence 0..1 response
- DAO 增删改查（全部通过 `Kotlin Flow` 观察）
- Repository（`ProfileRepository` / `MedicineRepository` / `ReminderRepository`）
- 数据库 + 类型转换器 + Hilt DI（数据库 `@Singleton`）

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
| compileSdk / targetSdk | 33 |
| minSdk | 26 |
| Java | 11 |

## 数据层目录结构（新增）

```
app/src/main/java/com/pillpal/
├── PillPalApplication.kt          # @HiltAndroidApp
├── data/
│   ├── model/
│   │   ├── RecurrenceType.kt      # ONCE / DAILY / WEEKLY / MONTHLY
│   │   ├── OccurrenceStatus.kt    # PENDING / TAKEN / SNOOZED / MISSED
│   │   └── ResponseAction.kt      # TAKEN / SNOOZED
│   ├── local/
│   │   ├── entity/
│   │   │   ├── FamilyProfile.kt
│   │   │   ├── MedicineRecord.kt
│   │   │   ├── ReminderSchedule.kt
│   │   │   ├── ReminderOccurrence.kt
│   │   │   └── ReminderResponse.kt
│   │   ├── relation/
│   │   │   ├── FamilyProfileWithMedicines.kt
│   │   │   ├── MedicineWithSchedules.kt
│   │   │   ├── ScheduleWithOccurrences.kt
│   │   │   └── OccurrenceWithResponse.kt
│   │   ├── dao/
│   │   │   ├── FamilyProfileDao.kt
│   │   │   ├── MedicineRecordDao.kt
│   │   │   ├── ReminderScheduleDao.kt
│   │   │   ├── ReminderOccurrenceDao.kt
│   │   │   └── ReminderResponseDao.kt
│   │   ├── Converters.kt          # LocalDate / LocalTime / Instant / 枚举 <-> 基元
│   │   └── PillPalDatabase.kt
│   ├── repository/
│   │   ├── ProfileRepository.kt
│   │   ├── MedicineRepository.kt
│   │   └── ReminderRepository.kt
│   └── di/
│       └── DatabaseModule.kt      # 提供数据库(单例) + DAO
└── ui/ ...                        # Part 1 的导航 + 5 屏（不变）
```

## 关系设计

| 关系 | 实现 |
|---|---|
| FamilyProfile 1—N MedicineRecord | `medicine_records.profileId` 外键 + `CASCADE` |
| MedicineRecord 1—N ReminderSchedule | `reminder_schedules.medicineId` 外键 + `CASCADE` |
| ReminderSchedule 1—N ReminderOccurrence | `reminder_occurrences.scheduleId` 外键 + `CASCADE` |
| ReminderOccurrence 0..1 ReminderResponse | `reminder_responses.occurrenceId` 唯一索引 |

## 如何构建 / 运行

1. 用 **Android Studio（Dolphin 2021.3.1 或更新）** 打开本目录（`part2/`）。
2. 首次 Sync 会下载 Hilt / Room 依赖（需联网访问 `google()` / `mavenCentral()`）。
3. Gradle JDK 选 **JDK 11**。
4. 运行 `app`。

命令行构建：

```powershell
.\gradlew.bat assembleDebug
```

## 说明

- 当前为**单模块 `:app`** 结构，数据层通过包（`data.*`）分层。
- Part 2 只做「存取」；过期分类、表单校验、提醒状态机等业务规则在 Part 3（领域层）实现。
- 枚举暂放在 `data/model`，Part 3 如需可上提到领域层。
