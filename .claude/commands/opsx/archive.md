---
name: "OPSX: Archive"
description: 在实验性工作流中归档已完成的变更
allowed-tools: Bash(openspec-cn:*)
category: Workflow
tags: [workflow, archive, experimental]
---

在实验性工作流中归档已完成的变更。

**Store 选择：** 如果用户指定了某个 Store（Store 是在本机注册的独立 OpenSpec 仓库），或者工作位于某个 Store 中，请运行 `openspec-cn store list --json` 来查找已注册的 Store ID，然后在读写规范和变更的命令上传递 `--store <id>` 参数（`new change`、`status`、`instructions`、`list`、`show`、`validate`、`archive`、`doctor`、`context`）。其他命令不需要此参数。命令输出的提示信息中已包含该参数；请在后续操作中保留它。如果没有指定 Store，命令将对最近的本地 `openspec/` 根目录生效。

**输入**：可选地在 `/opsx:archive` 后指定变更名（例如 `/opsx:archive add-auth`）。若省略，检查能否从对话上下文推断。若模糊或歧义，必须提示用户从可用变更中选择。

**步骤**

1. **若未提供变更名，提示选择**

   运行 `openspec-cn list --json` 获取可用变更。使用 **AskUserQuestion tool** 让用户选择。

   仅展示活跃变更（非已归档）。
   若可用，展示每个变更使用的 schema。

   **重要提示**：切勿猜测或自动选择变更。始终由用户选择。

2. **检查产出物完成状态**

   运行 `openspec-cn status --change "<name>" --json` 检查产出物完成情况。

   解析 JSON 以了解：
   - `schemaName`：使用的工作流
   - `planningHome`、`changeRoot`、`artifactPaths` 和 `actionContext`：路径与范围上下文
   - `artifacts`：产出物列表及其状态（`done` 或其他）

   **若有产出物未 `done`：**
   - 展示警告列出未完成产出物
   - 提示用户确认是否继续
   - 用户确认则继续

3. **检查任务完成状态**

   读取任务文件（通常 `tasks.md`）检查未完成任务。

   统计 `- [ ]`（未完成）与 `- [x]`（已完成）任务。

   **若发现未完成任务：**
   - 展示警告显示未完成任务数
   - 提示用户确认是否继续
   - 用户确认则继续

   **若无任务文件：** 无任务相关警告地继续。

4. **评估 delta spec 同步状态**

   使用状态 JSON 中的 `artifactPaths.specs.existingOutputPaths` 检查 delta specs。若无，直接继续归档。

   **若存在 delta specs：**
   - 将每个 delta spec 与 `openspec/specs/<capability>/spec.md` 的主 spec 比较
   - 展示合并汇总（新增、修改、删除、重命名）
   - 提示用户选择：
     - "同步并归档（推荐）" → 不加 `--skip-specs`，CLI 自动合并
     - "跳过同步直接归档" → 加 `--skip-specs`

   `openspec-cn archive` 默认自动同步 spec 到主规范，无需手动合并。

5. **执行归档**

   根据上一步用户选择决定是否加 `--skip-specs`：
   ```bash
   openspec-cn archive "<name>" --json   # 同步并归档（默认）
   openspec-cn archive "<name>" --json --skip-specs  # 跳过同步
   ```

   `openspec-cn archive` CLI 会自动处理：
   - 变更目录移至 `archive/YYYY-MM-DD-<name>/`
   - delta spec 合并到主 `specs/` 目录（除非 `--skip-specs`）
   - 验证、冲突检测

6. **展示汇总**

   展示归档完成汇总，包括：
   - 变更名
   - 使用的 schema
   - 归档位置
   - spec 同步状态（已同步 / 跳过同步 / 无 delta specs）
   - 关于任何警告的说明（未完成产出物/任务）

**护栏**
- 若未提供变更选择，始终提示
- 使用产出物图（openspec-cn status --json）检查完成情况
- 不要因警告阻止归档 - 仅告知并确认
- spec 同步由 `openspec-cn archive` 自动处理，无需手动合并
- `--skip-specs` 仅用于基础设施/工具/文档等无 spec 变更
