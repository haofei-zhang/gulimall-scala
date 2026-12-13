# gulimall-scala 项目规范

> **使用方式（写给后续任务）**：动手前先通读本文件，用它确定约束和文件落点；本文件没写到的细节才去读源码，且只读任务涉及的那几个文件。
> 本文件由代码归纳而来（归纳于 2026-12-11，阶段 1 完成后更新于 2026-12-12、对应提交 `289d41f`；阶段 2 完成后再次更新于 2026-12-12；阶段 3、阶段 4 完成后更新于 2026-12-13）。**与代码不一致时以代码为准**，并在完成任务的同一轮更新本文件。
> 标「已验证」的是实际跑过的；标「推断」的是读代码得出、未实际运行确认的。

## 1. 项目定位与现状

《谷粒商城》学习项目的 Scala 版：Spring Boot 3.2.5 + Spring Cloud 2023.0.1 + Spring Cloud Alibaba 2023.0.1.0（Nacos 注册与配置、Gateway）+ MyBatis-Flex 1.8.9 + Sa-Token 1.37.0 + mapstruct-plus 1.5.3（对象转换）；Java 21 / Scala 2.13.11；Maven 多模块；groupId `cn.gulimall.demo`，版本 `1.0-SNAPSHOT`。后台管理前端是 RuoYi-Vue-Plus 的 plus-ui 5.5.1-2.5.1 脚手架，基本未改。

- 背景：2024 年初按尚硅谷《谷粒商城》课程立项（当时前端是另一套后台脚手架），Scala+Java 混合开发是为学习 Scala 而做的刻意选择；2025 年底接触 RuoYi-Vue-Plus 后把前端换成 plus-ui 并重组了包结构，重组后仅验证过项目能启动。
- 当前目标：逐步补齐项目，优先让后端适配 plus-ui 前端（换前端后尚未做适配）；商品上架到 ES 只写了一半。
- README 里写的 Dubbo、Sentinel、Seata 都没接入（Dubbo 只在根 pom 的 `dependencyManagement` 里声明）。
- 测试从 2026-12-12 起才建立（此前为零），现有 52 个：admin 23（启动基线 + 三个公共模块的自动装配 + 两个切面的行为 + 全局异常处理 8 + 接口清单 1 + 菜单导航 1）、product 27（启动基线 + 逻辑删除行为 + 全局异常处理 10 + 扩展方式 3 + 分类接口 10 + 接口清单 1）、gateway 1、search 1（启动基线）。规范见 §12。建表语句在 `doc/mysql/*.sql`。

## 2. 模块地图

| 模块（仓库相对路径） | 包名 | 内容 | 状态 |
|---|---|---|---|
| `gulimall-common/gulimall-common-core` | `cn.gulimall.core` | 统一返回体、错误码、业务异常 `BusinessException`、工具类、常量、AOP 注解（工具类和常量多数移植自 RuoYi-Vue-Plus）；自动配置 `CoreAutoConfiguration` | 可用 |
| `gulimall-common/gulimall-common-mybatis` | `cn.gulimall.mybatis` | 只有 `MybatisFlexAutoConfiguration`：用官方 `MyBatisFlexCustomizer` 把逻辑删除列设为 `del` | 可用（admin、product 依赖） |
| `gulimall-common/gulimall-common-web` | `cn.gulimall.web` | `WebAutoConfiguration`（给 Jackson 注册 Scala 模块）；全局异常处理：`GlobalExceptionAutoConfiguration` + `handler/GlobalExceptionHandler`，类路径里有 Sa-Token 时再加 `SaTokenExceptionAutoConfiguration` + `handler/SaTokenExceptionHandler` | 可用（admin、product 依赖） |
| `gulimall-model/gulimall-admin-model` | `cn.gulimall.demo.model` | `sys_` 表 6 张的 PO/TableDef，`LoginDto`、`SysMenuVo`、`VerifyCodeResultVo`；对象转换关系标在源类上（`SysMenu` → `SysMenuVo`） | 可用 |
| `gulimall-model/gulimall-product-model` | `cn.gulimall.demo.model`（与 admin-model 同包） | `pms_` 表 13 张的 PO/TableDef，`PmsCategoryDto`、`PmsCategoryVo`；对象转换关系标在源类上（`PmsCategoryDto` → `PmsCategory`、`PmsCategory` → `PmsCategoryVo`） | 可用 |
| `gulimall-model/gulimall-search-model` | `cn.gulimall.search.model` | `SkuEsModel` | 可用 |
| `gulimall-modules/gulimall-gateway` | `cn.gulimall.gateway` | Spring Cloud Gateway（webflux）+ 全局 CORS | 可用 |
| `gulimall-modules/gulimall-admin` | `cn.gulimall.admin` | 登录/验证码/菜单导航/用户信息 | 可用 |
| `gulimall-modules/gulimall-product` | `cn.gulimall.product` | 分类 CRUD、SPU 上架（未完成） | 部分可用 |
| `gulimall-modules/gulimall-search` | `cn.gulimall.search` | 启动类 + 空的 `ElasticSearchConfig` | 骨架 |
| `gulimall-modules/gulimall-{coupon,member,order,ware}` | — | 只有 pom | 空壳 |
| `gulimall-test/flex-codegen` | `cn.gulimall.gen` | MyBatis-Flex 代码生成器入口 | 工具（已定替换为模板生成，PLAN.md 阶段 8） |
| `gulimall-test/java-learn` | `cn.gulimall.test` | 零散练习代码（main 方法） | 与业务无关 |
| `gulimall-ui` | — | 前端，独立 npm 工程 | 脚手架 |

- 根 pom 聚合四个：`gulimall-common`、`gulimall-model`、`gulimall-modules`、`gulimall-test`。
- **依赖方向**：admin、product 依赖 `common-core` + `common-web` + `common-mybatis` 和自己的 `xxx-model`；product 额外依赖 `search-model`。search、gateway 不依赖任何内部模块，**但它们的启动类是 Scala 写的，必须自己声明 `scala-library`**（gateway 曾漏掉，导致运行时 `NoClassDefFoundError: scala/Function0`，2026-12-12 补上）。服务模块之间互不依赖，model 不依赖任何服务，common 不依赖 model。`common-web` 依赖 `common-core`；它用到的 `spring-webmvc`、`sa-token-core` 是 **optional** 依赖，不向下传递，所以 common-web 里按类是否存在决定是否生效的自动配置类都带 `@ConditionalOnClass`。model 模块依赖 `mapstruct-plus-spring-boot-starter`：PO/DTO/VO 上的 `@AutoMapper` 在编译 model 模块时生成转换器（版本由根 pom 管理，规范见 §6）。
- **公共模块一律走自动装配**（`@AutoConfiguration` + `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`），服务引入依赖即生效，**不要给启动类加 `scanBasePackages`**。给 common 模块新增需要注册的 Bean 时：放进该模块的 `XxxAutoConfiguration`，用 `@Import` 导入或声明 `@Bean`；**不要用 `@ComponentScan`，类上也不要再标 `@Component`**（Spring Boot 文档要求自动配置类不开组件扫描，避免重复注册）。自动配置类放各模块的 `autoconfigure` 包，且必须是**顶层类**（Scala 里嵌在 class 内部的类不是静态的，不能当配置类）；一个关注点一个顶层自动配置类，各自登记到 `AutoConfiguration.imports`。
- `gulimall-modules/gulimall-ware/src/main/java` 是未入库的空遗留目录，**不是模块，不要往里放代码**。（`gulimall-service/` 已于 2026-12-12 由负责人删除。）

**要找什么去哪找**

| 目标 | 位置 |
|---|---|
| 版本号 | 根 `pom.xml` 的 `<properties>` |
| 返回体、错误码 | `gulimall-common/gulimall-common-core/src/main/java/cn/gulimall/core/domain/` |
| 业务异常 | `gulimall-common/gulimall-common-core/src/main/java/cn/gulimall/core/exception/` |
| 全局异常处理 | `gulimall-common/gulimall-common-web/src/main/java/cn/gulimall/web/handler/`，装配在同模块的 `autoconfigure/` |
| 某服务的接口清单 | §8「接口清单」表（源头是 `gulimall-modules/<服务>/src/main/java/cn/gulimall/<服务>/controller/`，由各服务的 `ApiInventoryTests` 与表比对） |
| 某张表的实体与列 | `gulimall-model/gulimall-<服务>-model/src/main/java/cn/gulimall/demo/model/po/`，列在 `po/table/XxxTableDef.java` |
| 两个类之间怎么转换、实际映射了哪些字段 | 源类上的 `@AutoMapper(target = …)`（见 §6）；生成的实现类在 `gulimall-model/gulimall-<服务>-model/target/generated-sources/annotations/`，构建后才有 |
| 某服务加载哪些 Nacos 配置 | `gulimall-modules/<服务>/src/main/resources/bootstrap.yml` |
| 网关路由 | `gulimall-modules/gulimall-gateway/src/main/resources/bootstrap.yml` |
| 前端请求封装 | `gulimall-ui/src/utils/request.ts` |
| 前端接口定义 / 页面 | `gulimall-ui/src/api/<模块>/<功能>/index.ts`、`gulimall-ui/src/views/<模块>/<功能>/index.vue` |

## 3. 运行拓扑与配置

- 每个服务在仓库里的配置只有 `bootstrap.yml`：应用名、Nacos 配置中心地址、共享配置列表。**端口、数据源、Redis、Sa-Token、MinIO 等都在 Nacos 上，不在仓库里。**
- Nacos：`127.0.0.1:8848`，命名空间 `e1dbb7ff-7bf8-4661-bf03-a8a58e2d0d21`，`DEFAULT_GROUP`，`file-extension: yml`。`@nacos.server@`、`@nacos.namespace@` 由 Maven 资源过滤替换，值定义在 `gulimall-modules/pom.xml` 的 `<properties>`；改了 pom 要重新构建资源（IDEA 里 Reload Maven + Rebuild）。
- 共享配置清单：
  - gateway：`default-config.yml`
  - admin：`default-config.yml`、`datasource.yml`、`redis.yml`、`default-sa-token-config.yml`、`minio.yml`
  - product：`default-config.yml`、`datasource.yml`、`redis.yml`、`default-sa-token-config.yml`
  - search：`default-config.yml`（ES 地址写在本地 `bootstrap.yml`：`http://localhost:9200`）
- 网关路由只有两条：`/admin/**` → `lb://gulimall-admin`，`/product/**` → `lb://gulimall-product`。跨域在 gateway 的 `CorsConfig` 里统一处理，服务模块里没有 CORS 配置。
- 服务内 Controller 路径**不带服务名前缀**（admin 里是 `/code`、`/login`、`/sys/menu/nav`）。`/admin` 前缀在哪剥掉，仓库里看不到（推断在 Nacos 的网关配置里）。
- 前端开发态：`npm run dev` 起在 80 端口，`/dev-api/**` 代理到 `http://localhost:8080` 并去掉 `/dev-api`。所以浏览器里的 `/dev-api/admin/code` 就是网关的 `/admin/code`。网关端口推断为 8080。
- 启动顺序：Nacos → MySQL / Redis → gateway、admin（product 按需）→ 前端。
- 启动类是 Scala 的 `object XxxApplication extends App`，在 IDEA 里直接运行。项目没有配置 `spring-boot-maven-plugin`，命令行启动方式未验证。
- 数据库：商品库 `gulimall_pms`，后台库 `gulimall_admin`（另有 `oms`、`sms`、`ums`、`wms` 尚无代码）。**建表语句在 `doc/mysql/*.sql`**（Navicat 导出，含结构和数据），查表结构直接看这里，不要猜。
- **查库用 MySQL 只读 MCP**（2026-12-12 起，取代此前自建的 JDBC 小工具，后者已移除）。用法与限制：
  - 按库分连接：`gulimall_admin`、`gulimall_pms`、`gulimall_oms`、`gulimall_sms`、`gulimall_ums`、`gulimall_wms`。查询时给 `database` 参数，或先用 `use_connection` 切换当前库。
  - 只允许 `SELECT` / `SHOW` / `DESCRIBE` / `EXPLAIN`，**不能访问 `information_schema` 等系统库**——要看有哪些表用 `list_tables`，看列定义用 `describe_table` 或 `SHOW COLUMNS`，不要查系统表。
  - 写库不走 MCP（它只读）：走测试，或让负责人操作。

## 4. 语言分工（硬约束）

| 类型 | 语言 | 位置 |
|---|---|---|
| 启动类、Config、Controller、Service（trait + impl）、Mapper | Scala | 服务模块 `src/main/java` |
| PO、TableDef、DTO、VO | Java + Lombok | model 模块 `src/main/java` |
| 对象转换关系 | Java：`@AutoMapper` 标在 model 模块的**源类**上，编译时生成转换器 | 服务模块里没有 `converter/` 包，调用在 Scala 的 ServiceImpl 里走 `MapstructUtils.convert()`（见 §6） |
| 异常类（`BusinessException`）、错误码枚举 | Java | common-core |
| 自动配置类、全局异常处理（advice） | Scala（`CoreAutoConfiguration` 是 Java） | common 模块的 `autoconfigure/`、`handler/` |
| 工具类、常量、枚举、AOP | Java（少数 Scala） | common-core |

- Scala 和 Java 都放在 `src/main/java`，没有 `src/main/scala`；两者混合编译，Scala 可以直接引用同模块的 Java 类（如 `SysLoginServiceImpl` 用 `LoginDto`）。
- **数据类用 Java**：Lombok 对 Scala 类不生效，所以需要 getter/setter 的 PO/DTO/VO 都是 Java Bean。
- **出入参和跨层数据一律用 Java 类型**：集合写 `java.util.List` / `java.util.Map`，不要把 Scala 的 `List`、`Option`、`Map`、`case class` 放进 `ResultVo` 或 Service 签名。现有代码 100% 如此。
- `ResultVo.ok(data)` 的参数类型是 `AnyRef`，基本类型要先装箱。

## 5. Scala 代码约定

**风格**

- 2 空格缩进，不写分号，类/trait 的大括号另起一行。
- 方法一律显式写返回类型（`def captcha(): ResultVo =`）；无返回值写 `: Unit =`。省略 `: Unit` 的过程语法已弃用，编译会告警。
- 依赖注入用构造器参数，不用 `@Autowired` / `@Resource`。
- 注解的数组参数写 `Array(...)`：`@GetMapping(Array("/nav"))`、`@RequestMapping(Array("/sys/menu"))`。映射不带路径时注解直接裸写：`@PostMapping`、`@PutMapping`。
- 删除接口的 id 列表用路径变量接：`@DeleteMapping(Array("/{catIds}"))` + `@PathVariable catIds: Array[Integer]`，Spring 把逗号分隔的值拆成数组（`DELETE /category/1,2,3`）；交给 Service 时写 `util.Arrays.asList(catIds: _*)`。用 `Array` 不用 `util.List`：数组的元素类型在 JVM 里实际存在，不依赖泛型签名。id 不是数字时 Spring 抛 `MethodArgumentTypeMismatchException`，被全局异常处理转成 `10002`（已验证，`CategoryControllerTests`）。逗号拆分官方文档没有明写，是负责人知情后选定的，见 §13。
- 新增、修改之外的状态变更类动作用 `PUT`（如上架 `PUT /spuInfo/{id}/up`），与 RuoYi 的 `changeStatus`、`resetPwd` 一致。
- 配置值写在构造器参数上：`class MinioConfig(@Value("${minio.endpoint}") endpoint: String, ...)`。
- Service 接口是 `trait XxxService`（没有 `I` 前缀）；实现类 `XxxServiceImpl` 放 `service/impl`。
- Mapper 是 `@Mapper trait XxxMapper extends BaseMapper[Xxx]`，自定义查询直接写在 trait 里。新增 Mapper 一律加 `@Mapper`（现有 `PmsBrandMapper` 漏写）。
- 日志：继承 `ServiceImpl` 用 `log`，或自己 `LoggerFactory.getLogger(classOf[X])`。
- 判空用 `java.util.Objects.isNull / nonNull / equals` 和 hutool 的 `CollUtil.isEmpty / isNotEmpty`。
- 引用 Java 类型：`import java.util` 后写 `util.List[...]`；需要 `Integer` 时 `import java.{lang, util}` 后写 `lang.Integer`（避开 Scala 的 `Int`）。
- 可以直接用 Java Stream，lambda 要标参数类型：`.map((x: SysMenuVo) => x.getParentId)`。
- 对象转换统一调 `MapstructUtils.convert(...)`：单个对象写 `MapstructUtils.convert(dto, classOf[PmsCategory])`，列表写 `MapstructUtils.convert(list, classOf[PmsCategoryVo])`，两个重载在 Scala 里都能直接解析（已验证，2026-12-13）。详见 §6。
- 业务条件不满足时抛 `throw new BusinessException("中文提示")`，不要用 `RuntimeException`（会被全局异常处理当成未知异常，提示到不了前端）。详见 §8。
- 注释里不要出现字面量 `/**`（如路径通配符）：Scala 的块注释可以嵌套，写上去会把注释撑开，报 `unclosed comment`（2026-12-13 把 `/probe/**` 写进注释又踩过一次）。

**模板**

```scala
@RestController
@RequestMapping(Array("/category"))
class CategoryController(pmsCategoryService: PmsCategoryService) {

  @GetMapping(Array("/list/tree"))
  def listWithTree(): ResultVo = {
    ResultVo.ok(pmsCategoryService.listWithTree())
  }

  @PostMapping
  def insert(@RequestBody pmsCategoryDto: PmsCategoryDto): ResultVo = {
    pmsCategoryService.insert(pmsCategoryDto)
    ResultVo.ok()
  }

  @PutMapping
  def update(@RequestBody pmsCategoryDto: PmsCategoryDto): ResultVo = {
    pmsCategoryService.update(pmsCategoryDto)
    ResultVo.ok()
  }

  @DeleteMapping(Array("/{catIds}"))
  def delete(@PathVariable catIds: Array[Integer]): ResultVo = {
    pmsCategoryService.delete(util.Arrays.asList(catIds: _*))
    ResultVo.ok()
  }
}
```

```scala
@Service
class PmsCategoryServiceImpl(pmsCategoryMapper: PmsCategoryMapper) extends ServiceImpl with PmsCategoryService {

  override def listWithTree(): util.List[PmsCategoryVo] = {
    val categoryList = pmsCategoryMapper.selectAll()

    val categoryMap: util.Map[lang.Integer, util.List[PmsCategoryVo]] =
      MapstructUtils.convert(categoryList, classOf[PmsCategoryVo]).stream()
        .collect(Collectors.groupingBy((x: PmsCategoryVo) => x.getParentCid))

    val rootCategory = categoryMap.get(0)
    fillChildren(rootCategory, categoryMap)
    rootCategory
  }
}
```

```scala
@Mapper
trait PmsCategoryMapper extends BaseMapper[PmsCategory] {

  def listByParentCid(parentCids: util.List[Integer]): util.List[PmsCategory] = {
    val query = QueryWrapper.create()
      .select()
      .where(PmsCategoryTableDef.PMS_CATEGORY.PARENT_CID.in(parentCids, CollUtil.isNotEmpty(parentCids)))
    selectListByQuery(query)
  }
}
```

```scala
@Configuration
class KaptchaConfig {

  @Bean
  def kaptchaProducer(): DefaultKaptcha = {
    ...
  }
}
```

## 6. Java 数据类与对象转换约定

- **PO / TableDef 是生成物**（见 §12），不要手写字段；字段名是表列名的驼峰形式，表里的历史拼写保持原样（现有 `catelogId` 和 `catalogId` 两种）。PO 上除了生成内容，只多一个类级的 `@AutoMapper`（见下）。
- PO 固定写法：`@Data @Builder @NoArgsConstructor @AllArgsConstructor` + `@Table("表名")` + `implements Serializable` + `@Serial serialVersionUID = 1L`；自增主键 `@Id(keyType = KeyType.Auto)`；字段用包装类型（`Integer`、`Long`、`BigDecimal`、`Boolean`、`LocalDateTime`）；每个字段带中文 javadoc。
- 命名：类名是表名驼峰（`pms_category` → `PmsCategory`），TableDef 是 `XxxTableDef`，放 `po/table/`；入参 `XxxDto` 放 `dto/`，出参 `XxxVo` 放 `vo/`，都是 `@Data` 平铺字段。校验注解用 `jakarta.validation.constraints.*`。
- **对象转换用 mapstruct-plus**（2026-12-13 阶段 4 迁完存量，决策见 §13）：
  - 写法：在**源类**上标 `@AutoMapper(target = 目标类.class, reverseConvertGenerate = false)`，同名字段自动映射；方向是 Dto → PO、PO → Vo。`reverseConvertGenerate = false` 表示不生成反方向的转换器（默认会生成）。
  - 调用：Scala 的 ServiceImpl 里写 `MapstructUtils.convert(源, classOf[目标])`，见 §5。
  - 生成物：`源类To目标类Mapper` 接口和实现类，放在**源类同包**，在 model 模块的 `target/generated-sources/annotations/` 下。注册靠编译期写出的清单 `META-INF/mapstruct-plus/module-mappers`，**不依赖应用的包扫描**（1.5.3 起，已验证）。
  - **不再手写原生 MapStruct 的 `@Mapper` 接口**：`MenuConverter`、`CategoryConverter` 已删除，`BeanUtils.copyProperties` 的两处用法也已替换。
- **只存在于目标类的字段不赋值，也不用标忽略**（Vo 的 `children`、`parentName`，PO 的 `del`、`catLevel`）：mapstruct-plus 的 `@AutoMapping(ignore = true)`，官方文档只给了标在源类字段上的用法，目标类独有的字段没有地方可标，靠它的默认策略 `unmappedTargetPolicy = IGNORE` 跳过。原生 MapStruct 对这类字段默认告警，mapstruct-plus 不告警。**后果：给 Vo 加了字段而源类没有同名字段时，没有任何编译期提醒**，字段会是 null，要核对就去看生成的实现类（已验证，2026-12-13）。
- 源类有、目标类没有的字段（如 PO 转 Vo 时的 `del`）同样被跳过。
- 生成物用 `new` + setter 赋值，不用 Lombok 的 builder（mapstruct-plus 默认 `disableBuilder = true`）。
- 转换之外的辅助逻辑写成 ServiceImpl 的私有方法，不放进转换器：`SysLoginServiceImpl.fillChildrenMenu`、`PmsCategoryServiceImpl.fillChildren`。
- **依赖与版本**：`gulimall-model/pom.xml` 和 common-core 都依赖 `mapstruct-plus-spring-boot-starter`；注解处理器 `mapstruct-plus-processor` 配在根 pom 的 `annotationProcessorPaths`。**不要在 pom 里单独声明 `org.mapstruct:*`**（官方安装页：已内嵌 MapStruct，再引入会有版本差异），MapStruct 的版本跟 mapstruct-plus 走，现在是 1.6.3。

## 7. MyBatis-Flex 约定

- 查询用 `QueryWrapper.create()` 加生成的 `XxxTableDef.TABLE.COLUMN`。仓库里没有 mapper XML，不要新增。
- 条件带开关参数：`.where(COL.in(list, CollUtil.isNotEmpty(list)))`。
- 常用方法：`selectListByQuery`、`selectOneByQuery`、`selectOneById`、`selectAll`、`selectObjectListByQueryAs(query, classOf[Long])`、`insert`、`update`、`deleteBatchByIds`。
- 逻辑删除：`pms_` 表有 `del` 字段。全局逻辑删除列 `del` 由 `common-mybatis` 的 `MybatisFlexAutoConfiguration` 配置（通过官方 `MyBatisFlexCustomizer`），**已生效并有测试验证**（`gulimall-product` 的 `LogicDeleteTests`）：`deleteBatchByIds` 执行的是 `UPDATE ... SET del = 1`，常规查询自动附加 `del = 0`。实体类无需标 `@Column(isLogicDelete = true)`。插入时逻辑删除列不用显式赋值：实体里是 null，框架会自动填正常值（已验证：SQL 参数日志里 `del` 是 `false`）。其他列没有这个待遇，见 §12 的插入说明。
- 要查已删除的行或做物理删除，不能用 Mapper（它自带逻辑删除）：用 `JdbcTemplate` 原生 SQL，或文档公开的 `LogicDeleteManager.execWithoutLogicDelete()`。
- 分页还没做（`PageVo` 是空壳）。

## 8. 返回体、异常、URL、认证

- Controller 方法一律返回 `cn.gulimall.core.domain.ResultVo`，结构 `{code, msg, data}`。
- 错误码在 `ResultErrorEnum`（Java 枚举，实现 Scala trait `IResultError`）。common-core 里另有一套 RuoYi 的 `HttpStatus`（`200`、`401`、`500`、`601`），两者不是一回事。用法：`ResultVo.ok()`、`ResultVo.ok(data)`、`ResultVo.error("提示")`、`ResultVo.error(ResultErrorEnum.X)`、`ResultVo.error(错误码, msg)`、`ResultVo.error(错误码, msg, data)`。

| 码 | 常量 | 含义 | 前端行为 |
|---|---|---|---|
| `0` | `OK` | 成功 | 正常返回 |
| `10000` | `ERROR` | 通用错误：未指定码的业务提示，也是未知异常的兜底 | 红色提示 `msg` |
| `10001` | `PARAM_INVALID` | 参数校验失败，`data` 带逐字段明细 | 红色提示 `msg` |
| `10002` | `BAD_REQUEST` | 请求格式错误：请求体无法解析、缺参、参数类型不匹配 | 红色提示 `msg` |
| `20000` | `UNAUTHORIZED` | 未登录 | 弹「重新登录」 |
| `20001` | `FORBIDDEN` | 无权限 | 红色提示 `msg` |
| `11000–11999` 至 `17000–17999` | （未建） | 预留给 admin、product、search、coupon、member、order、ware | 红色提示 `msg` |

- 前端只需要三条规则：`0` 成功、`20000` 重新登录、其余一律提示 `msg`（§13 已拍板，前端侧在阶段 5 适配）。
- 细分码**按需**建：只有需要被程序（前端或其他服务）识别的错误才建；一次性业务提示用 `BusinessException("提示")` 走 `10000`。预留号段里出现第一个需要的码时，再定按模块的枚举放在哪。
- **全局异常处理**由 common-web 自动装配（2026-12-12 起；admin 的 `ExceptionConfig` 已删除）。**HTTP 状态一律 200，语义全在 `code` 里**（§13 已拍板）——连地址不存在、请求方法不支持也返回 200。

| 异常 | code | msg | 日志 |
|---|---|---|---|
| `BusinessException` | 异常自带，默认 `10000` | 异常自带 | WARN，不打堆栈 |
| 校验失败：`MethodArgumentNotValidException`、`BindException`、`HandlerMethodValidationException`、`ConstraintViolationException` | `10001` | 各字段提示拼接（`字段名 + 提示`，「；」分隔） | INFO |
| 请求格式：`HttpMessageNotReadableException`、缺参、参数类型不匹配 | `10002` | 固定文案（缺参的带参数名） | WARN |
| `NotLoginException` | `20000` | 按场景：没带 token、已过期、被顶下线、被踢下线等 | INFO |
| 其他 `SaTokenException`（无权限、缺角色、封禁） | `20001` | 固定文案 | WARN |
| 其余 Spring MVC 框架异常（方法不支持、`Content-Type` 不支持、地址不存在、上传超限等） | `10000` | 固定文案，不回传内部细节 | WARN |
| 其他一切 `Exception` | `10000` | 固定「系统异常，请稍后重试」 | ERROR 加堆栈 |

- 业务条件不满足时 `throw new BusinessException("用户看得懂的提示")`；需要被程序识别时用 `throw new BusinessException(错误码)` 或 `new BusinessException(错误码, 占位参数...)`（错误码信息里的 `{}` 会被替换）。**不要再用 `RuntimeException`**：它会被当成未知异常，前端只拿到「系统异常，请稍后重试」，原始提示只进日志。程序缺陷、基础设施故障直接抛原始异常。
- 参数校验：在 `@RequestBody` 参数上加 `@Validated`，DTO 字段用 `jakarta.validation.constraints.*`（目前只有 `POST /login` 开了）。校验失败返回 `code = 10001`，`data` 是逐字段明细 `[{field, message}]`。直接标在参数上的约束（如 `@RequestParam @Min(1) id`）同样走 `10001`，`field` 是参数名。默认提示文案随请求语言变化，前端不要拿它做判断。`AddGroup`、`EditGroup`、`QueryGroup` 分组已定义但未使用。
- 多个 advice 之间**先匹配到的生效**：`SaTokenExceptionHandler` 的顺序是 `HIGHEST_PRECEDENCE`，`GlobalExceptionHandler` 是 `HIGHEST_PRECEDENCE + 1`。服务要补充自己的处理时**不要另起 advice**（会被兜底的 `Exception` 处理抢先），而是继承 `GlobalExceptionHandler` 加方法并注册为 Bean，自动配置会让位（已验证：`gulimall-product` 的 `GlobalExceptionHandlerOverrideTests`）。`SaTokenExceptionHandler` 的写法相同，但没有单独测试。
- URL 风格是 RuoYi 的 RESTful（2026-12-13 阶段 3 起全部迁完）：查询 `GET`；新增 `POST` + `@RequestBody`；修改 `PUT` + `@RequestBody`；删除 `DELETE`，id 列表放路径变量、逗号分隔（`DELETE /category/{catIds}`，写法见 §5）；新增、修改之外的状态变更类动作用 `PUT`。类级 `@RequestMapping`：admin 用 `/sys/xxx`，product 用资源名（`/category`、`/spuInfo`、`/product`）。
- 登录、验证码和查询类接口的路径（`/code`、`/login`、`/logout`、`/sys/user/info`、`/sys/menu/nav`、`/category/list/tree`）阶段 3 没有动，留给阶段 5 和网关前缀、响应结构一起定。
- 认证用 Sa-Token。admin 的 `SaTokenConfig` 对 `/**` 做 `StpUtil.checkLogin()`，放行 `/login`、`/code` 和所有 `OPTIONS` 请求——**新增免登录接口要加进 `excludePathPatterns`**。取当前用户：`StpUtil.getLoginIdAsLong`。product 引入了 Sa-Token 依赖但没有配置拦截。未登录时拦截器抛出的 `NotLoginException` 由全局异常处理转成 `{code:20000}`（已验证）。
- 登录 `POST /login`：密码比对的是明文的 sha256 hex（`DigestUtils.sha256Hex`）。

**接口清单**（路径不含服务自己的 `context-path`。各服务的 `ApiInventoryTests` 从 Spring 的映射注册表读出实际注册的接口与本表比对，改动接口时两处一起改，否则测试变红）

| 服务 | 方法 | 路径 | 说明 |
|---|---|---|---|
| admin | GET | `/code` | 验证码 |
| admin | POST | `/login` | 登录 |
| admin | POST | `/logout` | 登出（还没有真正登出，见 §11） |
| admin | GET | `/sys/user/info` | 当前用户信息 |
| admin | GET | `/sys/menu/nav` | 当前用户的菜单导航和权限 |
| product | GET | `/category/list/tree` | 分类树 |
| product | POST | `/category` | 新增分类 |
| product | PUT | `/category` | 修改分类 |
| product | DELETE | `/category/{catIds}` | 批量删除分类，逗号分隔 |
| product | PUT | `/spuInfo/{id}/up` | 商品上架（空壳，没接 service） |

`ProductController` 是空的，没有接口。

## 9. 前端 gulimall-ui

- RuoYi-Vue-Plus plus-ui 脚手架：Vue 3.5 + TypeScript + Vite 6 + Element Plus 2.9 + Pinia 3 + vxe-table 4 + UnoCSS。导入后只改过一处（提交 `e700f7b`）：`src/api/login.ts` 的 `getCodeImg` 指向 `/admin/code`。
- 目录：`src/api/<模块>/<功能>/{index.ts,types.ts}`、`src/views/<模块>/<功能>/index.vue`、`src/store/modules/*.ts`、`src/components/*`、`src/layout/*`。
- **写法（RuoYi 风格）**
  - API：`listXxx(query)` GET + params、`getXxx(id)`、`addXxx(data)` POST、`updateXxx(data)` PUT、`delXxx(ids)` DELETE，返回 `AxiosPromise<T>`；类型分 `XxxVO` / `XxxForm` / `XxxQuery`。
  - 页面：`<script setup name="Xxx" lang="ts">`；vue、vue-router、pinia、`ElMessage` 等全局自动导入，不用手写 import；常用 `proxy?.$modal.msgSuccess / confirm`、`proxy?.handleTree`、`v-hasPermi="['system:user:add']"`、`<right-toolbar>`、`<pagination>`；全局类型 `PageQuery`、`PageData<T, D>`、`DialogOption`、`BaseEntity`。
  - 参考页：树表 `src/views/demo/tree/index.vue`，分页 CRUD `src/views/system/user/index.vue`。
  - 路由：业务菜单路由由后端 `GET /system/menu/getRouters` 返回，`component` 字符串对应 `src/views/` 下的路径，特殊值 `Layout` / `ParentView` / `InnerLink`。
  - 格式：Prettier（每行 150、单引号、分号、2 空格、无尾逗号），ESLint 把格式违规当 error。改完跑 `npm run lint:eslint:fix`。
- **请求层契约（`src/utils/request.ts`）**
  - baseURL 是 `VITE_APP_BASE_API`（开发态 `/dev-api`）；请求头 `Authorization: Bearer <token>` 和 `clientid`。
  - 成功判定是 `code === 200`；`401` 弹重新登录，`500` 红色报错，`601` 警告，其他非 200 走通知。列表读 `res.rows` / `res.total`，详情读 `res.data`。
  - `VITE_APP_ENCRYPT=true` 时，带 `headers.isEncrypt: 'true'` 的请求（登录、改密）会对请求体做 AES 加密。
  - 错误响应：后端 HTTP 状态一律 200，语义在 `code` 里（见 §8）。前端现状是按 `401` / `500` / `601` 分支，阶段 5 要改成「`0` 成功、`20000` 重新登录、其余提示 `msg`」。
- 命令：`npm run dev`、`npm run build:prod`、`npm run lint:eslint`、`npm run lint:eslint:fix`、`npm run prettier`。Node ≥ 18.18（本机 v18.20.8），依赖已安装。`src/types/auto-imports.d.ts`、`components.d.ts` 和 `package-lock.json` 都不入库，前两个要跑过一次 dev 才会生成。

## 10. common-core 可复用清单

| 类 | 用途 |
|---|---|
| `domain.ResultVo` | 统一返回体 |
| `domain.IResultError`、`domain.ResultErrorEnum` | 错误码（码表见 §8） |
| `exception.BusinessException` | 业务异常，`code` 默认 `10000`；构造方式 `(提示)`、`(错误码)`、`(错误码, 占位参数...)` |
| `domain.PageVo` | 分页（空壳） |
| `service.IService`、`service.impl.ServiceImpl` | 空基类，`ServiceImpl` 只提供 `protected Logger log` |
| `aop.annotation.MethodLog` + `MethodLogAspect` | 打印方法入参、返回值、耗时 |
| `aop.annotation.MethodRetry` + `MethodRetryAspect` | 失败重试 |
| `aop.annotation.MethodKeepOnce` + `AbstractMethodKeepOnceAspect` | 方法级防并发锁，需继承并实现 `getLock` |
| `utils.StringUtils` | 字符串，继承 hutool `StrUtil` |
| `utils.StreamUtils` | 集合转 Map、分组、join |
| `utils.ServletUtils` | 请求、响应、客户端 IP |
| `utils.SpringUtils` | 静态取 Bean |
| `utils.ObjectUtils`、`NetUtils`、`MessageUtils`、`ValidatorUtils` | 见名知意 |
| `utils.MapstructUtils` | 对象转换入口：`convert(对象, classOf[目标])`、`convert(列表, classOf[目标])`，见 §6 |
| `utils.regex.RegexUtils`、`RegexValidator`、`factory.RegexPatternPoolFactory` | 正则 |
| `constant.*` | `CacheConstants`、`CacheNames`、`Constants`、`GlobalConstants`、`HttpStatus`、`RegexConstants`、`SystemConstants`、`TenantConstants` |
| `enums.LoginType`、`UserStatus` | 枚举 |
| `validate.AddGroup`、`EditGroup`、`QueryGroup` | 校验分组 |
| `factory.YmlPropertySourceFactory` | yml 配置源 |

带 `@Component` / `@Configuration` 的那几个（两个切面、`SpringUtils`）已改为由 `CoreAutoConfiguration` 用 `@Import` 导入（2026-12-12），不再标 `@Component`，见 §2「公共模块一律走自动装配」。

common-web 里可复用的：

| 类 | 用途 |
|---|---|
| `handler.GlobalExceptionHandler` | 全局异常处理（业务异常、校验、框架异常、兜底），见 §8；服务侧扩展的基类 |
| `handler.SaTokenExceptionHandler` | Sa-Token 鉴权异常处理：未登录 `20000`，其余 `20001` |
| `autoconfigure.WebAutoConfiguration` 等 | 三个自动配置类，各管一个关注点 |

## 11. 已知坑与未完成项

**（已修复 2026-12-12）公共组件曾不在扫描范围内。** 起因：2025 年底包结构重构把配置类移出了启动类的包，但没补装配，导致 `@MethodLog`、`@MethodRetry` 不生效、Jackson 没注册 Scala 模块、**逻辑删除一直没生效（分类删除实际是物理删除）**。现已全部改为自动装配并有测试覆盖。教训：**移动 `@Configuration` / `@Component` 类的包之后，一定要验证它仍是 Bean**；启动类保持不带 `scanBasePackages`，公共 Bean 只通过自动装配进入容器。

**前后端契约对不上**（前端是原版 RuoYi，后端是自研）：

| 环节 | 前端（现状） | 后端（现状） |
|---|---|---|
| 成功码 | `200` | `0` |
| 错误响应 | 按 `code` 分支：`401` 重新登录、`500` 报错、`601` 警告 | HTTP 一律 200，`code` 为 `0` / `10000` / `10001` / `10002` / `20000` / `20001`（见 §8） |
| 验证码 | `GET /admin/code` → `captchaEnabled`、`uuid`、`img` | `GET /code` → `enable`、`uuid`、`img` |
| 登录 | `POST /auth/login`，字段 `username` + `clientId` + `grantType`，请求体加密，取 `data.access_token` | `POST /login`，字段 `mobile` + `password` + `captcha` + `uuid`，返回 `SaTokenInfo` |
| 用户信息 | `GET /system/user/getInfo` → `data.{user, roles, permissions}` | `GET /sys/user/info` → `SysUser` |
| 菜单路由 | `GET /system/menu/getRouters` → RuoYi 路由结构 | `GET /sys/menu/nav` → `data.{menuList, permissions}` |
| 登出 | `POST /auth/logout` | `POST /logout` |
| 列表分页 | `rows` + `total`，参数 `pageNum` / `pageSize` | 无分页 |
| 网关前缀 | `/auth`、`/system`、`/monitor`、`/tool`、`/resource`、`/workflow`、`/demo` | 只路由 `/admin/**`、`/product/**` |

- 前端 200 多处接口调用里，只有 `/admin/code` 和后端对得上。后端成功码 `0` 恰好会被前端当成功（`res.data.code || 200`），但 `20000` 不会触发重新登录。
- 登录页一加载就调 `GET /auth/tenant/list`，布局一加载就连 `/resource/sse`，后端都没有。

**未完成或有隐患**

- `PmsSpuInfoServiceImpl.up` 只组装了一半（TODO）；`SpuInfoController.up` 没调 service；`ProductController`、`ElasticSearchConfig` 是空的。
- **新增分类有两种情形写不进库**（既存缺陷，2026-12-13 已验证，未修）：不带 `parentCid`（即新增顶级分类）时报 `Column 'parent_cid' cannot be null`；省略 `sort` 等可选字段时报 `Column 'sort' cannot be null`。前端只看到「系统异常，请稍后重试」。带全字段的子分类可以正常新增。原因是 `PmsCategoryServiceImpl.insert` 用 `insert(entity)`，null 字段显式写库，而 service 逻辑和表的默认值都是按「null 走数据库默认值」设计的。已定留到阶段 7 修（2026-12-13），建议的修法是换成 `insertSelective`（PLAN.md 阶段 7）。
- 验证码只生成入库，登录时没校验；`SysLoginController.logout` 没有真正登出。
- `getUserMenuList` 忽略 `userId` 返回全部菜单，权限也没按角色过滤（代码注释写着"开发测试"）。
- `GET /sys/user/info` 直接返回 `SysUser`，带 `password`、`salt` 字段。
- `gulimall-ui` 的 `src/api/system/*`、`monitor`、`tool`、`workflow` 都指向后端不存在的接口。
- **后台库里只有一个用户、没有角色**（2026-12-12 阶段 2 期间查库；同日更早的记录是 0 行，期间数据有变化）：`sys_user` 1 行（`admin`，手机号 `13612345678`），`sys_role`、`sys_role_menu`、`sys_user_role` 仍是 0 行，`sys_menu` 31 行。做权限相关的功能前要先造角色及关联数据。admin 的 `GlobalExceptionHandlerTests` 里「密码错误」用例依赖这个种子用户，删掉它该用例会失败。库里还有 `QRTZ_*`、`schedule_job`、`sys_oss`、`sys_config`、`sys_log` 等 renren 脚手架带来的表，项目代码里没有对应实体。
- `MethodRetryAspect`、`AbstractMethodKeepOnceAspect` 抛的仍是 `RuntimeException`：重试耗尽后前端拿到的是「系统异常」而不是原因，防重复提交的提示也到不了前端。目前没有业务代码用这两个注解，留到阶段 7 / 9 处理。
- 网关层错误没有统一：下游服务不可用时网关返回的是 Spring 默认的错误 JSON，不是 `{code, msg}`（推断，未实测）。
- search 模块不依赖 common-web，没有全局异常处理。
- 类路径里没有 Sa-Token 时 `SaTokenExceptionAutoConfiguration` 不加载：按 Spring Boot 文档的写法，但**没有实测**——现有模块里没有「依赖 common-web 却没有 Sa-Token」的组合。
- 未登录的几种场景里，只有「没带 token」做过接口级验证；已过期、被顶下线、被踢下线等提示是查表得出，没有逐个验证。
- **Java 源码被编两遍，增量构建时第二遍不跑**（既存问题，2026-12-13 阶段 4 查清，未修，待负责人决定怎么改）：根 pom 把 `scala-maven-plugin` 的 `compile` 绑在 `process-resources` 阶段，它先把模块里的 Java 源码用 javac 编一遍；随后的 `maven-compiler-plugin` 在 clean 构建里把这些 Java 源码再编一遍。**只有第二遍走根 pom 配置的 `annotationProcessorPaths`**（lombok、`mapstruct-plus-processor` 等）；第一遍按类路径发现处理器，跑的是 lombok 和 `mybatis-flex-processor`。增量构建时第一遍已经把 class 编出来，`maven-compiler-plugin` 报 `Nothing to compile` 就跳过了——**新增或修改 `@AutoMapper` 后直接 `compile`，转换器不会重新生成**，要到运行时才报 `cannot find converter`（已验证）。`clean compile` 即恢复正常。
- `FilerException: Attempt to recreate a file ... TableDef`（既存问题，不影响构建）：出在 `gulimall-admin-model`、`gulimall-product-model`，来自上面说的第一遍 javac——按类路径发现的 `mybatis-flex-processor` 想给 `@Table` 实体再生成一份 TableDef，而 `po/table/` 下已有一份。待处理。
- mapstruct-plus 在 IDEA 里的表现没有验证过（2026-12-13 只用 Maven 命令行验证）：改了 pom 或加了 `@AutoMapper` 之后要 Reload Maven + Rebuild；它的官方 FAQ 记了一个现象「本地修改类后启动报错，`mvn clean compile` 后恢复」，原因是 IDEA 部分编译，遇到了先 clean。
- 运行配置在 Nacos 各服务的 `gulimall-<服务>.yml` 里（2026-12-11 已读到）：admin 端口 8090、context-path `/admin`；product 8100、`/product`；search 8110、`/search`。**服务名前缀是靠服务的 `server.servlet.context-path` 承接的**，网关不做 StripPrefix；后台库名 `gulimall_admin`。Sa-Token 的 token 名是 `satoken`、未配置 Bearer 前缀——与前端发 `Authorization: Bearer` 不一致，属于 §11 的契约差异。网关端口与路由的额外配置仍未读到（`gulimall-gateway.yml` 不存在，只有共享的 `default-config.yml`）。

## 12. 常用操作

**构建（本机环境，已验证）**

```bash
# mvn 不在 PATH 上。Maven 3.8.8；settings 在 ~/Applications/develop/maven/conf/settings.xml，本地仓库 ~/Documents/mavenlib
MVN=/Users/zhanghaofei/Applications/develop/maven/bin/mvn
$MVN -o -B -DskipTests compile                                         # 全量，约 30 秒
$MVN -o -B -DskipTests -pl gulimall-modules/gulimall-admin -am compile # 单个服务及其上游模块
```

- `-o` 是离线。本地仓库没有的插件离线会失败（例如 `dependency:build-classpath`）。
- **要下载新依赖时去掉 `-o`**（可再加 `-nsu`，避免顺带检查快照更新）。镜像是阿里云 `maven.aliyun.com/repository/public`，配在 Maven 安装目录的 `conf/settings.xml`。改完版本号跑一次不带 `-o` 的 `compile`，拉下来之后恢复离线（2026-12-13 升 mapstruct-plus 1.5.3 时已验证）。
- **改了 `@AutoMapper` 之后要用 `clean` 构建验证**：增量构建不重新跑注解处理器，转换器还是旧的（原因见 §11「Java 源码被编两遍」）。命令里加 `clean` 即可，全量 `clean compile` 约 25 秒。
- 当前 HEAD 全量编译通过：21 个模块，0 错误（已验证）。
- 跑测试见上面的「运行测试」；注意默认的 `mvn install` / `package` 会经过 test 阶段，不想跑测试时加 `-DskipTests`。

**新表生成实体**（已定改自研模板生成器，见 §13 与 PLAN.md 阶段 8；落地前按以下过渡做法）

1. 过渡期 PO/TableDef 仍可用 flex-codegen 生成：改 `gulimall-test/flex-codegen/src/main/java/cn/gulimall/gen/Codegen.scala` 的 `setGenerateTable("表名")` 与 JDBC 连接，运行 main，产物从 `gulimall-test/flex-codegen/src/main/java/cn/gulimall/gen/model/` 移到 `gulimall-model/gulimall-<服务>-model/src/main/java/cn/gulimall/demo/model/po/`，包名改成 `cn.gulimall.demo.model.po`（TableDef 是 `.po.table`）。
2. Mapper、Service、Controller、DTO/VO 按 §5/§12 手写。
3. 模板生成器落地后，本节整体替换为生成器用法。

**新增后端功能**

1. model 模块：`dto/XxxDto.java`、`vo/XxxVo.java`；在源类上标 `@AutoMapper`（Dto → PO、PO → Vo，见 §6），用 `clean compile` 确认转换器已生成。
2. 服务模块：`mapper/XxxMapper.scala`（加 `@Mapper`）→ `service/XxxService.scala` + `service/impl/XxxServiceImpl.scala`（转换调 `MapstructUtils.convert`）→ `controller/XxxController.scala`（RESTful 风格，见 §8），并在该服务的 `ApiInventoryTests` 和 §8 的接口清单里登记新接口。
3. 业务条件不满足时抛 `BusinessException`；入参需要校验时 DTO 字段加约束注解，并在 `@RequestBody` 参数上加 `@Validated`（见 §8）。
4. 免登录接口加进 `SaTokenConfig` 的 `excludePathPatterns`。
5. 用上面的命令编译验证。

**新增微服务模块**

1. 在 `gulimall-modules/pom.xml` 注册 `<module>`，新建 `pom.xml`（parent 是 `gulimall-modules`，依赖照抄 `gulimall-product/pom.xml`）。
2. 启动类照抄 `ProductApplication.scala`，`bootstrap.yml` 照抄 product 的，改应用名和共享配置列表。
3. 在 gateway 的 `bootstrap.yml` 加路由。
4. 在 Nacos 上补该服务的配置（仓库外）。
5. 需要数据类时，在 `gulimall-model/pom.xml` 注册并新建 `gulimall-<服务名>-model`。

**新增前端页面**

1. `src/api/<模块>/<功能>/index.ts` + `types.ts`。
2. `src/views/<模块>/<功能>/index.vue`，按 §9 的参考页写。
3. 菜单靠后端返回的 `sys_menu` 数据，按钮权限串格式是 `模块:功能:动作`。
4. `npm run lint:eslint:fix`。

**测试规范（企业级标准，2026-12-12 首个测试跑通后确立）**

- 语言：测试类用 Scala 写，放 `src/test/java`，包名与被测对象一致（如 `gulimall-modules/gulimall-admin/src/test/java/cn/gulimall/admin/AdminApplicationTests.scala`）。混编下 Scala 测试类可正常编译和执行（已验证）。
- 命名：测试类 = 被测对象 + `Tests`；方法用动作性小驼峰，每个用例配 `@DisplayName` 中文描述。
- 断言统一 AssertJ 的 `assertThat`（`spring-boot-starter-test` 自带），不用 JUnit 裸 `assertEquals` / `assertTrue`。
- 集成测试用 `@SpringBootTest`。
- **数据库测试按目的选清理方式**（2026-12-12 纠正，原规则"一律加 @Transactional"是错的）：
  - 验证"写入是否正确"（插入后字段对不对、约束是否触发）→ 加 `@Transactional`，靠回滚清理。
  - 验证"提交后的最终状态"（删除、状态变更、事务边界）→ **不能加 `@Transactional`**，改用自造自清：测试自己插入数据，`@AfterEach` 里用**原生 SQL** 物理删除。原因：回滚会让测试永远看不到最终结果；且 `@Transactional` 下 `JdbcTemplate` 与 MyBatis 不在同一事务连接，会读到库的已提交状态而查不到测试数据。参考 `gulimall-product` 的 `LogicDeleteTests`。
  - 用 Mapper 清不掉 `del = 1` 的行（Mapper 删除本身就是逻辑删除），清理必须用原生 SQL。
  - 测试数据名称带固定前缀，清理时按前缀兜底，即使 id 没记录到也能清掉。
  - MyBatis-Flex 插入时会把值为 null 的字段显式写成 NULL，**不使用数据库默认值**，表中非空列必须全部显式赋值。唯一的例外是逻辑删除列（见 §7）。
- 用例之间不依赖执行顺序；一个测试类只验证一个模块或一个主题。
- 先写最小测试再实现（"拿一个测试通过再改其他的"纪律的载体）。
- 每个服务模块保留一个 `<服务>ApplicationTests` 作为启动基线测试。
- **接口层测试用 MockMvc**：`@SpringBootTest` + `@AutoConfigureMockMvc`，构造器注入 `MockMvc`。请求会经过完整的 DispatcherServlet、拦截器、`@ControllerAdvice` 和 JSON 序列化，只是不起真实端口。参考 `GlobalExceptionHandlerTests`。它测不到容器的错误页派发（`/error`）。
- **断言 JSON 响应体用 `objectMapper.readTree(content)` 得到 `JsonNode`**，不要 `readValue` 成 `java.util.Map` 再强转里面的集合：项目的 ObjectMapper 注册了 Scala 模块，不指定类型的数组会被反序列化成 Scala 的 `List`。
- **只给某个测试类加测试 Bean** 时，用顶层类标 `@TestConfiguration`，再在该测试类上 `@Import`。它不参与组件扫描，不影响其他测试的容器。参考 `GlobalExceptionHandlerOverrideTests`。
- **校验类用例只断言字段名，不断言提示文案**：默认文案随请求语言变化（MockMvc 的默认请求是英文，直接调处理方法是运行环境的语言）。
- **写库类接口的用例要核对数据库的最终状态**，不能只看响应的 `code`。参考 `CategoryControllerTests`：新增后读列值，删除后确认行还在且 `del = 1`，「旧地址已下线」的用例还要确认没有产生副作用。
- **替换实现方式时先补基线用例**（迁移 Converter、换写法等）：先对接口的现有输出写用例，期望值直接取库、与底层实现无关，在旧实现下跑绿，再替换实现，用例应仍然全绿。没有这类用例时「迁移前后结果一致」无从验证。参考 `CategoryControllerTests` 的分类树用例、admin 的 `SysMenuControllerTests`（阶段 4）。
- **需要登录的接口用例**：经 Mapper 造一个用户 → 走真实的 `POST /login` 拿 token（名字和值取响应里的 `tokenName`、`tokenValue`）→ 带这个请求头访问 → 结束时 `StpUtil.logout(userId)` 注销会话，再物理删除用户。参考 `SysMenuControllerTests`。登录目前不校验验证码，随便填。
- **Scala 调 AssertJ，对 `Boolean`、`String` 的断言不要接 `.as(…)`**：`assertThat(值).as("…").isTrue`、`assertThat(值).as("…").isEqualTo(…)` 报 `value isTrue / isEqualTo is not a member of ?0`，先用 `val` 接住再断言也一样（2026-12-13 写 `SysMenuControllerTests` 时实测）。写成 `assertThat(值).isTrue`，说明文字放注释或 `@DisplayName`。对 `Int` 的断言和对 `JsonNode` 的断言接 `.as(…)` 正常。

**运行测试（已验证，可离线）**

```bash
MVN=/Users/zhanghaofei/Applications/develop/maven/bin/mvn
$MVN -o -B -pl gulimall-modules/gulimall-admin -am test   # 单模块及其上游
```

- **通过标准只认这一行**：日志出现 `Tests run: N, Failures: 0, Errors: 0`，且 N 大于 0。**不要只看 `BUILD SUCCESS`**——测试没被发现或没执行时，构建同样显示成功。
- **每个验证装配/配置的测试都要做一次对照实验**：临时移除被验证的东西（如清空 `AutoConfiguration.imports`），确认断言会变红，再恢复。只会通过的测试证明不了任何事。对照实验后务必恢复文件并重跑一次确认回到绿。**红灯的原因要和被验证的东西对得上**：验证「自动配置让位」时，探针 Bean 的方法名要和自动配置里的 Bean 方法名不同（如 `probeGlobalExceptionHandler`）；同名的话，去掉让位条件后容器会因同名 Bean 冲突起不来，红灯来自容器启动失败，测不到让位逻辑本身（2026-12-12 踩过）。
- **对照实验也可以这样安排**：先把实现类写好但不登记到 `AutoConfiguration.imports`，跑一次看到红，再登记后跑一次看到绿。两次之间只差那一行登记，同样是有效的对照。
- **迁移接口地址时的对照**：先写新地址的用例、看到红，再改映射、看到绿；同类有多处时逐处重复这个节奏，不要一次改完再验证。参考 `CategoryControllerTests` 的做法（阶段 3）。
- **接口清单用例 `ApiInventoryTests`**：从 `RequestMappingHandlerMapping` 读出实际注册的「方法 + 路径」，与 §8 的接口清单双向比对。Spring Boot 自带的 `/error` 和只存在于测试代码的 `/probe/` 前缀不计入。
- 多模块同一次构建里遇到测试失败，Maven 默认就停，后面的模块不会跑。要同时看到各模块的结果，分开跑或加 `-fae`。
- 测试需要 Nacos、MySQL、Redis 在运行（`@SpringBootTest` 会真实拉起上下文）。
- 跑数据库测试前后，用 MySQL 只读 MCP 记录并核对库的行数，确认没留数据。
- **Scala 调用 Java 的可变参数重载方法时**（如 `JdbcTemplate.queryForObject(sql, Class, args)`、`update(sql, args)`），参数显式写成 `Array[AnyRef](...): _*`。混编下重载解析容易选错，这是本项目已确认的坑。
- **Scala 调用 AssertJ 不要写长链式断言**：`assertThatThrownBy(...).isInstanceOf(...).hasMessage(...)` 这种链在 Scala 里会断类型推断（报 `value hasMessage is not a member of ?0`）。改成先 `catchThrowable(() => ...)` 拿到异常，再用 `assertThat` 分步断言。参考 `MethodRetryAspectTests`。
- **要断言日志输出时**，用 Spring Boot 官方的 `OutputCaptureExtension`：测试类加 `@ExtendWith(Array(classOf[OutputCaptureExtension]))`，测试方法参数注入 `CapturedOutput`。不加扩展会报 `No ParameterResolver registered`。参考 `MethodLogAspectTests`。要连日志级别一起断言时，捞出包含日志文本的那一行，再断言这一行含 `WARN` 或 `ERROR`；参考 product 的 `GlobalExceptionHandlerTests`。
- **`@Component` 标注的测试辅助 Bean 必须是顶层类**，不能嵌在测试类里（内部类隐式持有外部类引用，Spring 无法实例化）。放在测试类同一个文件里即可，参考 `RetryProbe`、`LogProbe`。
- 根 pom 已显式声明 `maven-surefire-plugin` 3.5.3。不声明时 Maven 用内置的 2.12.4，它不认识 JUnit 5，测试会被静默跳过。
- IDEA 里点绿箭头跑测试走它自己的运行器，不经过 Surefire，两者结果不互相保证。

## 13. 已定决策（负责人 2026-12-11 拍板；开发排期见 PLAN.md）

| 决策点 | 结论 |
|---|---|
| 接口风格 | 改为 RuoYi 的 RESTful（GET 查询 / POST 新增 / PUT 修改 / DELETE 删除）。存量迁移已完成（2026-12-13，PLAN.md 阶段 3），规范见 §8 |
| 删除接口传参 | `DELETE /资源/{ids}`，id 逗号分隔放路径变量，Controller 用 `Array` 接（2026-12-13）。Spring 官方文档没有明写逗号拆分，按 §14 向负责人说明后选定 RuoYi 写法，已用测试坐实，见 §5 |
| 非 CRUD 的状态变更 | 用 `PUT`（2026-12-13，上架接口由 `POST` 改为 `PUT`），见 §8 |
| 成功码 | 保持后端一套：`0` 成功、`10000` 错误、`20000` 未授权；由前端 request.ts 适配这套码（PLAN.md 阶段 5） |
| 公共模块装配 | 改为 Spring Boot 自动装配（AutoConfiguration + `AutoConfiguration.imports`），见 PLAN.md 阶段 1 |
| 对象转换 | 升级 mapstruct-plus 并迁完存量（2026-12-13，PLAN.md 阶段 4）。负责人选定版本 1.5.3：从这一版起转换器靠编译期清单注册，不依赖应用包扫描，而本项目把 `@AutoMapper` 标在 model 模块，包不在服务的扫描范围内。其余细节（只生成单向、辅助逻辑放 ServiceImpl）是实施时按推荐做法定的。规范见 §6 |
| 多模块里的转换器 | 同一个应用依赖两个带转换器的 model 模块时，两边的转换都可用（2026-12-13 用临时探针实测，连续 5 次构建各模块生成的适配类都不同名）。官方 FAQ 说的「多模块同名适配类冲突」在 1.5.3 下没有出现 |
| 异常体系 | 已实现（2026-12-12，PLAN.md 阶段 2），规范见 §8。负责人拍板的三点：① HTTP 状态一律 200，语义全在 `code`；② 错误码按需细分——基准三码不变，只有需要被程序识别的错误才建码，`11000–17999` 按模块预留；③ 全局处理放 common-web 自动装配（`spring-webmvc`、`sa-token-core` 为 optional 依赖 + `@ConditionalOnClass`），admin 的 `ExceptionConfig` 删除 |
| 包名 | `cn.gulimall.demo.model` 暂不动 |
| `gulimall-service/` | 删除（负责人自行处理） |
| 代码生成 | 弃用 mybatis-flex codegen，改为 **FreeMarker** 模板生成：后端全套 + 前端 api/views + 菜单 SQL（PLAN.md 阶段 8） |
| 写法简洁化 | 风格类 6 项仅记录，逐条单点验证可用后再定是否入规范（PLAN.md 阶段 9） |
| 重构方式 | 一切写法替换/迁移一次一处、先验证再推广（PLAN.md「执行纪律」） |

- 新代码一律用 `@AutoMapper` + `MapstructUtils.convert()`，不再新增原生 MapStruct 接口。
- 阶段 1–4 已完成；阶段 5 起的开发尚未开始。

**本规范新加的建议**（代码里还没形成惯例，可否决）：新代码的类头注释沿用较新的 `@author zhanghaofei` + `Create at yyyy/M/d` 模板（旧的 `@author Z` + `@since` 仍在多数文件里）；新增 Mapper 一律加 `@Mapper`。

## 14. 第三方库的使用原则

- **只依据官方文档使用第三方库**（Spring Boot、MyBatis-Flex、Sa-Token、mapstruct-plus 等）。要确认某个功能或扩展点，查官方文档站；不要解包 jar、反编译或翻上游源码去找内部类和未公开的接口。
- 文档里有 → 放心用；文档里没有 → 当作不支持，改用文档公开的方式实现，或向负责人说明后再定。理由：文档是作者承诺支持的契约，没写进文档的功能可能还会变。
- 本规则只约束第三方库。项目自身的代码照常读。

## 15. 维护规则

- 结构、约定、命令、现状变了，就在完成任务的同一轮更新本文件的对应小节。
- 把标「推断」的事实实测之后，改成「已验证」或直接改正。
- 这里只记约束和落点，不记任务进度、待办清单和实现细节。
