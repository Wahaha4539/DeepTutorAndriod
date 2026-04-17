# DeepTutor 安卓学习流、笔记与人格实现计划

> **供代理式执行者使用：** 必须使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 按任务逐项实施本计划。所有步骤使用复选框（`- [ ]`）跟踪。

**目标：** 在安卓基础能力和本地 RAG 之上，增加简化版 Guided Learning、轻量笔记编辑，以及 Persona 风格的导师模式。

**架构：** 构建三个聚焦模块，且它们都依赖现有的 `conversation` 编排层，而不是绕过它自行调用模型。`feature:learning` 负责步骤式学习会话与进度，`feature:notes` 负责轻量写作与从聊天保存内容，`feature:persona` 负责导师风格配置。共享状态继续保持本地优先，通过 Room / DataStore 持久化。

**技术栈：** Kotlin、Compose、Room、DataStore、Coroutines、Flow、JUnit、Turbine

---

## 范围与前提假设

本计划依赖 Plan A 与 Plan B 均已完成。

### 规划中的文件结构

- `android/core/model/src/main/java/com/deeptutor/android/core/model/LearningModels.kt`
- `android/core/model/src/main/java/com/deeptutor/android/core/model/NoteModels.kt`
- `android/core/model/src/main/java/com/deeptutor/android/core/model/PersonaModels.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/LearningSessionEntity.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/LearningStepEntity.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/NoteEntity.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/settings/PersonaPreferences.kt`
- `android/feature/learning/build.gradle.kts`
- `android/feature/learning/src/main/java/com/deeptutor/android/feature/learning/LearningPlanGenerator.kt`
- `android/feature/learning/src/main/java/com/deeptutor/android/feature/learning/LearningViewModel.kt`
- `android/feature/learning/src/main/java/com/deeptutor/android/feature/learning/LearningScreen.kt`
- `android/feature/notes/build.gradle.kts`
- `android/feature/notes/src/main/java/com/deeptutor/android/feature/notes/NotesViewModel.kt`
- `android/feature/notes/src/main/java/com/deeptutor/android/feature/notes/NotesScreen.kt`
- `android/feature/persona/build.gradle.kts`
- `android/feature/persona/src/main/java/com/deeptutor/android/feature/persona/PersonaPromptDecorator.kt`
- `android/feature/persona/src/main/java/com/deeptutor/android/feature/persona/PersonaScreen.kt`
- `android/feature/learning/src/test/java/com/deeptutor/android/feature/learning/LearningPlanGeneratorTest.kt`
- `android/feature/notes/src/test/java/com/deeptutor/android/feature/notes/NotesViewModelTest.kt`
- `android/feature/persona/src/test/java/com/deeptutor/android/feature/persona/PersonaPromptDecoratorTest.kt`

---

### 任务 1：添加学习流领域模型与本地进度模型

**文件：**
- Create: `android/core/model/src/main/java/com/deeptutor/android/core/model/LearningModels.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/LearningSessionEntity.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/LearningStepEntity.kt`
- Test: `android/feature/learning/src/test/java/com/deeptutor/android/feature/learning/LearningPlanGeneratorTest.kt`

- [ ] **步骤 1：先写学习路径生成失败测试**

```kotlin
package com.deeptutor.android.feature.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class LearningPlanGeneratorTest {
    @Test
    fun `generator creates three ordered steps`() {
        val generator = LearningPlanGenerator()
        val steps = generator.generate("Newtonian mechanics")

        assertEquals(3, steps.size)
        assertEquals(1, steps.first().index)
    }
}
```

- [ ] **步骤 2：运行学习流测试，确认先失败**

运行：`./gradlew :feature:learning:testDebugUnitTest --tests "com.deeptutor.android.feature.learning.LearningPlanGeneratorTest"`
预期：FAIL，提示 `LearningPlanGenerator` 未解析

- [ ] **步骤 3：写入最小学习模型与生成器**

```kotlin
package com.deeptutor.android.core.model

data class LearningStep(
    val id: String,
    val index: Int,
    val title: String,
    val summary: String,
    val isCompleted: Boolean,
)
```

```kotlin
package com.deeptutor.android.feature.learning

import com.deeptutor.android.core.model.LearningStep

class LearningPlanGenerator {
    fun generate(topic: String): List<LearningStep> = listOf(
        LearningStep("step-1", 1, "Foundations of $topic", "Learn the core ideas.", false),
        LearningStep("step-2", 2, "Applying $topic", "Work through examples.", false),
        LearningStep("step-3", 3, "Reviewing $topic", "Summarize and self-check.", false),
    )
}
```

- [ ] **步骤 4：再次运行学习流测试，确认通过**

运行：`./gradlew :feature:learning:testDebugUnitTest --tests "com.deeptutor.android.feature.learning.LearningPlanGeneratorTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/model/src/main/java/com/deeptutor/android/core/model/LearningModels.kt android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/LearningSessionEntity.kt android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/LearningStepEntity.kt android/feature/learning/src/test/java/com/deeptutor/android/feature/learning/LearningPlanGeneratorTest.kt android/feature/learning/src/main/java/com/deeptutor/android/feature/learning/LearningPlanGenerator.kt
git commit -m "feat(android): add guided learning models"
```

### 任务 2：添加轻量笔记与从聊天保存内容的流程

**文件：**
- Create: `android/core/model/src/main/java/com/deeptutor/android/core/model/NoteModels.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/NoteEntity.kt`
- Create: `android/feature/notes/build.gradle.kts`
- Create: `android/feature/notes/src/main/java/com/deeptutor/android/feature/notes/NotesViewModel.kt`
- Create: `android/feature/notes/src/main/java/com/deeptutor/android/feature/notes/NotesScreen.kt`
- Test: `android/feature/notes/src/test/java/com/deeptutor/android/feature/notes/NotesViewModelTest.kt`

- [ ] **步骤 1：先写笔记失败测试**

```kotlin
package com.deeptutor.android.feature.notes

import org.junit.Assert.assertEquals
import org.junit.Test

class NotesViewModelTest {
    @Test
    fun `save from chat creates note draft`() {
        val viewModel = NotesViewModel()
        viewModel.saveFromChat("Key physics summary")

        assertEquals("Key physics summary", viewModel.uiState.value.currentContent)
    }
}
```

- [ ] **步骤 2：运行笔记测试，确认先失败**

运行：`./gradlew :feature:notes:testDebugUnitTest --tests "com.deeptutor.android.feature.notes.NotesViewModelTest"`
预期：FAIL，提示 `NotesViewModel` 未解析

- [ ] **步骤 3：写入最小笔记功能**

```kotlin
package com.deeptutor.android.feature.notes

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotesUiState(
    val currentContent: String = "",
)

class NotesViewModel {
    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    fun saveFromChat(content: String) {
        _uiState.value = NotesUiState(currentContent = content)
    }
}
```

- [ ] **步骤 4：再次运行笔记测试，确认通过**

运行：`./gradlew :feature:notes:testDebugUnitTest --tests "com.deeptutor.android.feature.notes.NotesViewModelTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/model/src/main/java/com/deeptutor/android/core/model/NoteModels.kt android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/NoteEntity.kt android/feature/notes
git commit -m "feat(android): add lightweight notes flow"
```

### 任务 3：添加人格配置与 Prompt 装饰器

**文件：**
- Create: `android/core/model/src/main/java/com/deeptutor/android/core/model/PersonaModels.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/settings/PersonaPreferences.kt`
- Create: `android/feature/persona/build.gradle.kts`
- Create: `android/feature/persona/src/main/java/com/deeptutor/android/feature/persona/PersonaPromptDecorator.kt`
- Create: `android/feature/persona/src/main/java/com/deeptutor/android/feature/persona/PersonaScreen.kt`
- Test: `android/feature/persona/src/test/java/com/deeptutor/android/feature/persona/PersonaPromptDecoratorTest.kt`

- [ ] **步骤 1：先写人格装饰器失败测试**

```kotlin
package com.deeptutor.android.feature.persona

import org.junit.Assert.assertTrue
import org.junit.Test

class PersonaPromptDecoratorTest {
    @Test
    fun `decorator prefixes tutoring style instructions`() {
        val prompt = PersonaPromptDecorator().decorate(
            basePrompt = "Explain inertia",
            personaLabel = "Patient Tutor",
        )

        assertTrue(prompt.contains("Patient Tutor"))
    }
}
```

- [ ] **步骤 2：运行人格测试，确认先失败**

运行：`./gradlew :feature:persona:testDebugUnitTest --tests "com.deeptutor.android.feature.persona.PersonaPromptDecoratorTest"`
预期：FAIL，提示 `PersonaPromptDecorator` 未解析

- [ ] **步骤 3：写入最小人格功能**

```kotlin
package com.deeptutor.android.feature.persona

class PersonaPromptDecorator {
    fun decorate(basePrompt: String, personaLabel: String): String {
        return "Tutor style: $personaLabel\n\n$basePrompt"
    }
}
```

- [ ] **步骤 4：再次运行人格测试，确认通过**

运行：`./gradlew :feature:persona:testDebugUnitTest --tests "com.deeptutor.android.feature.persona.PersonaPromptDecoratorTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/model/src/main/java/com/deeptutor/android/core/model/PersonaModels.kt android/core/storage/src/main/java/com/deeptutor/android/core/storage/settings/PersonaPreferences.kt android/feature/persona
git commit -m "feat(android): add persona prompt configuration"
```

### 任务 4：添加学习流、笔记和人格 UI 界面

**文件：**
- Create: `android/feature/learning/build.gradle.kts`
- Create: `android/feature/learning/src/main/java/com/deeptutor/android/feature/learning/LearningViewModel.kt`
- Create: `android/feature/learning/src/main/java/com/deeptutor/android/feature/learning/LearningScreen.kt`
- Create: `android/feature/notes/src/main/java/com/deeptutor/android/feature/notes/NotesScreen.kt`
- Create: `android/feature/persona/src/main/java/com/deeptutor/android/feature/persona/PersonaScreen.kt`

- [ ] **步骤 1：添加最小 Learning 界面，并显示生成后的步骤列表**

使用以下起始 UI：

```kotlin
@Composable
fun LearningScreen(steps: List<String>) {
    LazyColumn {
        items(steps) { step ->
            Text(step)
        }
    }
}
```

- [ ] **步骤 2：添加最小 Notes 界面，并绑定 `NotesUiState`**

使用以下起始 UI：

```kotlin
@Composable
fun NotesScreen(content: String) {
    Text(content)
}
```

- [ ] **步骤 3：添加最小 Persona 选择界面，并显示静态标签列表**

使用以下起始 UI：

```kotlin
@Composable
fun PersonaScreen(options: List<String>) {
    LazyColumn {
        items(options) { option ->
            Text(option)
        }
    }
}
```

- [ ] **步骤 4：构建 debug 应用，确认这些功能能一起编译通过**

运行：`./gradlew :app:assembleDebug`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/feature/learning android/feature/notes android/feature/persona
git commit -m "feat(android): add learning notes and persona screens"
```

### 任务 5：验证更高层 MVP 里程碑

**文件：**
- Modify: `docs/superpowers/specs/2026-04-16-android-monolith-design.md`

- [ ] **步骤 1：运行所有高层功能相关单元测试**

运行：`./gradlew :feature:learning:testDebugUnitTest :feature:notes:testDebugUnitTest :feature:persona:testDebugUnitTest`
预期：PASS

- [ ] **步骤 2：构建 debug 应用**

运行：`./gradlew :app:assembleDebug`
预期：PASS

- [ ] **步骤 3：在规格文档中记录里程碑**

追加以下说明：

```markdown
- Plan C complete: simplified guided learning, lightweight notes, and persona-style tutor configuration are in place.
```

- [ ] **步骤 4：修改文档后再次运行 debug 构建**

运行：`./gradlew :app:assembleDebug`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add docs/superpowers/specs/2026-04-16-android-monolith-design.md
git commit -m "docs(android): record higher-level mvp milestone"
```
