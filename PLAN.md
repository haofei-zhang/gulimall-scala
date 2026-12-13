# gulimall-scala 补齐计划

> 2026-12-11 制定。配套规范见 [AGENTS.md](./AGENTS.md)（§13 为本计划的决策依据）；本文件只定阶段、要点和验收标准，实现细节在开工时再展开。
> 当前状态：阶段 1、2 已完成（2026-12-12），阶段 3、4 已完成（2026-12-13）；阶段 5 起未开工。每个阶段开工前单独和负责人确认。

## 背景

2024 年初按尚硅谷《谷粒商城》立项（当时前端为另一套后台脚手架），Scala+Java 混合开发；2025 年底前端换成 RuoYi-Vue-Plus 的 plus-ui 并重组包结构，重组后仅验证过项目能启动——公共组件装配失效即该次重构引入的回归。前端换血后未做后端适配，前后端契约基本对不上。

**总体目标**：后端适配 plus-ui 前端，逐步补齐半成品功能。

**排序主线**：阶段 1（装配）→ 阶段 2（异常，先讨论）→ 阶段 3（RESTful）→ 阶段 5（前端适配）；阶段 4 可穿插；6、7 随后；商品上架 ES 最后。
理由：所有功能都压在"公共 Bean 生效"上，装配必须最先；RESTful 化会产生新的错误返回路径，异常体系要在它之前定好；前端适配依赖接口形态定型。

## 执行纪律（负责人要求，2026-12-11）

之前 Scala+Java 混合开发踩过坑，因此所有"改法类"工作（写法替换、框架迁移、批量重构）必须小步推进：

1. 一次只改**同类中的一处**（一个 Converter、一个 Service、一个 Mapper…）；
2. 先验证该处通过：编译通过是底线；涉及运行时行为的（自动装配、序列化、AOP）必须启动验证或最小用例；
3. 通过后才推广到同类其余处；每处保持可独立回退；
4. **禁止**一次批量替换后统一验证。

本纪律适用于全部阶段，尤其是阶段 9 的写法整改清单。

## 阶段 0：清理（随时可做，不依赖其他阶段）

- [x] `gulimall-service/` 删除（负责人已于 2026-12-12 处理）。
- [x] `.gitignore` 的 `.DS_Store` 已修复（2026-12-11）。
- [x] 阶段 1 代码已提交：`289d41f`「公共模块自动装配」。

验收：`git status` 干净，全量编译通过。

## 阶段 1：公共模块自动装配 —— 已完成（2026-12-12）

**目标**：common 三个模块里的 Bean 不再依赖启动类包扫描，服务引入依赖即生效。

实际做法（与原计划的差异已标注）：
- 三个模块各建一个自动配置类，放各自的 `autoconfigure` 包，用 `AutoConfiguration.imports` 注册：
  - `common-core` → `CoreAutoConfiguration`，用 `@Import` 导入两个切面和 `SpringUtils`（三类去掉 `@Component`）。
  - `common-web` → `WebAutoConfiguration`，声明 `Jackson2ObjectMapperBuilder` Bean（原 `JsonConfig` 删除）。
  - `common-mybatis` → `MybatisFlexAutoConfiguration`，声明官方 `MyBatisFlexCustomizer` Bean，在 `customize(FlexGlobalConfig)` 里设逻辑删除列（原 `MybatisFlexConfig` 删除）。
- admin、product 的 pom 补上 `common-web`、`common-mybatis` 依赖。
- **差异 1**：没用 `@ConditionalOnWebApplication`——Spring Boot 文档没写它的 `type` 属性，按"只依据官方文档"的原则弃用；gateway 不依赖 common 模块，本身不受影响。
- **差异 2**：逻辑删除没用 `@PostConstruct` / `InitializingBean`，改用 MyBatis-Flex 官方文档公开的 `MyBatisFlexCustomizer` 扩展点，时机由框架保证，比原计划更正规。
- **顺带完成**：根 pom 显式声明 `maven-surefire-plugin` 3.5.3。此前用 Maven 内置的 2.12.4，不认识 JUnit 5，测试会被静默跳过。

验收结果：18 个测试全部通过，每个模块都做了对照实验（临时移除装配 → 断言变红 → 恢复 → 重跑变绿）。
- `@MethodLog` / `@MethodRetry` 行为已验证：重试切面按 `maxRetry` 重试（`maxRetry=3` 共执行 4 次），日志切面打印方法名、入参、返回值、耗时，且注解开关生效。
- `del` 逻辑删除生效：删除语句从物理 `DELETE` 变成 `UPDATE ... SET del = 1`，有行为测试。
- Scala 集合 JSON 序列化正常（`List` → `[1,2,3]`，`Map` → `{"k":"v"}`），Java 类型不受影响。
- gateway 补起点测试时发现它缺 `scala-library`（启动类是 Scala，运行时会 `NoClassDefFoundError`），已补。

**遗留（本阶段未做）**：
- [x] gateway 起点测试：补 `spring-boot-starter-test` 依赖，加启动基线测试。
- [x] `@MethodLog` / `@MethodRetry` 的行为测试：造一个用到这两个注解的测试 Bean，验证切面真的拦截并生效。
- Jackson 的 `modules(...)` 改为 `modulesToInstall(...)`：**负责人决定（2026-12-12）不在本阶段处理**，推到阶段 5 前后端联调、出现具体问题时再定。背景：现有写法会关闭 Spring/Jackson 的模块自动发现（Spring Framework Javadoc 原文），`LocalDateTime` 等时间字段的序列化可能受影响；联调时若接口返回的时间格式异常，优先查这里。
- [ ] `FilerException: Attempt to recreate ... TableDef` 告警（既存问题，不影响构建）。来源已在阶段 4 查清，见阶段 4 的遗留。

## 阶段 2：异常体系设计 —— 已完成（2026-12-12）

**目标**：一套现代、全面的异常体系，让业务提示能真正到达前端。

**负责人拍板的三项（2026-12-12，均采用推荐方案）**：
- HTTP 状态一律 200，语义全在 `code` 里。
- 错误码按需细分：基准三码不变，只有需要被程序识别的错误才建码，`11000–17999` 按模块预留。
- 全局处理放 common-web 自动装配，admin 的 `ExceptionConfig` 删除。

实际做法（日常要遵守的规范已写进 AGENTS.md §8）：
- `common-core`：新增 `BusinessException`（Java）；`ResultErrorEnum` 增加 `PARAM_INVALID`（10001）、`BAD_REQUEST`（10002）、`FORBIDDEN`（20001），`ERROR` / `UNAUTHORIZED` 的提示改成中文；`ResultVo` 增加带 `msg`、`data` 的 `error` 重载。
- `common-web`：`GlobalExceptionHandler`（Scala，继承 Spring 的 `ResponseEntityExceptionHandler`，只覆盖 `handleExceptionInternal` 一个出口）和 `SaTokenExceptionHandler`；两个自动配置类都带 `@ConditionalOnMissingBean`，服务里注册了自己的子类就让位。`spring-webmvc`、`sa-token-core` 声明为 optional 依赖。
- 5 处 `throw new RuntimeException` 全部换成 `BusinessException`（product 分类 3 处、admin 登录 2 处）。
- `SysLoginController.login` 加 `@Validated`，`LoginDto` 上已有的 `@NotBlank` 开始生效。

与讨论稿的差异：
- `SaTokenExceptionHandler` 单独成类，没有并进 `GlobalExceptionHandler`：一个类没法只让一部分方法「类不存在时不加载」，只能拆开，并用 `@Order` 保证它排在前面。
- 多了一个讨论稿里没有的扩展方式：服务继承 `GlobalExceptionHandler` 注册为 Bean 后，自动配置让位（已验证）。
- 校验失败的日志级别是 INFO（讨论稿写的是 WARN）：这是调用方的输入问题。

验收结果：
- 全量构建通过：21 个模块，39 个测试全绿（阶段 1 结束时 18 个，新增 21 个）。每个装配点都做了对照实验：未登记自动配置时红、登记后绿；去掉让位条件时红、恢复后绿。
- 业务异常：5 处中文提示都到达响应体。其中「父分类不存在」「用户不存在」「密码错误」三处有接口级用例；「最多支持三级分类」「存在子分类，无法删除」是同一写法的替换，只验证了编译。
- 参数校验：`POST /login` 空参数返回 `code:10001`、拼接的 `msg` 和 `data:[{field, message}]`；参数上直接标的约束、手动校验抛出的 `ConstraintViolationException` 也验证了。
- 坐实了一个推断：拦截器里 `StpUtil.checkLogin()` 抛的 `NotLoginException` 能被 `@ExceptionHandler` 接住。
- 「业务异常的中文提示出现在前端」只验证到接口响应层（MockMvc）。浏览器里真正显示要等阶段 5：当前前端对非 `200` 的码会以通知形式显示 `msg`，但未登录不会弹「重新登录」。

**需要知道的副作用**：服务内不存在的地址现在也返回 HTTP 200 加 `{code:10000, msg:"请求地址不存在"}`，不再是 HTTP 404。这是「HTTP 一律 200」的直接结果，已验证。

**遗留（本阶段未做）**：
- [ ] 网关层错误统一：下游服务不可用时返回的不是 `{code, msg}`（推断，未实测），需要单独立项。
- [ ] `MethodRetryAspect`、`AbstractMethodKeepOnceAspect` 里的 `RuntimeException`：推到阶段 7 / 9。
- [ ] 「依赖 common-web 但没有 Sa-Token」时 `SaTokenExceptionAutoConfiguration` 让位的路径没有模块能实测。
- [ ] 未登录的其他场景（过期、被顶、被踢）的提示映射没有逐个验证。
- [ ] search 模块没有纳入（它不依赖 common-web）。

## 阶段 3：接口 RESTful 化 —— 已完成（2026-12-13）

**目标**：全部 Controller 改为 RuoYi 的 RESTful 风格（新接口此前已按此要求写）。

要点：
- 存量迁移：`POST /insert`→`POST`、`POST /update`→`PUT`、`POST /delete`→`DELETE`（删除路径传 id 列表），查询保持 GET。
- 成功码不变（`0`/`10000`/`20000`）。
- 需要前端联调的接口在阶段 5 前保持兼容或同步改。

验收：admin/product 全部接口 RESTful 化，编译通过，接口清单更新到本文件或 AGENTS.md。

实际做法（日常要遵守的规范已写进 AGENTS.md §5、§8、§13）：
- 存量里有增删改的只有 `CategoryController` 一个，三处逐个迁移：`POST /category/insert`→`POST /category`、`POST /category/update`→`PUT /category`、`POST /category/delete`（请求体传 id 数组）→`DELETE /category/{catIds}`。每处都是「先写新地址的用例看到红 → 改映射 → 看到绿」。
- 删除的路径变量用 `Array[Integer]` 接（RuoYi 写法）。Spring 官方 Type Conversion 页只写了「声明为非 String 时自动转换、默认支持简单类型」，没有明写逗号拆分，按 AGENTS.md §14 向负责人说明后选定。MockMvc 用例已坐实：单个 id、逗号分隔的多个 id、非数字 id（返回 `10002`）。
- 上架接口 `POST /spuInfo/{id}/up` 改为 `PUT`（负责人选定）：上架是状态变更，RuoYi 的 `changeStatus`、`resetPwd` 都是 PUT。
- admin 的 5 个接口本来就是 GET 查询、POST 提交，没有改动。登录、验证码和查询类接口的路径也没动，留给阶段 5 和网关前缀、响应结构一起定。
- 前端没有页面调用 `/category/*`、`/spuInfo/*`，没有兼容包袱；网关 CORS 是 `addAllowedMethod("*")`，不用改。
- 新增两个测试类：`CategoryControllerTests`（分类接口的路由、参数绑定和落库结果）、`ApiInventoryTests`（admin、product 各一个，接口清单守护）。

验收结果：
- 全量构建通过：21 个模块，50 个测试全绿（阶段 2 结束时 39 个，新增 11 个）。
- 每个迁移点都有红 → 绿对照；两个清单用例也都做过对照（product 清单要求 PUT 时上架接口还是 POST → 红，改后绿；admin 清单故意写错一处 → 红，恢复后绿）。
- `CategoryControllerTests` 9 个用例：新增落库且 `del = 0`；修改只更新传入的字段；删除是逻辑删除（行还在、`del = 1`），逗号分隔的多个 id 逐个绑定；三个旧地址都已下线且不产生副作用。
- 测试前后库的行数一致，没有残留数据。

**顺带查清的事实**（已写进 AGENTS.md）：
- MyBatis-Flex 插入时会自动给逻辑删除列填正常值，不需要显式赋值。开工前「`del` 未赋值会写不进库」的推断不成立，没有为此改代码。
- 坐实了一个既存缺陷，见下面的遗留。

**遗留（本阶段未做）**：
- [ ] **新增分类有两种情形写不进库**（既存缺陷，已验证）：不带 `parentCid`（即新增顶级分类）时报 `Column 'parent_cid' cannot be null`；省略 `sort` 等可选字段时报 `Column 'sort' cannot be null`。前端只看到「系统异常，请稍后重试」。原因是 `PmsCategoryServiceImpl.insert` 用 `insert(entity)`，null 字段显式写库。建议换成 `insertSelective`（官方文档：忽略 null，数据库默认值才生效），一行改动，两种情形一起解决。负责人决定（2026-12-13）不在本阶段修，留到阶段 7 统一修：前后端联调时能更清晰地观测这个问题。

## 阶段 4：Converter 升级 mapstruct-plus —— 已完成（2026-12-13）

**目标**：从原生 MapStruct 迁到 mapstruct-plus（根 pom 已引入 starter 与 `MapstructUtils`）。

实际做法（与原计划的差异已标注；日常要遵守的规范已写进 AGENTS.md §4、§5、§6）：
- **版本定为 1.5.3**（负责人 2026-12-13 选定；原 pom 是 1.5.0）。依据是官方「类库 / Starter 集成指南」：1.5.3 之前生成的 Mapper 实现类靠消费方应用的包扫描注册，扫不到时「编译与启动均正常，运行期才抛 cannot find converter」。本项目的转换关系标在 model 模块，包 `cn.gulimall.demo.model.*` 不在 `cn.gulimall.admin` / `cn.gulimall.product` 的扫描范围内，正好是这种情形。1.5.3 起改为编译期清单 `META-INF/mapstruct-plus/module-mappers` 注册。
- `gulimall-model/pom.xml` 补 `mapstruct-plus-spring-boot-starter`（原计划写的是「mapstruct-plus 依赖」）。
- **差异**：去掉了根 pom 对 MapStruct 1.5.5.Final 的版本管理，以及 model pom 里的 `mapstruct`、`mapstruct-processor` 显式依赖。依据是官方安装页「由于其已经内嵌 Mapstruct，请不要再引入 Mapstruct 相关依赖」；而且原配置自相矛盾——实际在跑的注解处理器是 1.6.3（mapstruct-plus 1.5.0 内嵌的版本），运行时却被钉在 1.5.5.Final。**这一条是按推荐做法执行的，负责人没有单独确认，不同意可以单独撤回。**
- 三处转换逐个迁移。每处都是：先补基线用例并在旧实现下跑绿 → 迁移 → 用例仍绿 → 做一轮变异对照。
  1. `PmsCategory` → `PmsCategoryVo`（原来是 `BeanUtils.copyProperties`）：新增分类树用例。
  2. `PmsCategoryDto` → `PmsCategory`（原 `CategoryConverter.toPo`）：沿用 `CategoryControllerTests` 里核对落库的 7 个用例。
  3. `SysMenu` → `SysMenuVo`（原 `MenuConverter.toVo`）：新增菜单导航用例（造用户 → 真实登录 → 把整棵菜单树与库逐节点比对）。
- `CategoryConverter`、`MenuConverter` 已删除；`MenuConverter.fillChildrenMenu` 改成 `SysLoginServiceImpl` 的私有方法。
- **差异**：原计划「保持现有忽略字段语义（`del`、`catLevel`、`children` 等）」里列的字段，全部是只存在于目标类的字段。mapstruct-plus 的 `@AutoMapping(ignore = true)` 只能标在源类字段上，这类字段没有地方可标，实际靠默认策略 `unmappedTargetPolicy = IGNORE` 跳过。等价性改为核对生成物。
- **差异**：原计划没提反向转换。实际三个注解都带了 `reverseConvertGenerate = false`，只生成用到的方向（不写的话每个方向都会生成一份）。

验收结果：
- 全量构建通过：21 个模块，52 个测试全绿（阶段 3 结束时 50 个，新增 2 个）。
- 等价性：三处生成物逐字段核对过，赋值的字段集合与原实现一致，目标类独有的字段没有被赋值。
- 每处都有对照：旧实现下基线用例绿 → 迁移后绿；临时去掉 `@AutoMapper` → 红（`cannot find converter`）；临时忽略一个源字段（分类的 `sort`、菜单的 `icon`）→ 用例在该字段处红；恢复后绿。
- 顺带实测：同一个应用依赖两个带转换器的 model 模块（product 依赖 product-model 和 search-model）时，两边的转换都可用，连续 5 次构建各模块生成的适配类都不同名。官方 FAQ 说的「多模块同名适配类冲突」在 1.5.3 下没有出现。

**原计划的验收项有一句作废**：「编译无 `Unmapped target property` 警告」。这句对原生 MapStruct 成立，mapstruct-plus 默认忽略这类字段，本来就不会告警。

**遗留（本阶段未做）**：
- [ ] **增量构建不重新生成转换器**（既有的构建问题，原因已查清，未修，**待负责人决定怎么处理**）。根 pom 把 `scala-maven-plugin` 的 `compile` 绑在 `process-resources` 阶段，它先把 Java 源码编一遍；`maven-compiler-plugin` 只在 clean 构建里再编一遍，而注解处理器只配在后者上。结果是新增或修改 `@AutoMapper` 后直接 `compile`，转换器还是旧的，运行时才报 `cannot find converter`（已验证）。现在先靠 `clean` 构建绕开（AGENTS.md §12）。根治需要调整 scala 插件与 compiler 插件的分工，牵涉全部模块，超出阶段 4 的范围，建议单独立项。
- [ ] `FilerException: Attempt to recreate ... TableDef`：与上一条同源，出在 `gulimall-admin-model`、`gulimall-product-model`（此前记成 product 模块，已更正）。
- [ ] IDEA 里的表现没有验证（本次只用 Maven 命令行）。改了 pom 或加了 `@AutoMapper` 要 Reload Maven + Rebuild。
- [ ] 目标类多出来的字段没有任何编译期提醒。是否收紧 mapstruct-plus 的全局策略（把 `unmappedTargetPolicy` 设为 WARN 或 ERROR）待定；现状是默认忽略，规范见 AGENTS.md §6。

## 阶段 5：前端适配 plus-ui

**目标**：打通登录 → 首页 → 菜单导航全链路（当前约 200 处前端调用里只有 `/admin/code` 对得上）。

要点（按依赖顺序）：
0. **前置（2026-12-12 查库发现）**：后台库 `sys_user`、`sys_role`、`sys_role_menu`、`sys_user_role` 全是 0 行，只有 `sys_menu` 31 行。**登录会因为查不到用户直接失败**，开工前要先造出管理员用户、角色及关联数据。
1. `request.ts` 成功码判定改为 `0`（注意现写法 `res.data.code || 200` 会把 0 吞掉），`20000` 对应重新登录。
2. 登录链路对齐：`/auth/login`→`/login`、字段差异（`username` vs `mobile`）、验证码字段（`captchaEnabled` vs `enable`）、`isEncrypt` 加密链路是否启用需前后端同步决定。
3. `getInfo` / `logout` 对齐。
4. `getRouters`：后端需输出 RuoYi 路由结构（`component` 字符串、Layout/ParentView/InnerLink），**工作量最大的单点**。
5. 启动即调用的 `/auth/tenant/list`、`/resource/sse`：后端补接口或前端关闭开关（`VITE_APP_SSE` 等）。

验收：验证码 → 登录 → 用户信息 → 动态菜单导航全链路可操作。

## 阶段 6：分页

**目标**：补齐列表分页（`PageVo` 现为空壳）。

要点：
- 定统一分页返回结构（对齐 RuoYi 前端期望的 `{code, msg, rows, total}`，成功码仍走 `0`）。
- 基于 mybatis-flex 的 `QueryPager` 实现；前端参数 `pageNum`/`pageSize`。

验收：任一列表页分页可用。

## 阶段 7：安全与半成品补课

逐项清单：
- [ ] `GET /sys/user/info` 脱敏：改返回 VO，去掉 `password`、`salt`。
- [ ] 验证码：登录时校验 + 过期时间（`SysCaptcha.expireTime` 目前从不赋值）。
- [ ] logout 真正登出（`StpUtil.logout()` 目前无人调用）。
- [ ] `getUserMenuList` / `getUserPermissions` 按角色过滤（现为全量返回，注释"开发测试"）。
- [ ] `PmsBrandMapper` 补 `@Mapper`。
- [ ] 新增分类写不进库的两种情形（顶级分类、省略可选字段）：`PmsCategoryServiceImpl.insert` 的 `insert` 改 `insertSelective`。阶段 3 坐实，负责人 2026-12-13 决定留到这里统一修，前后端联调时便于观测。修的时候把「新增顶级分类」「省略可选字段」两个用例加进 `CategoryControllerTests`。
- [ ] 商品上架补完：`PmsSpuInfoServiceImpl.up` 的三处 TODO、空 `Attrs` 对象、恒为 false 的 `contains` 过滤；`SpuInfoController.up` 接上 service；`ElasticSearchConfig` 落地。
- [ ] `MethodRetryAspect.throwException` 属性要么实现要么删除。

## 阶段 8：代码生成器改为模板生成

**目标**：弃用 mybatis-flex 官方 codegen（现 `gulimall-test/flex-codegen`），改用模板引擎按项目规范生成全套分层代码。

要点：
- 模板引擎已定 FreeMarker（2026-12-11）：undefined 变量默认报错防静默坏代码、报错带行号、持续维护；PO/TableDef 模板可参考 mybatis-flex 内置 codegen 的 FreeMarker 实现。
- 模板内容严格对齐 AGENTS.md：RESTful Controller、Service trait + impl、`@Mapper` trait、PO/TableDef、DTO/VO、mapstruct-plus 转换——因此**依赖阶段 2/3/4 规范定型后再开工**。
- 生成物（负责人 2026-12-11 确认全要）：后端全套 + 前端 `api/<模块>/<功能>/{index.ts,types.ts}` + `views/<模块>/<功能>/index.vue` + 菜单 SQL。
- 表结构来源：`information_schema` 或 JDBC 元数据；产物直接落到对应 model 模块与服务模块路径。
- 生成器放 `gulimall-test/` 下新模块，或直接替换 flex-codegen。

过渡：生成器落地前，新表的 PO/TableDef 仍可用 flex-codegen 生成或手写；分层代码按 AGENTS.md §12 手写。

验收：拿一张新表（建议选 coupon 模块首表）端到端生成 → 编译通过 → 接口按 RESTful 可调。

## 阶段 9：写法简洁化整改（2026-12-11 梳理，执行严格遵循上述执行纪律）

减行数类（前两项与阶段 4 合并做）：
- [x] PO→VO 手动复制改 `MapstructUtils.convert`（PmsCategoryServiceImpl 等）——阶段 4 已完成（2026-12-13）。
- [x] `@Mappings` 全字段罗列精简为只写 ignore 项（MenuConverter、CategoryConverter）——阶段 4 已完成（2026-12-13）：两个类已删除，同名字段自动映射，只剩目标类独有的字段需要留意。
- [ ] 验证码 base64 改 `ImgUtil.toBase64`（SysCaptchaServiceImpl）
- [ ] 树填充递归抽 common `TreeUtils`（fillChildren / fillChildrenMenu 两处合一）

风格类（2026-12-11 决定：**仅记录，逐条单点验证可用性后再定**）：

> 混合编译下 Scala 对 Java 重载/varargs/SAM 的推断有历史坑——"更简洁"不等于"可用"，现存的"啰嗦"写法可能正是当时为绕过编译器问题而写的。每条先单独写最小编译用例验证，通过且负责人认可后才写进 AGENTS.md §5 推广；验证不通过则保留现状，并在此记录原因。

- [ ] 单表达式方法体省大括号（纯语法，低风险）
- [ ] 模块内部用 Scala 集合做分组/过滤（`asScala` 转换，对外签名不变）
- [ ] Scala 语境 `x == null` 替代 `Objects.isNull`
- [ ] `.in(0, 1)` varargs 替代 `util.Arrays.asList` ——验证点：mybatis-flex 的 `in` 有多个重载（单值/集合/数组/带条件开关），叠加 Scala `Int`→`Integer` 装箱，混编下重载解析可能选不中；显式写法疑似当时编译器无法识别的痕迹
- [ ] 启动类 `extends App` → 显式 `def main`（稳妥性而非简洁性）
- [ ] `AbstractMethodKeepOnceAspect` 的 parameterNameDiscoverer 提为字段

## 维护

- 每阶段完成后：更新本文件该阶段状态，并同步 AGENTS.md 对应小节（§15 维护规则）。
- 阶段 2 的方案已补进 AGENTS.md §8（2026-12-12）。
- 阶段 3 的规范已补进 AGENTS.md §5、§8、§13（2026-12-13）。
- 阶段 4 的规范已补进 AGENTS.md §2、§4、§5、§6、§11、§12、§13（2026-12-13）。
