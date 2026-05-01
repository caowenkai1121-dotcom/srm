## Handoff: Stage 2 Complete → Stage 3 (前端 TypeScript 重构)

### Decided
- Spring Boot 升级至 3.2.5，Java 升级至 17，一步到位而非渐进
- 使用 springdoc-openapi 2.5.0 替代已不兼容的 springfox 3.0.0
- jjwt 0.11.5 → 0.12.6（API 有破坏性变更：builder/parser 模式不同）
- MyBatis-Plus 3.5.3.1 → 3.5.5（Spring Boot 3 兼容）
- SecurityConfig 从 WebSecurityConfigurerAdapter 改为 SecurityFilterChain Bean
- 105 个文件的旧 Swagger 注解（@Api/@ApiOperation/@ApiModel 等）全部移除，springdoc 基于 Spring MVC 注解自动生成文档
- 38 个文件的 javax.* → jakarta.* 迁移

### Rejected
- 渐进式升级（先升到 2.7.x → 3.0 → 3.2）：跳板版本无意义，直接升级
- 逐个替换 Swagger 注解为 @Tag/@Operation/@Schema：105 文件工作量过大，且 springdoc 自动文档已足够
- Redisson 替换 Lettuce：Redis 使用场景简单，无需额外依赖

### Risks
- prod 环境需要 Java 17 运行时，Docker 基础镜像需更新为 `eclipse-temurin:17-jre`
- jjwt 0.12.x 的 `Jwts.SIG.HS256` 要求密钥至少 256 bits，当前默认密钥需确保长度足够
- @EnableMethodSecurity 替换了 @EnableGlobalMethodSecurity，方法级权限注解行为可能有细微差异
- 内部类中的 Swagger 注解已全部移除，但注释版注解（@ApiModel("...")）变为空行，语义略有丢失

### Files Modified
- **pom.xml**: Spring Boot 3.2.5, Java 17, 依赖版本全量升级
- **SecurityConfig.java**: 完全重写（lambda DSL, SecurityFilterChain bean）
- **SwaggerConfig.java**: 从 springfox Docket 重写为 springdoc OpenAPI bean
- **JwtUtils.java**: jjwt 0.12.x API 适配
- **application.yml / application-docker.yml**: 移除 pathmatch/springfox，添加 springdoc
- **105 Java 文件**: javax→jakarta + Swagger 注解移除

### Remaining for Stage 3
- 前端引入 TypeScript（vue 文件 → tsx/ts）
- 类型安全改进
- 严格模式配置
- 组件类型定义
