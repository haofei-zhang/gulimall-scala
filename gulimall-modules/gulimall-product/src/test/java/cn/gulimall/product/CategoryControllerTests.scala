package cn.gulimall.product

import cn.gulimall.demo.model.po.PmsCategory
import cn.gulimall.product.mapper.PmsCategoryMapper
import com.fasterxml.jackson.databind.{JsonNode, ObjectMapper}
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{AfterEach, DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.{MockMvc, RequestBuilder}
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.{delete, get, post, put}

import java.nio.charset.StandardCharsets
import java.util.Objects

/**
 * 分类接口验证：查询分类树，以及新增、修改、删除的路由与参数绑定、它们对数据库的实际影响。
 * <p>
 * 请求走 MockMvc，经过完整的 DispatcherServlet、参数绑定、全局异常处理和 JSON 序列化，只是不起真实端口。
 * <p>
 * 会真实写库，所以不加 @Transactional、自造自清（原因见 LogicDeleteTests 的类注释）：
 * 测试数据名称带固定前缀，cleanup 用原生 SQL 物理删除；核对落库结果也用原生 SQL，不受逻辑删除条件影响。
 * <p>
 * 新增用例的请求体带上全部字段：目前省略 sort 等可选字段、或不带 parentCid（根分类）都会因 NOT NULL 约束写库失败，
 * 这是既存问题，不在本测试类的验证范围内。
 *
 * @author zhanghaofei
 *         Create at 2026/12/13
 */
@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerTests @Autowired()(mockMvc: MockMvc,
                                            objectMapper: ObjectMapper,
                                            pmsCategoryMapper: PmsCategoryMapper,
                                            jdbcTemplate: JdbcTemplate) {

  /** 测试数据名称，带固定前缀便于识别和兜底清理 */
  private val TestName = "接口测试分类"

  /**
   * 每个测试结束后物理删除本测试造的数据（父分类和子分类一起清）。无论测试成功失败都会执行。
   * 用原生 SQL 而不是 Mapper，因为 Mapper 的删除是逻辑删除，清不掉 del = 1 的行。
   */
  @AfterEach
  def cleanup(): Unit = {
    // 兜底：按名称前缀清理，即使 id 没记录到也能清掉
    jdbcTemplate.update("DELETE FROM pms_category WHERE name LIKE ?", Array[AnyRef](s"$TestName%"): _*)
  }

  /**
   * 直接经 Mapper 插入一条分类（表中各列均 NOT NULL，必须全部显式赋值），返回它。
   * 不传 parent 是根分类；传了 parent 则父 id 取它的 id、层级在它的层级上加一。
   */
  private def insertTestCategory(name: String, parent: PmsCategory = null, sort: Int = 0, icon: String = "",
                                 productUnit: String = "", productCount: Int = 0): PmsCategory = {
    val category = new PmsCategory()
    category.setName(name)
    if (Objects.isNull(parent)) {
      category.setParentCid(0)
      category.setCatLevel(1)
    } else {
      category.setParentCid(parent.getCatId)
      category.setCatLevel(parent.getCatLevel + 1)
    }
    category.setSort(sort)
    category.setIcon(icon)
    category.setProductUnit(productUnit)
    category.setProductCount(productCount)
    category.setDel(false)
    pmsCategoryMapper.insert(category)
    category
  }

  /** 按名称查分类 id；查不到时 queryForObject 会抛异常，测试直接失败 */
  private def idOfName(name: String): Int = {
    jdbcTemplate.queryForObject(
      "SELECT cat_id FROM pms_category WHERE name = ?", classOf[Integer], Array[AnyRef](name): _*)
  }

  /** 按名称数行数，用来断言「没有写库」 */
  private def countByName(name: String): Int = {
    jdbcTemplate.queryForObject(
      "SELECT COUNT(*) FROM pms_category WHERE name = ?", classOf[Integer], Array[AnyRef](name): _*)
  }

  /** 按主键读一个整数列 */
  private def intColumn(column: String, catId: Int): Int = {
    jdbcTemplate.queryForObject(
      s"SELECT $column FROM pms_category WHERE cat_id = ?", classOf[Integer], Array[AnyRef](Integer.valueOf(catId)): _*)
  }

  /** 按主键读一个字符串列 */
  private def strColumn(column: String, catId: Int): String = {
    jdbcTemplate.queryForObject(
      s"SELECT $column FROM pms_category WHERE cat_id = ?", classOf[String], Array[AnyRef](Integer.valueOf(catId)): _*)
  }

  @Test
  @DisplayName("新增分类：POST /category 返回 code 0，数据落库且 del 为 0")
  def insertCreatesCategory(): Unit = {
    val parent = insertTestCategory(s"$TestName-父")

    val (status, body) = perform(post("/category").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"name":"$TestName-子","parentCid":${parent.getCatId},"sort":3,"icon":"","productUnit":"","productCount":0}"""))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)

    val catId = idOfName(s"$TestName-子")
    assertThat(intColumn("parent_cid", catId)).isEqualTo(parent.getCatId)
    assertThat(intColumn("cat_level", catId)).isEqualTo(2)
    assertThat(intColumn("sort", catId)).isEqualTo(3)
    assertThat(intColumn("del", catId)).isEqualTo(0)
  }

  @Test
  @DisplayName("旧的新增地址已下线：POST /category/insert 返回 code 10000，且不写库")
  def legacyInsertPathIsGone(): Unit = {
    val (status, body) = perform(post("/category/insert").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"name":"$TestName-旧地址","parentCid":0,"sort":0,"icon":"","productUnit":"","productCount":0}"""))

    assertThat(status).isEqualTo(200)
    // 只断言 code：这三个旧地址的提示文案取决于当时还有哪些映射恰好匹配同一路径（「请求地址不存在」或「请求方法不支持」），
    // 不是这里要验证的内容；要验证的是「不再是成功」和「没有产生副作用」
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(countByName(s"$TestName-旧地址")).isEqualTo(0)
  }

  @Test
  @DisplayName("修改分类：PUT /category 返回 code 0，名称和排序已更新，父分类和层级不变")
  def updateModifiesCategory(): Unit = {
    val parent = insertTestCategory(s"$TestName-父")
    perform(post("/category").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"name":"$TestName-修改前","parentCid":${parent.getCatId},"sort":3,"icon":"","productUnit":"","productCount":0}"""))
    val catId = idOfName(s"$TestName-修改前")
    assertThat(intColumn("cat_level", catId)).isEqualTo(2)

    val (status, body) = perform(put("/category").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"catId":$catId,"name":"$TestName-修改后","sort":7}"""))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)

    assertThat(strColumn("name", catId)).isEqualTo(s"$TestName-修改后")
    assertThat(intColumn("sort", catId)).isEqualTo(7)
    assertThat(intColumn("parent_cid", catId)).isEqualTo(parent.getCatId)
    assertThat(intColumn("cat_level", catId)).isEqualTo(2)
  }

  @Test
  @DisplayName("旧的修改地址已下线：POST /category/update 返回 code 10000，且数据不变")
  def legacyUpdatePathIsGone(): Unit = {
    val category = insertTestCategory(s"$TestName-修改前")

    val (status, body) = perform(post("/category/update").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"catId":${category.getCatId},"name":"$TestName-修改后"}"""))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(strColumn("name", category.getCatId)).isEqualTo(s"$TestName-修改前")
  }

  @Test
  @DisplayName("删除单个分类：DELETE /category/{catId} 返回 code 0，数据行仍在、del 置为 1")
  def deleteMarksSingleCategory(): Unit = {
    val category = insertTestCategory(s"$TestName-待删")

    val (status, body) = perform(delete(s"/category/${category.getCatId}"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)
    assertThat(intColumn("del", category.getCatId)).isEqualTo(1)
  }

  @Test
  @DisplayName("删除多个分类：路径里逗号分隔的 id 全部删除")
  def deleteMarksMultipleCategories(): Unit = {
    val first = insertTestCategory(s"$TestName-待删一")
    val second = insertTestCategory(s"$TestName-待删二")

    val (status, body) = perform(delete(s"/category/${first.getCatId},${second.getCatId}"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)
    assertThat(intColumn("del", first.getCatId)).isEqualTo(1)
    assertThat(intColumn("del", second.getCatId)).isEqualTo(1)
  }

  @Test
  @DisplayName("删除时 id 不是数字：返回 code 10002，且不删除任何数据")
  def deleteWithNonNumericIdReturnsBadRequest(): Unit = {
    val category = insertTestCategory(s"$TestName-待删")

    val (status, body) = perform(delete(s"/category/${category.getCatId},abc"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10002)
    assertThat(intColumn("del", category.getCatId)).isEqualTo(0)
  }

  @Test
  @DisplayName("删除有子分类的分类：返回业务提示「存在子分类，无法删除」，父子都未被删除")
  def deleteParentWithChildReturnsBusinessMessage(): Unit = {
    val parent = insertTestCategory(s"$TestName-父")
    perform(post("/category").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"name":"$TestName-子","parentCid":${parent.getCatId},"sort":0,"icon":"","productUnit":"","productCount":0}"""))
    val childId = idOfName(s"$TestName-子")

    val (status, body) = perform(delete(s"/category/${parent.getCatId}"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(body.get("msg").asText()).isEqualTo("存在子分类，无法删除")
    assertThat(intColumn("del", parent.getCatId)).isEqualTo(0)
    assertThat(intColumn("del", childId)).isEqualTo(0)
  }

  @Test
  @DisplayName("旧的删除地址已下线：POST /category/delete 返回 code 10000，且数据未被删除")
  def legacyDeletePathIsGone(): Unit = {
    val category = insertTestCategory(s"$TestName-待删")

    val (status, body) = perform(post("/category/delete").contentType(MediaType.APPLICATION_JSON)
      .content(s"""[${category.getCatId}]"""))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(10000)
    assertThat(intColumn("del", category.getCatId)).isEqualTo(0)
  }

  @Test
  @DisplayName("查询分类树：GET /category/list/tree 返回三层嵌套结构，各节点字段与库中一致")
  def listWithTreeReturnsNestedCategories(): Unit = {
    // 三级各用不同的值：字段之间赋错位（比如 sort 和 productCount 对调）时才能被发现
    val root = insertTestCategory(s"$TestName-根", sort = 11, icon = "icon-root", productUnit = "台", productCount = 5)
    val child = insertTestCategory(s"$TestName-子", parent = root, sort = 12, icon = "icon-child", productUnit = "件", productCount = 6)
    val grandChild = insertTestCategory(s"$TestName-孙", parent = child, sort = 13, icon = "icon-grand", productUnit = "个", productCount = 7)

    val (status, body) = perform(get("/category/list/tree"))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)

    // 根分类在 data 顶层，子分类依次挂在父分类的 children 下
    val rootNode = findCategoryNode(body.get("data"), root.getCatId)
    assertNodeMatchesCategory(rootNode, root)
    val childNode = findCategoryNode(rootNode.get("children"), child.getCatId)
    assertNodeMatchesCategory(childNode, child)
    val grandChildNode = findCategoryNode(childNode.get("children"), grandChild.getCatId)
    assertNodeMatchesCategory(grandChildNode, grandChild)
    assertThat(hasChildren(grandChildNode)).isFalse
  }

  /** 在分类树（或其中一层的 children）里按 catId 找节点，逐层往下找；找不到返回 null，由断言报错 */
  private def findCategoryNode(nodes: JsonNode, catId: Int): JsonNode = {
    if (nodes == null || !nodes.isArray) {
      return null
    }
    val iterator = nodes.elements()
    while (iterator.hasNext) {
      val node = iterator.next()
      if (node.get("catId").asInt() == catId) {
        return node
      }
      val found = findCategoryNode(node.get("children"), catId)
      if (found != null) {
        return found
      }
    }
    null
  }

  /** 断言树节点逐字段等于库中的分类行 */
  private def assertNodeMatchesCategory(node: JsonNode, category: PmsCategory): Unit = {
    assertThat(node).as("节点「%s」应在分类树里", category.getName).isNotNull
    assertThat(node.get("catId").asInt()).isEqualTo(category.getCatId)
    assertThat(node.get("parentCid").asInt()).isEqualTo(category.getParentCid)
    assertThat(node.get("name").asText()).isEqualTo(category.getName)
    assertThat(node.get("catLevel").asInt()).isEqualTo(category.getCatLevel)
    assertThat(node.get("sort").asInt()).isEqualTo(category.getSort)
    assertThat(node.get("icon").asText()).isEqualTo(category.getIcon)
    assertThat(node.get("productUnit").asText()).isEqualTo(category.getProductUnit)
    assertThat(node.get("productCount").asInt()).isEqualTo(category.getProductCount)
    // 返回体里没有 del 字段，无论底层用哪种方式转换都不该出现在响应里
    assertThat(node.has("del")).as("del 不应出现在响应里").isFalse
  }

  /** 节点是否带 children：没有子分类的节点，children 为 null 或不出现 */
  private def hasChildren(node: JsonNode): Boolean = {
    val children = node.get("children")
    children != null && !children.isNull
  }

  /** 执行请求，返回 HTTP 状态码和 JSON 响应体 */
  private def perform(request: RequestBuilder): (Int, JsonNode) = {
    val response = mockMvc.perform(request).andReturn.getResponse
    val content = response.getContentAsString(StandardCharsets.UTF_8)
    (response.getStatus, objectMapper.readTree(content))
  }

}
