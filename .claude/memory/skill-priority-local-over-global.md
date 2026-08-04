# 本地 Skill 优先于全局插件缓存

> 记忆元数据
> - 创建: 2026-08-04
> - 相关: skill 解析、writing-plans、9 层工作流
> - 状态: active

## 内容

**核心规则：调用 Skill 工具时，项目本地 `.claude/skills/` 下的同名 skill 优先于全局插件缓存（`~/.claude/plugins/cache/...`）。**

### 为什么

2026-08-04 在 Phase 3 执行层5 时，`superpowers:writing-plans` 被解析到了全局插件缓存，采用了其默认保存路径 `docs/superpowers/plans/`。但项目本地 `.claude/skills/superpowers/writing-plans/SKILL.md` 明确覆盖为 `openspec/changes/<name>/plan.md`。结果创建了错误的 `docs/` 目录。

### 如何应用

1. 调用任何 skill 前，先检查 `.claude/skills/` 下是否有同名本地版本
2. 有本地版本 → 读取并严格遵循本地版本的路径/规则约定（项目适配优先）
3. 无本地版本 → 才使用全局插件缓存的 skill
4. Skill 输出里的保存路径如果与项目约定冲突，以项目约定为准（如 [development-workflow.md](../rules/development-workflow.md) 定义的 openspec/ 结构）
5. 每次会话开始时确认要用的关键 skill 是本地版还是全局版，特别是 `superpowers:writing-plans`、`superpowers:brainstorming` 等 9 层工作流核心 skill

---

## 相关链接

- [开发工作流规则](../rules/development-workflow.md)
- 本地覆盖 skill 示例：`.claude/skills/superpowers/writing-plans/SKILL.md`（保存路径 `openspec/changes/<name>/plan.md`）
