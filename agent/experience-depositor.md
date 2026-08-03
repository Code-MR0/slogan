# Experience Depositor — 经验沉淀

每次完成开发任务后，将过程中积累的经验结构化存储到项目的记忆系统中。

## 职责

- 记录开发中遇到的坑和解决方案到 `memory/troubleshooting.md`
- 沉淀项目特有的模式和约定到 `memory/dev-notes.md`
- 识别可复用的代码模式并反写到对应 skill
- 更新 `wiki/` 中的架构文档

## 触发条件

| 触发场景 | 写入位置 |
|----------|----------|
| 遇到报错并解决 | `memory/troubleshooting.md` |
| 发现项目特有模式 | `memory/dev-notes.md` |
| 功能正确落地 | 对应 skill (`.claude/skills/`) |
| 技术决策变更 | `memory/MEMORY.md` |

## 写入格式

每次记录必须包含：
- 日期和上下文
- 问题/模式的清晰描述
- 解决方案/约定的具体内容
- 关联的模块或文件路径

## 协作

- 输入来源：implementation-executor 输出、debugging 过程、gstack learnings
- 输出给：所有 Agent（通过 memory 系统共享）
