# Agent Platform

基于 Spring AI 的智能服务项目，计划接入多个模型并服务不同业务场景。项目使用 Java 21，采用单 Maven 模块和单应用部署，代码按功能组织。

## 目录结构

```text
src/main/
├── java/com/agent/platform/
│   ├── user/domain/                   # 用户表映射
│   ├── access/domain/                 # API Key 表映射
│   ├── billing/domain/                # 充值与额度表映射
│   ├── agent/domain/                  # AI 能力与调用记录表映射
│   ├── model/
│   │   ├── service/                   # 模型选择、路由和调用入口
│   │   ├── domain/                    # 平台模型定义、参数和结果
│   │   ├── adapter/springai/           # Spring AI 调用适配
│   │   └── configuration/             # 模型客户端配置和 Bean 装配
│   └── shared/web/                    # 跨功能共用的 HTTP 异常映射
└── resources/db/migration/            # Flyway SQL 迁移脚本
```

应用启动类放在 `com.agent.platform` 根包。每个业务的数据库实体直接放在 `domain` 包，请求、响应和枚举分别放在 `domain/dto`、`domain/vo` 和 `domain/enums`。业务接口放在 `service`，实现放在 `service/impl`。

## 构建

使用 JDK 21 和 Maven 3.9 或更高版本，在仓库根目录运行 `mvn clean package`。

项目规范参见 [AGENTS.md](AGENTS.md)，后续规划参见 [ROADMAP.md](ROADMAP.md)。
