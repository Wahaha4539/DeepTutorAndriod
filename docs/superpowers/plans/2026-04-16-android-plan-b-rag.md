# DeepTutor 安卓本地 RAG 实现计划

> **供代理式执行者使用：** 必须使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 按任务逐项实施本计划。所有步骤使用复选框（`- [ ]`）跟踪。

**目标：** 在安卓基础能力之上增加端侧文档导入、本地文本切块、可搜索知识库，以及将 RAG 上下文注入对话请求的能力。

**架构：** 在 Android 工程中扩展一个专门的 `feature:knowledge` 模块，并在存储层新增知识库、文档、切块和检索结果相关表。导入 / 建索引 / 搜索都保留在本地，只向上层暴露检索结果；何时将检索结果附加到模型请求中，仍由 `conversation` 作为唯一编排中心决定。

**技术栈：** Kotlin、Room、Coroutines、Flow、Android Storage Access Framework、PDF / 文本解析器、JUnit、Turbine

---

## 范围与前提假设

本计划依赖 Plan A 已完成。也就是 Android 工程、核心模型模块、存储契约和聊天功能模块都已经存在。

### 规划中的文件结构

- `android/core/model/src/main/java/com/deeptutor/android/core/model/KnowledgeModels.kt` —— 知识库模型
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/KnowledgeBaseEntity.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/KnowledgeDocumentEntity.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/DocumentChunkEntity.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/KnowledgeDao.kt`
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/repository/KnowledgeRepository.kt`
- `android/feature/knowledge/build.gradle.kts`
- `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/DocumentImporter.kt`
- `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/TextChunker.kt`
- `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeSearchService.kt`
- `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeViewModel.kt`
- `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeScreen.kt`
- `android/feature/knowledge/src/test/java/com/deeptutor/android/feature/knowledge/TextChunkerTest.kt`
- `android/feature/knowledge/src/test/java/com/deeptutor/android/feature/knowledge/KnowledgeSearchServiceTest.kt`
- `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationContextAssembler.kt`
- `android/feature/conversation/src/test/java/com/deeptutor/android/feature/conversation/ConversationContextAssemblerTest.kt`

---

### 任务 1：添加知识库领域模型与本地存储模型

**文件：**
- Create: `android/core/model/src/main/java/com/deeptutor/android/core/model/KnowledgeModels.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/KnowledgeBaseEntity.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/KnowledgeDocumentEntity.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/DocumentChunkEntity.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/KnowledgeDao.kt`
- Test: `android/core/storage/src/test/java/com/deeptutor/android/core/storage/repository/KnowledgeRepositoryTest.kt`

- [ ] **步骤 1：先写知识库 Repository 的失败测试**

```kotlin
package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.KnowledgeBase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class KnowledgeRepositoryTest {
    @Test
    fun `upserted knowledge base appears in stream`() = runTest {
        val repository = InMemoryKnowledgeRepository()
        repository.upsertKnowledgeBase(KnowledgeBase("kb1", "Physics", 1L))

        assertEquals("Physics", repository.observeKnowledgeBases().first().single().name)
    }
}
```

- [ ] **步骤 2：运行测试，确认先失败**

运行：`./gradlew :core:storage:testDebugUnitTest --tests "com.deeptutor.android.core.storage.repository.KnowledgeRepositoryTest"`
预期：FAIL，提示 `KnowledgeBase` 未解析

- [ ] **步骤 3：写入最小知识库模型与存储契约**

创建 `KnowledgeModels.kt`：

```kotlin
package com.deeptutor.android.core.model

data class KnowledgeBase(
    val id: String,
    val name: String,
    val createdAtEpochMs: Long,
)

data class KnowledgeDocument(
    val id: String,
    val knowledgeBaseId: String,
    val displayName: String,
    val status: String,
)

data class RetrievedChunk(
    val chunkId: String,
    val documentId: String,
    val snippet: String,
    val score: Double,
)
```

创建对应的 Room 实体和 DAO，并与这些记录保持一一对应。表名使用 `knowledge_bases`、`knowledge_documents`、`document_chunks`。

- [ ] **步骤 4：再次运行存储测试，确认通过**

运行：`./gradlew :core:storage:testDebugUnitTest --tests "com.deeptutor.android.core.storage.repository.KnowledgeRepositoryTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/model/src/main/java/com/deeptutor/android/core/model/KnowledgeModels.kt android/core/storage/src/main/java/com/deeptutor/android/core/storage/db android/core/storage/src/test/java/com/deeptutor/android/core/storage/repository/KnowledgeRepositoryTest.kt
git commit -m "feat(android): add knowledge base storage models"
```

### 任务 2：添加本地导入与文本切块

**文件：**
- Create: `android/feature/knowledge/build.gradle.kts`
- Create: `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/DocumentImporter.kt`
- Create: `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/TextChunker.kt`
- Test: `android/feature/knowledge/src/test/java/com/deeptutor/android/feature/knowledge/TextChunkerTest.kt`

- [ ] **步骤 1：先写切块器失败测试**

```kotlin
package com.deeptutor.android.feature.knowledge

import org.junit.Assert.assertEquals
import org.junit.Test

class TextChunkerTest {
    @Test
    fun `chunker splits long text into bounded chunks`() {
        val chunker = TextChunker(maxChars = 10)
        val chunks = chunker.chunk("abcdefghij12345")

        assertEquals(listOf("abcdefghij", "12345"), chunks)
    }
}
```

- [ ] **步骤 2：运行测试，确认先失败**

运行：`./gradlew :feature:knowledge:testDebugUnitTest --tests "com.deeptutor.android.feature.knowledge.TextChunkerTest"`
预期：FAIL，提示 `TextChunker` 未解析

- [ ] **步骤 3：写入最小切块与导入代码**

创建 `TextChunker.kt`：

```kotlin
package com.deeptutor.android.feature.knowledge

class TextChunker(
    private val maxChars: Int,
) {
    fun chunk(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        return text.chunked(maxChars)
    }
}
```

创建 `DocumentImporter.kt`：

```kotlin
package com.deeptutor.android.feature.knowledge

data class ImportedDocument(
    val displayName: String,
    val text: String,
)

class DocumentImporter {
    fun importPlainText(displayName: String, text: String): ImportedDocument {
        return ImportedDocument(displayName = displayName, text = text.trim())
    }
}
```

- [ ] **步骤 4：再次运行切块测试，确认通过**

运行：`./gradlew :feature:knowledge:testDebugUnitTest --tests "com.deeptutor.android.feature.knowledge.TextChunkerTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/feature/knowledge
git commit -m "feat(android): add local document import and chunking"
```

### 任务 3：添加本地搜索服务与检索契约

**文件：**
- Create: `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeSearchService.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/repository/KnowledgeRepository.kt`
- Test: `android/feature/knowledge/src/test/java/com/deeptutor/android/feature/knowledge/KnowledgeSearchServiceTest.kt`

- [ ] **步骤 1：先写检索失败测试**

```kotlin
package com.deeptutor.android.feature.knowledge

import org.junit.Assert.assertEquals
import org.junit.Test

class KnowledgeSearchServiceTest {
    @Test
    fun `search ranks chunks containing the query higher`() {
        val service = KnowledgeSearchService()
        val results = service.search(
            query = "force",
            chunks = listOf("mass and force", "banana and apple"),
        )

        assertEquals("mass and force", results.first().snippet)
    }
}
```

- [ ] **步骤 2：运行检索测试，确认先失败**

运行：`./gradlew :feature:knowledge:testDebugUnitTest --tests "com.deeptutor.android.feature.knowledge.KnowledgeSearchServiceTest"`
预期：FAIL，提示 `KnowledgeSearchService` 未解析

- [ ] **步骤 3：写入最小搜索服务**

```kotlin
package com.deeptutor.android.feature.knowledge

import com.deeptutor.android.core.model.RetrievedChunk

class KnowledgeSearchService {
    fun search(query: String, chunks: List<String>): List<RetrievedChunk> {
        return chunks
            .mapIndexed { index, chunk ->
                RetrievedChunk(
                    chunkId = "chunk-$index",
                    documentId = "doc-1",
                    snippet = chunk,
                    score = if (chunk.contains(query, ignoreCase = true)) 1.0 else 0.0,
                )
            }
            .sortedByDescending { it.score }
    }
}
```

- [ ] **步骤 4：再次运行检索测试，确认通过**

运行：`./gradlew :feature:knowledge:testDebugUnitTest --tests "com.deeptutor.android.feature.knowledge.KnowledgeSearchServiceTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeSearchService.kt android/feature/knowledge/src/test/java/com/deeptutor/android/feature/knowledge/KnowledgeSearchServiceTest.kt android/core/storage/src/main/java/com/deeptutor/android/core/storage/repository/KnowledgeRepository.kt
git commit -m "feat(android): add local knowledge retrieval"
```

### 任务 4：把检索上下文注入聊天请求

**文件：**
- Create: `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationContextAssembler.kt`
- Test: `android/feature/conversation/src/test/java/com/deeptutor/android/feature/conversation/ConversationContextAssemblerTest.kt`

- [ ] **步骤 1：先写上下文组装失败测试**

```kotlin
package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.RetrievedChunk
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationContextAssemblerTest {
    @Test
    fun `assembler embeds retrieved snippets into prompt context`() {
        val prompt = ConversationContextAssembler().buildKnowledgePrompt(
            userInput = "Explain force",
            chunks = listOf(RetrievedChunk("c1", "d1", "Force equals mass times acceleration", 1.0)),
        )

        assertTrue(prompt.contains("Force equals mass times acceleration"))
    }
}
```

- [ ] **步骤 2：运行测试，确认先失败**

运行：`./gradlew :feature:conversation:testDebugUnitTest --tests "com.deeptutor.android.feature.conversation.ConversationContextAssemblerTest"`
预期：FAIL，提示 `ConversationContextAssembler` 未解析

- [ ] **步骤 3：写入最小 Prompt 组装器**

```kotlin
package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.RetrievedChunk

class ConversationContextAssembler {
    fun buildKnowledgePrompt(userInput: String, chunks: List<RetrievedChunk>): String {
        val context = chunks.joinToString("\n") { "- ${it.snippet}" }
        return "Use the following local knowledge base excerpts to answer.\n$context\n\nQuestion: $userInput"
    }
}
```

- [ ] **步骤 4：再次运行测试，确认通过**

运行：`./gradlew :feature:conversation:testDebugUnitTest --tests "com.deeptutor.android.feature.conversation.ConversationContextAssemblerTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationContextAssembler.kt android/feature/conversation/src/test/java/com/deeptutor/android/feature/conversation/ConversationContextAssemblerTest.kt
git commit -m "feat(android): add rag prompt assembly"
```

### 任务 5：添加知识库 UI，并验证 RAG 里程碑

**文件：**
- Create: `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeViewModel.kt`
- Create: `android/feature/knowledge/src/main/java/com/deeptutor/android/feature/knowledge/KnowledgeScreen.kt`
- Modify: `docs/superpowers/specs/2026-04-16-android-monolith-design.md`

- [ ] **步骤 1：添加最小 ViewModel 与 UI，用于显示知识库记录和导入状态**

使用以下起始 UI：

```kotlin
@Composable
fun KnowledgeScreen(items: List<String>) {
    LazyColumn {
        items(items) { item ->
            Text(item)
        }
    }
}
```

- [ ] **步骤 2：运行所有 RAG 相关单元测试**

运行：`./gradlew :core:storage:testDebugUnitTest :feature:knowledge:testDebugUnitTest :feature:conversation:testDebugUnitTest`
预期：PASS

- [ ] **步骤 3：构建 debug 应用**

运行：`./gradlew :app:assembleDebug`
预期：PASS

- [ ] **步骤 4：在规格文档中记录里程碑**

追加以下说明：

```markdown
- Plan B complete: local document import, chunking, retrieval, and RAG prompt assembly are in place.
```

- [ ] **步骤 5：提交**

```bash
git add android/feature/knowledge docs/superpowers/specs/2026-04-16-android-monolith-design.md
git commit -m "feat(android): add local rag flow"
```
