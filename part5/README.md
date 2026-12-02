# PillPal — Part 5: 扫描 OCR

EE5415 个人项目 · 家庭智能药箱 App

本目录为**可独立打开、可构建**的 Android 工程，包含 Part 1（骨架 & 导航）+ Part 2（数据层）+ Part 3（领域层）+ Part 4（UI 界面）+ Part 5（扫描 OCR）。

## 本阶段范围（Part 5）

在 Part 4 基础上新增标签扫描与 OCR：

- **相机取景**：CameraX Preview + 居中取景框
- **文字识别**：ML Kit 中文文字识别（`text-recognition-chinese`，离线 bundled）
- **状态气泡**：就绪 / 识别中 / 请重试 / 识别成功
- **复核回填**：识别结果展示 → 确认后回填 Drug Form（预填药品名 / 过期日期 / 剂量）
- **手动录入 fallback**：跳过扫描直接进入空表单
- **相机权限**：`ActivityResultContracts.RequestPermission` 运行时申请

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
| Hilt | 2.47 |
| CameraX | 1.2.3 |
| ML Kit text-recognition-chinese | 16.0.0 |
| JUnit | 4.13.2 |
| compileSdk / targetSdk | 33 |
| minSdk | 26 |
| Java | 11 |

> 注：Hilt 由 2.48 调整为 2.47 —— 2.48 的 Gradle 插件依赖 Kotlin 1.9（`kotlin.enums.EnumEntries`），与本工程 Kotlin 1.8.22 冲突，会导致 `hiltAggregateDepsDebug`（单测 / 打包）失败。

## 新增目录结构

```
app/src/main/java/com/pillpal/
├── domain/
│   ├── MedicineLabelParser.kt            # OCR 文本 → 结构化字段（纯 Kotlin）
│   └── model/ParsedMedicineLabel.kt      # 解析结果（name / expiryDate / dosage）
└── ui/screens/scan/
    ├── ScanViewModel.kt                  # 相机权限 + OCR 状态机
    └── ScanScreen.kt                     # 取景 + 状态气泡 + 复核回填

app/src/test/java/com/pillpal/domain/
└── MedicineLabelParserTest.kt            # 解析器单元测试
```

## 关键实现说明

- **扫描流程**：`ImageCapture.takePicture`（内存回调）→ `InputImage.fromMediaImage` → `TextRecognizer.process` → `MedicineLabelParser.parse` → 状态机更新。
- **OCR 解析**（`MedicineLabelParser`）：优先「有效期/失效期/EXP」关键词后紧跟的日期，否则取全文第一个日期；剂量取「数字 + 单位」；药品名尽力取首个非关键词短行。
- **回填**：扫描结果通过 DrugForm 路由的可选 query 参数（`name` / `expiryDate` / `dosage`，URL 编码）回填，由 `DrugFormViewModel` 从 `SavedStateHandle` 读取预填。

## 如何构建 / 运行 / 测试

1. 用 **Android Studio** 打开 `part5/`，Sync 后运行 `app`（真机需授予相机权限）。
2. 跑单元测试：
   - Android Studio：右键 `app/src/test` → Run Tests in 'test'
   - 命令行：`.\gradlew.bat test`

## 说明

- ML Kit 中文识别为 bundled 模式，离线可用、首次初始化稍慢。
- 药品名识别为尽力而为（标签排版差异大），以表单中的复核为准。
- 手动录入与「重新扫描」确保识别失败时流程不中断。
