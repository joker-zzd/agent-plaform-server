# Agent Platform 项目开发规范

## 1. 适用范围

本规范适用于整个 `agent-platform` 仓库。

## 2. 架构与依赖

- 项目采用单个 Maven 模块和单个 Spring Boot 应用，启动类位于 `com.agent.platform` 根包。
- 代码按业务能力分包，功能包内部按实际需要划分接口、业务服务、数据库实体和数据访问。
- HTTP 接口通过业务服务执行业务流程。框架 Bean 在对应功能的配置包中装配。
- Agent 通过模型调用契约访问模型能力。功能包通过公开入口协作，禁止循环依赖。
- 电商、运维、HR 等场景按各自的业务功能分包，或通过 Adapter、MCP Server 接入。通用 Agent 流程通过扩展契约复用场景能力。

## 3. 包职责

- 功能包的 `api` 放 HTTP Controller。请求体放在 `domain.dto`，响应体放在 `domain.vo`。接口需要组合多表字段时，按接口用途定义响应对象。
- 功能包的 `service` 放业务接口，`service.impl` 放对应实现，负责流程、状态判断和事务编排。
- 数据库表映射实体直接放在所属功能的 `domain` 包，类名沿用 `DO` 后缀。
- 功能包的 `repository` 放 Spring Data JDBC 数据访问接口和查询实现。Flyway SQL 脚本放在 `src/main/resources/db/migration`。
- 功能包的 `domain.enums` 放该业务使用的枚举。已落库的状态使用显式编码与数据库字段对应。
- `model.service` 提供模型调用入口，负责选择和路由模型。
- `model.domain` 保存模块之间使用的模型定义、请求、结果和模型调用契约。该包保持独立于 Web、Spring AI 和数据库框架。
- `model.adapter.springai` 负责 Spring AI 调用及对象转换。
- `model.configuration` 负责模型配置属性和 Spring Bean 装配。
- `shared.web` 保存跨功能共用的 HTTP 异常映射。

## 4. Java 编码规范

- 使用 Java 21，类名使用 UpperCamelCase，方法和变量使用 lowerCamelCase，常量使用 UPPER_SNAKE_CASE。
- 项目统一使用传统 Java 类，不使用 `record`，除非任务明确要求。
- DTO、Command、Result、Definition、配置对象等数据承载类统一使用 Lombok `@Data`，不手写 Getter 和 Setter。
- 不手写仅用于字段赋值的样板构造方法；框架需要时使用 Lombok `@NoArgsConstructor`、`@AllArgsConstructor` 或 `@RequiredArgsConstructor`。
- Spring Controller、Service、Configuration 和 Adapter 等行为类不使用 `@Data`；它们使用 `final` 依赖字段和 Lombok `@RequiredArgsConstructor` 完成构造器注入。
- 禁止字段注入；接口、枚举和异常类不强制使用 Lombok。异常需要调用父类构造方法时，可以显式编写有业务意义的构造方法。
- HTTP 请求和响应使用各自的 DTO。数据库实体用于表映射，业务 Service 按接口需要组装响应。
- 所有新增类和接口必须有说明职责的中文类级注释；公开方法、关键字段和不直观的业务逻辑必须添加中文注释。
- 注释解释业务目的、边界或设计原因，禁止只把代码逐字翻译成注释。
- 禁止在 Controller 中直接调用 `ChatClient`、拼接 Prompt 或处理 Tool Calling。
- 模型调用契约使用平台自己的类型，禁止直接引用 `ChatClient`、`ChatModel`、Advisor 或数据库框架类型。
- 异常应表达明确语义，禁止无说明地捕获并忽略异常。
- 敏感数据不得写入源码、默认配置、日志或任务记录。

## 5. 配置与接口规范

- 平台自定义配置统一使用 `agent.platform` 前缀。
- 密钥通过环境变量或外部配置注入，不得提交到 Git。
- HTTP API 统一使用 `/api/v1` 前缀。
- 对外响应使用明确 DTO，不直接暴露 Spring AI 或数据库对象。

## 6. 测试与变更规范

- 除非用户明确要求新增或修改测试，否则不编写测试相关代码。
- 未新增测试代码时，仍需根据变更范围执行已有测试或构建检查。
- 领域规则优先编写不依赖 Spring 容器的单元测试。
- Adapter 使用集成测试验证框架配置和边界转换。
- 每次修改后至少执行与变更范围匹配的 Maven 测试或构建检查。
- 不修改与当前任务无关的用户代码和配置。
