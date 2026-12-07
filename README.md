# MiYvTianJianH（后端）

蜜语甜间后端服务，Spring Boot + MyBatis + MySQL + Redis 实现。

技术备注：配套前端为**原生 HTML + CSS 为主、部分使用 Element Plus 组件**的 Vue 3 工程。

## 技术栈

- Spring Boot 3.2.8
- MyBatis（XML Mapper，`map-underscore-to-camel-case`）
- MySQL 8.0 / Redis
- Jakarta Validation 参数校验
- JWT 鉴权（用户端 + 商家管理端）
- 阿里云百炼兼容模式大模型接口（AI 对话）

## 目录结构

```
src/main/java/com/miyvtianjianh/
├── common/       统一响应、异常、错误码、雪花 ID
├── config/       全局配置（CORS、拦截器、Redis、AI 模型）
├── controller/   REST 接口层
├── dto/          请求 / 响应对象
├── entity/       数据库实体
├── mapper/       MyBatis Mapper 接口
├── security/     JWT 与登录上下文
├── service/      业务接口与实现
└── task/         定时任务
src/main/resources/
├── mapper/       MyBatis XML
├── data-init.sql 初始化数据
└── application-example.yml  配置模板
```

## 配置说明

真实的 `src/main/resources/application.yml` 含数据库口令与模型 API Key，已通过 `.gitignore` 排除，**不纳入版本管理**。

首次运行请复制配置模板并填写本地参数：

```sh
cp src/main/resources/application-example.yml src/main/resources/application.yml
```

需要填写的内容：

- `spring.datasource`：MySQL 地址、用户名、密码
- `spring.data.redis`：Redis 地址
- `ai.chat.base-url` / `ai.chat.api-key` / `ai.chat.model-name`：大模型服务地址、密钥与模型名（也可通过环境变量 `AI_CHAT_API_KEY` 注入）

## 本地运行

```sh
./mvnw spring-boot:run
```

默认端口 `8080`，接口前缀 `/api/v1`，接口定义见前端仓库 `MiYv/openapi.yaml`。