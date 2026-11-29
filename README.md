# Agent Platform

一个面向多业务场景的可扩展通用 Agent 平台。项目处于重新搭建阶段，当前保留 Java 21 与 Maven 多模块骨架。

## 模块结构

| 模块 | 职责 |
| --- | --- |
| `agent-core` | 通用领域模型、Agent Runtime 和扩展契约 |
| `agent-common` | 共享 API 对象、数据库适配和迁移脚本 |
| `agent-service` | 应用入口、HTTP 接口、应用业务流程、Spring 配置与模型适配 |

模块依赖方向为 `agent-service → agent-common → agent-core`，`agent-service` 也可直接依赖 `agent-core`。应用业务流程按业务能力分包，Spring Bean 和配置属性在 `configuration` 包装配。

## 构建

使用 JDK 21 和 Maven 3.9 或更高版本，在仓库根目录运行 `mvn clean package`。当前骨架可构建，应用启动入口和 API 待重新实现。

项目规范参见 [AGENTS.md](AGENTS.md)，后续规划参见 [ROADMAP.md](ROADMAP.md)。
