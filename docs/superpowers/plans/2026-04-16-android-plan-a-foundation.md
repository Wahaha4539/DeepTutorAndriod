# DeepTutor 安卓基础实现计划

> **供代理式执行者使用：** 必须使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 按任务逐项实施本计划。所有步骤使用复选框（`- [ ]`）跟踪。

**目标：** 为 DeepTutor 构建新的安卓应用基础，包括原生应用壳、基于会话的聊天、直连 LLM 的网络层，以及作为单一事实来源的本地持久化层。

**架构：** 在仓库内新增一个独立的 `android/` Gradle 工程，并与现有 Python 和 Next.js 运行时隔离。应用采用明确的模块划分：`app` 负责 UI / 导航，`core:model`、`core:storage` 提供基础能力，`feature:conversation` 提供聊天功能；所有对外推理流量都必须经由单一的 `llm-gateway` 路径，本地状态使用 Room 持久化。

**技术栈：** Kotlin、Jetpack Compose、Navigation Compose、Room、DataStore、Retrofit/OkHttp、Kotlinx Serialization、Coroutines、Flow、JUnit、Turbine、AndroidX Test

---

## 范围与前提假设

本计划假设仓库**当前不存在**安卓工程。计划会创建新的 `android/` 子目录，且**不会**修改现有 Python 后端或 Next.js 前端。

### 规划中的文件结构

- `android/settings.gradle.kts` —— Android 多模块工程定义
- `android/build.gradle.kts` —— 根 Gradle 配置
- `android/gradle.properties` —— Android 构建参数
- `android/app/build.gradle.kts` —— 应用模块配置
- `android/app/src/main/AndroidManifest.xml` —— 应用清单
- `android/app/src/main/java/com/deeptutor/android/MainActivity.kt` —— Compose 应用入口
- `android/app/src/main/java/com/deeptutor/android/DeepTutorApp.kt` —— 顶层应用壳与导航宿主
- `android/app/src/main/java/com/deeptutor/android/navigation/AppDestination.kt` —— 强类型路由定义
- `android/app/src/main/java/com/deeptutor/android/navigation/AppNavGraph.kt` —— 导航图
- `android/core/model/build.gradle.kts` —— 共享领域模型模块配置
- `android/core/model/src/main/java/com/deeptutor/android/core/model/SessionModels.kt` —— 会话 / 消息领域模型
- `android/core/model/src/main/java/com/deeptutor/android/core/model/NetworkModels.kt` —— LLM 请求 / 响应模型
- `android/core/storage/build.gradle.kts` —— 存储模块配置
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/DeepTutorDatabase.kt` —— Room 数据库
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/SessionEntity.kt` —— 会话实体
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/MessageEntity.kt` —— 消息实体
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/SessionDao.kt` —— 会话 DAO
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/MessageDao.kt` —— 消息 DAO
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/settings/AppPreferences.kt` —— 基于 DataStore 的设置存储
- `android/core/storage/src/main/java/com/deeptutor/android/core/storage/repository/SessionRepository.kt` —— 会话持久化接口
- `android/core/storage/src/test/java/com/deeptutor/android/core/storage/repository/SessionRepositoryTest.kt` —— 存储测试
- `android/core/network/build.gradle.kts` —— 网络模块配置
- `android/core/network/src/main/java/com/deeptutor/android/core/network/LlmApi.kt` —— Retrofit 接口
- `android/core/network/src/main/java/com/deeptutor/android/core/network/LlmGateway.kt` —— 单一外部出站网关接口
- `android/core/network/src/main/java/com/deeptutor/android/core/network/StreamingChatService.kt` —— 流式解析与取消逻辑
- `android/core/network/src/test/java/com/deeptutor/android/core/network/LlmGatewayTest.kt` —— 网关测试
- `android/feature/conversation/build.gradle.kts` —— 聊天功能模块
- `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationViewModel.kt` —— 聊天编排
- `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationUiState.kt` —— UI 状态
- `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationScreen.kt` —— 聊天界面
- `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/SessionListScreen.kt` —— 会话列表界面
- `android/feature/conversation/src/test/java/com/deeptutor/android/feature/conversation/ConversationViewModelTest.kt` —— 功能测试

---

### 任务 1：创建 Android Gradle 工程骨架

**文件：**
- Create: `android/settings.gradle.kts`
- Create: `android/build.gradle.kts`
- Create: `android/gradle.properties`
- Create: `android/app/build.gradle.kts`
- Create: `android/app/src/main/AndroidManifest.xml`

- [ ] **步骤 1：先用 Gradle 模块解析检查写一个失败前提**

创建 `android/settings.gradle.kts`，内容如下：

```kotlin
rootProject.name = "DeepTutorAndroid"
include(":app")
include(":core:model")
include(":core:storage")
include(":core:network")
include(":feature:conversation")
```

- [ ] **步骤 2：运行 Gradle help，确认在模块文件不存在时先失败**

运行：`./gradlew help`
预期：FAIL，报错提示缺少被 include 的子工程 build 文件

- [ ] **步骤 3：写入最小可用的根 Gradle 配置**

创建 `android/build.gradle.kts`：

```kotlin
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("com.android.library") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
}
```

创建 `android/gradle.properties`：

```properties
org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

创建 `android/app/build.gradle.kts`：

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.deeptutor.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.deeptutor.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { compose = true }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.15"
    }
}

dependencies {
    implementation(project(":feature:conversation"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.navigation:navigation-compose:2.8.0")
    implementation("androidx.compose.ui:ui:1.7.1")
    implementation("androidx.compose.material3:material3:1.3.0")
}
```

创建 `android/app/src/main/AndroidManifest.xml`：

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="true"
        android:label="DeepTutor"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- [ ] **步骤 4：再次运行 Gradle help，确认根工程已能加载**

运行：`./gradlew help`
预期：PASS，并列出可用任务

- [ ] **步骤 5：提交**

```bash
git add android/settings.gradle.kts android/build.gradle.kts android/gradle.properties android/app/build.gradle.kts android/app/src/main/AndroidManifest.xml
git commit -m "feat(android): add project foundation"
```

### 任务 2：添加共享模型模块

**文件：**
- Create: `android/core/model/build.gradle.kts`
- Create: `android/core/model/src/main/java/com/deeptutor/android/core/model/SessionModels.kt`
- Create: `android/core/model/src/main/java/com/deeptutor/android/core/model/NetworkModels.kt`
- Test: `android/core/model/src/test/java/com/deeptutor/android/core/model/SessionModelsTest.kt`

- [ ] **步骤 1：先写会话 / 消息模型的失败测试**

创建 `android/core/model/src/test/java/com/deeptutor/android/core/model/SessionModelsTest.kt`：

```kotlin
package com.deeptutor.android.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionModelsTest {
    @Test
    fun `pending assistant message exposes incomplete status`() {
        val message = ChatMessage(
            id = "m1",
            sessionId = "s1",
            role = MessageRole.ASSISTANT,
            content = "partial",
            status = MessageStatus.STREAMING,
            createdAtEpochMs = 1L,
        )

        assertEquals(MessageStatus.STREAMING, message.status)
    }
}
```

- [ ] **步骤 2：运行模型测试，确认先失败**

运行：`./gradlew :core:model:testDebugUnitTest --tests "com.deeptutor.android.core.model.SessionModelsTest"`
预期：FAIL，提示 `ChatMessage`、`MessageRole`、`MessageStatus` 未解析

- [ ] **步骤 3：写入最小共享模型代码**

创建 `android/core/model/build.gradle.kts`：

```kotlin
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.deeptutor.android.core.model"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("junit:junit:4.13.2")
}
```

创建 `android/core/model/src/main/java/com/deeptutor/android/core/model/SessionModels.kt`：

```kotlin
package com.deeptutor.android.core.model

enum class MessageRole { USER, ASSISTANT, SYSTEM }
enum class MessageStatus { COMPLETE, STREAMING, FAILED }

data class ChatSession(
    val id: String,
    val title: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class ChatMessage(
    val id: String,
    val sessionId: String,
    val role: MessageRole,
    val content: String,
    val status: MessageStatus,
    val createdAtEpochMs: Long,
)
```

创建 `android/core/model/src/main/java/com/deeptutor/android/core/model/NetworkModels.kt`：

```kotlin
package com.deeptutor.android.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatCompletionMessage>,
    val stream: Boolean = true,
)

@Serializable
data class ChatCompletionMessage(
    val role: String,
    val content: String,
)
```

- [ ] **步骤 4：再次运行模型测试，确认通过**

运行：`./gradlew :core:model:testDebugUnitTest --tests "com.deeptutor.android.core.model.SessionModelsTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/model
git commit -m "feat(android): add shared chat models"
```

### 任务 3：为会话与消息添加 Room 本地存储

**文件：**
- Create: `android/core/storage/build.gradle.kts`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/SessionEntity.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/MessageEntity.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/SessionDao.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/MessageDao.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/db/DeepTutorDatabase.kt`
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/repository/SessionRepository.kt`
- Test: `android/core/storage/src/test/java/com/deeptutor/android/core/storage/repository/SessionRepositoryTest.kt`

- [ ] **步骤 1：先写 Repository 契约失败测试**

创建 `android/core/storage/src/test/java/com/deeptutor/android/core/storage/repository/SessionRepositoryTest.kt`：

```kotlin
package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.ChatSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionRepositoryTest {
    @Test
    fun `created session appears in session stream`() = runTest {
        val repository = InMemorySessionRepository()
        repository.upsertSession(ChatSession("s1", "New Chat", 1L, 1L))

        assertEquals(1, repository.observeSessions().first().size)
    }
}
```

- [ ] **步骤 2：运行测试，确认先失败**

运行：`./gradlew :core:storage:testDebugUnitTest --tests "com.deeptutor.android.core.storage.repository.SessionRepositoryTest"`
预期：FAIL，提示 `InMemorySessionRepository` 未解析

- [ ] **步骤 3：写入存储模块与最小 in-memory 契约，并补 Room schema**

创建 `android/core/storage/build.gradle.kts`：

```kotlin
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.deeptutor.android.core.storage"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}

dependencies {
    implementation(project(":core:model"))
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    ksp("androidx.room:room-compiler:2.6.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
```

创建 `SessionEntity.kt`：

```kotlin
package com.deeptutor.android.core.storage.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)
```

创建 `MessageEntity.kt`：

```kotlin
package com.deeptutor.android.core.storage.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("sessionId")]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val role: String,
    val content: String,
    val status: String,
    val createdAtEpochMs: Long,
)
```

创建 `SessionRepository.kt`：

```kotlin
package com.deeptutor.android.core.storage.repository

import com.deeptutor.android.core.model.ChatSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionRepository {
    fun observeSessions(): Flow<List<ChatSession>>
    suspend fun upsertSession(session: ChatSession)
}

class InMemorySessionRepository : SessionRepository {
    private val sessions = MutableStateFlow<List<ChatSession>>(emptyList())

    override fun observeSessions(): Flow<List<ChatSession>> = sessions.asStateFlow()

    override suspend fun upsertSession(session: ChatSession) {
        sessions.value = sessions.value.filterNot { it.id == session.id } + session
    }
}
```

- [ ] **步骤 4：再次运行存储单测，确认通过**

运行：`./gradlew :core:storage:testDebugUnitTest --tests "com.deeptutor.android.core.storage.repository.SessionRepositoryTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/storage
git commit -m "feat(android): add local session storage contracts"
```

### 任务 4：添加基于 DataStore 的设置与 LLM 网关契约

**文件：**
- Create: `android/core/storage/src/main/java/com/deeptutor/android/core/storage/settings/AppPreferences.kt`
- Create: `android/core/network/build.gradle.kts`
- Create: `android/core/network/src/main/java/com/deeptutor/android/core/network/LlmApi.kt`
- Create: `android/core/network/src/main/java/com/deeptutor/android/core/network/LlmGateway.kt`
- Create: `android/core/network/src/main/java/com/deeptutor/android/core/network/StreamingChatService.kt`
- Test: `android/core/network/src/test/java/com/deeptutor/android/core/network/LlmGatewayTest.kt`

- [ ] **步骤 1：先写网关失败测试**

创建 `android/core/network/src/test/java/com/deeptutor/android/core/network/LlmGatewayTest.kt`：

```kotlin
package com.deeptutor.android.core.network

import com.deeptutor.android.core.model.ChatCompletionMessage
import com.deeptutor.android.core.model.ChatCompletionRequest
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LlmGatewayTest {
    @Test
    fun `gateway emits streamed chunks`() = runTest {
        val gateway = FakeLlmGateway(listOf("Hel", "lo"))
        val chunks = gateway.streamChat(
            ChatCompletionRequest(
                model = "gpt-4o-mini",
                messages = listOf(ChatCompletionMessage("user", "hi")),
            )
        ).toList()

        assertEquals(listOf("Hel", "lo"), chunks)
    }
}
```

- [ ] **步骤 2：运行测试，确认先失败**

运行：`./gradlew :core:network:testDebugUnitTest --tests "com.deeptutor.android.core.network.LlmGatewayTest"`
预期：FAIL，提示 `FakeLlmGateway` 未解析

- [ ] **步骤 3：写入最小网关契约**

创建 `android/core/network/build.gradle.kts`：

```kotlin
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.deeptutor.android.core.network"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}

dependencies {
    implementation(project(":core:model"))
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
```

创建 `LlmGateway.kt`：

```kotlin
package com.deeptutor.android.core.network

import com.deeptutor.android.core.model.ChatCompletionRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface LlmGateway {
    fun streamChat(request: ChatCompletionRequest): Flow<String>
}

class FakeLlmGateway(
    private val chunks: List<String>,
) : LlmGateway {
    override fun streamChat(request: ChatCompletionRequest): Flow<String> = flow {
        chunks.forEach { emit(it) }
    }
}
```

创建 `LlmApi.kt`：

```kotlin
package com.deeptutor.android.core.network

import com.deeptutor.android.core.model.ChatCompletionRequest
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming

interface LlmApi {
    @Streaming
    @POST("chat/completions")
    suspend fun streamChat(@Body request: ChatCompletionRequest): ResponseBody
}
```

创建 `StreamingChatService.kt`：

```kotlin
package com.deeptutor.android.core.network

class StreamingChatService
```

创建 `AppPreferences.kt`：

```kotlin
package com.deeptutor.android.core.storage.settings

data class LlmSettings(
    val baseUrl: String = "https://api.openai.com/v1/",
    val model: String = "gpt-4o-mini",
)
```

- [ ] **步骤 4：再次运行网关测试，确认通过**

运行：`./gradlew :core:network:testDebugUnitTest --tests "com.deeptutor.android.core.network.LlmGatewayTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/core/network android/core/storage/src/main/java/com/deeptutor/android/core/storage/settings/AppPreferences.kt
git commit -m "feat(android): add llm gateway contracts"
```

### 任务 5：构建原生应用壳与聊天功能模块

**文件：**
- Create: `android/app/src/main/java/com/deeptutor/android/MainActivity.kt`
- Create: `android/app/src/main/java/com/deeptutor/android/DeepTutorApp.kt`
- Create: `android/app/src/main/java/com/deeptutor/android/navigation/AppDestination.kt`
- Create: `android/app/src/main/java/com/deeptutor/android/navigation/AppNavGraph.kt`
- Create: `android/feature/conversation/build.gradle.kts`
- Create: `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationUiState.kt`
- Create: `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationViewModel.kt`
- Create: `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/ConversationScreen.kt`
- Create: `android/feature/conversation/src/main/java/com/deeptutor/android/feature/conversation/SessionListScreen.kt`
- Test: `android/feature/conversation/src/test/java/com/deeptutor/android/feature/conversation/ConversationViewModelTest.kt`

- [ ] **步骤 1：先写聊天编排失败测试**

创建 `android/feature/conversation/src/test/java/com/deeptutor/android/feature/conversation/ConversationViewModelTest.kt`：

```kotlin
package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.ChatCompletionMessage
import com.deeptutor.android.core.model.ChatCompletionRequest
import com.deeptutor.android.core.network.FakeLlmGateway
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ConversationViewModelTest {
    @Test
    fun `send message appends streamed assistant content`() = runTest {
        val viewModel = ConversationViewModel(FakeLlmGateway(listOf("Hi", " there")))

        viewModel.sendMessage("Hello")

        assertEquals("Hi there", viewModel.uiState.value.messages.last().content)
    }
}
```

- [ ] **步骤 2：运行功能测试，确认先失败**

运行：`./gradlew :feature:conversation:testDebugUnitTest --tests "com.deeptutor.android.feature.conversation.ConversationViewModelTest"`
预期：FAIL，提示 `ConversationViewModel` 未解析

- [ ] **步骤 3：写入最小可用的应用壳与聊天功能**

创建 `android/feature/conversation/build.gradle.kts`：

```kotlin
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.deeptutor.android.feature.conversation"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.5")
    implementation("androidx.compose.ui:ui:1.7.1")
    implementation("androidx.compose.material3:material3:1.3.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
```

创建 `ConversationUiState.kt`：

```kotlin
package com.deeptutor.android.feature.conversation

import com.deeptutor.android.core.model.ChatMessage

data class ConversationUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isStreaming: Boolean = false,
)
```

创建 `ConversationViewModel.kt`：

```kotlin
package com.deeptutor.android.feature.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deeptutor.android.core.model.ChatCompletionMessage
import com.deeptutor.android.core.model.ChatCompletionRequest
import com.deeptutor.android.core.model.ChatMessage
import com.deeptutor.android.core.model.MessageRole
import com.deeptutor.android.core.model.MessageStatus
import com.deeptutor.android.core.network.LlmGateway
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConversationViewModel(
    private val llmGateway: LlmGateway,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    fun sendMessage(input: String) {
        viewModelScope.launch {
            val assistant = ChatMessage(
                id = "assistant-1",
                sessionId = "session-1",
                role = MessageRole.ASSISTANT,
                content = "",
                status = MessageStatus.STREAMING,
                createdAtEpochMs = 1L,
            )
            _uiState.value = ConversationUiState(messages = listOf(assistant), isStreaming = true)

            llmGateway.streamChat(
                ChatCompletionRequest(
                    model = "gpt-4o-mini",
                    messages = listOf(ChatCompletionMessage("user", input)),
                )
            ).collect { chunk ->
                _uiState.update { state ->
                    val updated = state.messages.last().copy(content = state.messages.last().content + chunk)
                    state.copy(messages = state.messages.dropLast(1) + updated)
                }
            }

            _uiState.update { state ->
                state.copy(
                    isStreaming = false,
                    messages = state.messages.dropLast(1) + state.messages.last().copy(status = MessageStatus.COMPLETE),
                )
            }
        }
    }
}
```

创建 `MainActivity.kt`：

```kotlin
package com.deeptutor.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DeepTutorApp() }
    }
}
```

创建 `DeepTutorApp.kt`：

```kotlin
package com.deeptutor.android

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun DeepTutorApp() {
    Text("DeepTutor Android")
}
```

- [ ] **步骤 4：再次运行功能测试，确认通过**

运行：`./gradlew :feature:conversation:testDebugUnitTest --tests "com.deeptutor.android.feature.conversation.ConversationViewModelTest"`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add android/app/src/main/java/com/deeptutor/android android/feature/conversation
git commit -m "feat(android): add native chat shell"
```

### 任务 6：验证安卓基础里程碑

**文件：**
- Modify: `docs/superpowers/specs/2026-04-16-android-monolith-design.md`

- [ ] **步骤 1：运行所有基础单元测试**

运行：`./gradlew :core:model:testDebugUnitTest :core:storage:testDebugUnitTest :core:network:testDebugUnitTest :feature:conversation:testDebugUnitTest`
预期：PASS

- [ ] **步骤 2：构建 debug 应用**

运行：`./gradlew :app:assembleDebug`
预期：PASS，并生成 `android/app/build/outputs/apk/debug/app-debug.apk`

- [ ] **步骤 3：在规格文档中记录里程碑**

在规格文档末尾新增实现状态章节，并追加：

```markdown
## Implementation Status

- Plan A complete: Android shell, local persistence contracts, LLM gateway contracts, and native conversation foundation are in place.
```

- [ ] **步骤 4：修改文档后再次运行聚焦构建**

运行：`./gradlew :app:assembleDebug`
预期：PASS

- [ ] **步骤 5：提交**

```bash
git add docs/superpowers/specs/2026-04-16-android-monolith-design.md
git commit -m "docs(android): record foundation milestone"
```
