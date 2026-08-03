# slogan — 在线数据库与接口设计平台

口号生成与管理平台，支持接口设计、表设计、版本管理等模块。

## 给 AI 的快速指引

| 你想做什么 | 去哪里 |
|------------|--------|
| 了解项目怎么跑起来、用什么技术栈 | 继续往下读本文件 |
| 知道每次对话该遵守什么规则 | [CLAUDE.md](CLAUDE.md) |
| 查找所有规则文件的索引 | [AGENTS.md](AGENTS.md) |
| 了解完整的 9 层开发流程、路由裁决、门禁 | [.claude/rules/development-workflow.md](.claude/rules/development-workflow.md) |
| 发起一个新功能或修 bug | [todolist.md](todolist.md) → `/opsx:propose` |
| 查架构设计文档 | [wiki/](wiki/) |
| 查原始需求 | [requirement/](requirement/) |
| 了解 Agent 怎么调度 | [.claude/rules/agents.md](.claude/rules/agents.md) |

## 目录分工

```
slogan/
├── CLAUDE.md              # AI 入口：开工铁律 + 核心原则 + 详细参考链接
├── AGENTS.md              # 导航枢纽：所有规则文件的索引
├── todolist.md            # 进度追踪（阶段 + 任务清单）
├── MAIN.md                # 本文件：项目概述 + 技术栈 + 快速指引
│
├── .claude/               # AI 工作流核心（规则 + 技能 + 命令）
│   ├── rules/             # 10 个行为规则文件
│   ├── skills/            # 20 个技能定义
│   ├── commands/opsx/     # OpenSpec 衔接命令
│   ├── memory/            # 三层记忆系统
│   └── hooks/             # 自动化钩子
│
├── openspec/              # 规范驱动框架
│   ├── specs/             # 当前系统行为的事实来源（增量积累）
│   └── changes/           # 进行中的变更提案
│
├── code/                  # 源代码
│   ├── backend/           # Spring Boot (Java/Maven)
│   └── frontend/          # Vue 2 前端
│
├── wiki/                  # 项目知识库（架构规格 + DDL + Agent 配置）
├── agent/                 # AI 代理角色定义（5 个角色文件）
├── requirement/           # 需求文档与规范（原始需求材料）
├── reference/             # 参考实现与测试素材
└── mcp/                   # MCP 外部工具配置
```

## 各目录的关系

- **requirement/** 放原始需求文档 → 经过 `/opsx:propose` 变成 **openspec/changes/** 下的结构化提案
- **openspec/specs/** 是"系统现在长什么样"的唯一事实来源，通过 `/opsx:archive` 增量更新
- **wiki/** 放架构设计、DDL 等长期知识，不随单次变更而频繁变化
- **agent/** 定义 AI 角色的职责边界，供 `.claude/rules/agents.md` 引用
- **.claude/** 是唯一的运行层，里面的 rules 和 skills 驱动所有 AI 行为

## 技术栈

| 层 | 技术 |
|----|------|
| 后端 | Spring Boot 2.7 + MyBatis-Plus + MySQL |
| 前端 | Vue 2 + Vue Router + Element UI + Axios |
| AI 工具 | superpowers + gstack + OpenSpec (openspec-cn) |
