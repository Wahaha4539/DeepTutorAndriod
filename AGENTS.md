# DeepTutor — Agent-Native Architecture

## Overview

DeepTutor is an **agent-native** intelligent learning companion built around
a two-layer plugin model (Tools + Capabilities) with three entry points:
CLI, WebSocket API, and Python SDK.

## Architecture

```
Entry Points:  CLI (Typer)  |  WebSocket /api/v1/ws  |  Python SDK
                    ↓                   ↓                   ↓
              ┌─────────────────────────────────────────────────┐
              │              ChatOrchestrator                    │
              │   routes to ChatCapability (default)             │
              │   or a selected deep Capability                  │
              └──────────┬──────────────┬───────────────────────┘
                         │              │
              ┌──────────▼──┐  ┌────────▼──────────┐
              │ ToolRegistry │  │ CapabilityRegistry │
              │  (Level 1)   │  │   (Level 2)        │
              └──────────────┘  └────────────────────┘
```

### Level 1 — Tools

Lightweight single-function tools the LLM calls on demand:

| Tool                | Description                                    |
| ------------------- | ---------------------------------------------- |
| `rag`               | Knowledge base retrieval (RAG)                 |
| `web_search`        | Web search with citations                      |
| `code_execution`    | Sandboxed Python execution                     |
| `reason`            | Dedicated deep-reasoning LLM call              |
| `brainstorm`        | Breadth-first idea exploration with rationale  |
| `paper_search`      | arXiv academic paper search                    |
| `geogebra_analysis` | Image → GeoGebra commands (4-stage vision pipeline) |

### Level 2 — Capabilities

Multi-step agent pipelines that take over the conversation:

| Capability       | Stages                                         |
| ---------------- | ---------------------------------------------- |
| `chat`           | responding (default, tool-augmented)           |
| `deep_solve`     | planning → reasoning → writing                 |
| `deep_question`  | ideation → evaluation → generation → validation |

### Playground Plugins

Extended features in `deeptutor/plugins/`:

| Plugin            | Type       | Description                          |
| ----------------- | ---------- | ------------------------------------ |
| `deep_research`   | playground | Multi-agent research + reporting     |

## CLI Usage

```bash
# Install CLI
pip install -r requirements/cli.txt && pip install -e .

# Run any capability (agent-first entry point)
deeptutor run chat "Explain Fourier transform"
deeptutor run deep_solve "Solve x^2=4" -t rag --kb my-kb
deeptutor run deep_question "Linear algebra" --config num_questions=5

# Interactive REPL
deeptutor chat

# Knowledge bases
deeptutor kb list
deeptutor kb create my-kb --doc textbook.pdf

# Plugins & memory
deeptutor plugin list
deeptutor memory show

# API server (requires server.txt)
deeptutor serve --port 8001
```

## Key Files

| Path                          | Purpose                              |
| ----------------------------- | ------------------------------------ |
| `deeptutor/runtime/orchestrator.py` | ChatOrchestrator — unified entry     |
| `deeptutor/core/stream.py`          | StreamEvent protocol                 |
| `deeptutor/core/stream_bus.py`      | Async event fan-out                  |
| `deeptutor/core/tool_protocol.py`   | BaseTool abstract class              |
| `deeptutor/core/capability_protocol.py` | BaseCapability abstract class    |
| `deeptutor/core/context.py`         | UnifiedContext dataclass             |
| `deeptutor/runtime/registry/tool_registry.py` | Tool discovery & registration |
| `deeptutor/runtime/registry/capability_registry.py` | Capability discovery & registration |
| `deeptutor/runtime/mode.py`         | RunMode (CLI vs SERVER)              |
| `deeptutor/capabilities/`           | Built-in capability wrappers         |
| `deeptutor/tools/builtin/`          | Built-in tool wrappers               |
| `deeptutor/plugins/`                | Playground plugins                   |
| `deeptutor/plugins/loader.py`       | Plugin discovery from manifest.yaml  |
| `deeptutor_cli/main.py`             | Typer CLI entry point                |
| `deeptutor/api/routers/unified_ws.py` | Unified WebSocket endpoint         |

## Plugin Development

Create a directory under `deeptutor/plugins/<name>/` with:

```
manifest.yaml     # name, version, type, description, stages
capability.py     # class extending BaseCapability
```

Minimal `manifest.yaml`:
```yaml
name: my_plugin
version: 0.1.0
type: playground
description: "My custom plugin"
stages: [step1, step2]
```

Minimal `capability.py`:
```python
from deeptutor.core.capability_protocol import BaseCapability, CapabilityManifest
from deeptutor.core.context import UnifiedContext
from deeptutor.core.stream_bus import StreamBus

class MyPlugin(BaseCapability):
    manifest = CapabilityManifest(
        name="my_plugin",
        description="My custom plugin",
        stages=["step1", "step2"],
    )

    async def run(self, context: UnifiedContext, stream: StreamBus) -> None:
        async with stream.stage("step1", source=self.name):
            await stream.content("Working on step 1...", source=self.name)
        await stream.result({"response": "Done!"}, source=self.name)
```

## Dependency Layers

```
requirements/cli.txt            — CLI full (LLM + RAG + providers + tools)
requirements/server.txt         — CLI + FastAPI/uvicorn (for Web/API)
requirements/math-animator.txt  — Manim addon (for `deeptutor animate`)
requirements/dev.txt            — Server + test/lint tools
```

## Agent Execution Rules

### 防止子任务卡住的执行规则

以下规则适用于所有代理执行型任务，目标是在多步骤实现、调试与重构过程中降低“卡住”“误判失败”“盲目扩散修改”的概率。

1. **子任务必须拆分为“单动作 + 单验证”**
   - 不要把多个隐含依赖塞进同一个子任务。
   - 每个子任务应只完成一个明确动作，并紧跟一个可观察的验证步骤。
   - 如果一个步骤无法在一次验证中确认成功或失败，应继续拆分。

2. **每一步都必须显式写清前提、成功信号与失败信号**
   - 执行前必须先说明该步骤依赖什么前置条件。
   - 执行后必须明确什么输出代表成功，什么现象代表失败。
   - 禁止把隐含前提留给后续步骤碰运气发现。

3. **先做环境与边界探测，再做实现**
   - 对新目录、新模块、新工具链或新运行时，必须先做只读探测。
   - 重点确认：命令是否存在、目标目录是否存在、当前目录是否是正确工程根、是否已有 wrapper / lockfile / 配置文件、是否存在权限或 Git 安全限制。
   - 未完成探测前，不应直接进入实现或生成操作。

4. **命令失败或超时后，必须先回报证据，再决定修复**
   - 失败后至少应回报以下内容：
     - 实际执行的命令
     - 错误原文
     - 当前工作目录或目标目录状态
     - 对下一步根因分析的候选判断
   - 禁止在未展示证据的情况下连续尝试多个修复动作。

5. **先区分“计划缺口”与“执行失败”**
   - 如果任务无法推进是因为计划缺少前置步骤、缺少环境假设或路径定义不完整，应先标记为计划缺口。
   - 计划缺口不应直接视为代码实现失败。
   - 发现计划缺口时，只允许补齐最小必要前置步骤，不允许顺势扩散到无关模块。

6. **子任务卡住时，优先缩小问题边界，而不是扩大改动范围**
   - 应先确认失败发生在环境、路径、配置、构建入口还是业务实现层。
   - 如果还不能定位根因，应继续增加诊断信息，而不是提前写更多代码“试试看”。
   - 只有当当前层级已经被证据排除后，才允许进入下一层排查。

7. **涉及多层链路时，必须按层采证**
   - 对于“命令入口 → 工程配置 → 子模块目录 → 构建脚本 → 代码实现”这类链路，必须逐层确认。
   - 不允许跳过中间层直接修改深层实现。
   - 每一层都应给出“已确认正常”或“在此层失败”的明确结论。

8. **保持最小修复原则**
   - 当前子任务只应修复阻塞当前验证所必须的问题。
   - 不得在排障过程中顺带做无关重构、扩展功能或提前实现后续计划内容。
   - 若为解除阻塞而添加前置文件、目录或配置，必须保持最小范围且可解释。

9. **命令结束后必须立即收口，不得继续停留在“执行中”状态**
   - 只要命令已经返回结果，无论结果是成功、失败还是阻塞，代理都必须立即输出结论并结束当前步骤。
   - 若命令成功，应明确说明成功信号、产物与下一步动作。
   - 若命令失败，应立即输出错误原文、失败归因与当前阻塞点，不得继续表现为“仍在执行”。
   - 若命令已返回但仍需等待其他前置条件或人工确认，必须显式声明“当前步骤已结束，正在等待后续条件”，不得用无反馈的转圈或沉默代替状态回报。
