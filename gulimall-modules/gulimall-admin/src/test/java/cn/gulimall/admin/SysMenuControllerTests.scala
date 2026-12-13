package cn.gulimall.admin

import cn.dev33.satoken.stp.StpUtil
import cn.gulimall.admin.mapper.{SysMenuMapper, SysUserMapper}
import cn.gulimall.demo.model.po.{SysMenu, SysUser}
import com.fasterxml.jackson.databind.{JsonNode, ObjectMapper}
import org.apache.commons.codec.digest.DigestUtils
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{AfterEach, DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.{MockMvc, RequestBuilder}
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.{get, post}

import java.nio.charset.StandardCharsets
import java.sql.Timestamp
import java.time.Instant
import java.util
import java.util.Objects
import java.util.stream.Collectors

/**
 * 菜单导航接口验证：登录后请求 GET /sys/menu/nav，返回的菜单树逐节点、逐字段与库里的 sys_menu 一致。
 * <p>
 * 请求走 MockMvc，经过完整的 DispatcherServlet、登录拦截器、全局异常处理和 JSON 序列化，只是不起真实端口。
 * <p>
 * 接口要求登录，所以用例先经 Mapper 造一个用户，再走真实的 POST /login 拿 token；
 * 用例结束时注销登录会话并物理删除这个用户。登录目前不校验验证码（既存问题），所以验证码随便填。
 *
 * @author zhanghaofei
 *         Create at 2026/12/13
 */
@SpringBootTest
@AutoConfigureMockMvc
class SysMenuControllerTests @Autowired()(mockMvc: MockMvc,
                                          objectMapper: ObjectMapper,
                                          sysMenuMapper: SysMenuMapper,
                                          sysUserMapper: SysUserMapper,
                                          jdbcTemplate: JdbcTemplate) {

  /** 测试用户的用户名，带固定前缀便于识别和兜底清理 */
  private val TestUsername = "接口测试用户-菜单导航"

  /** 测试用户的手机号；库里只有种子用户 admin（13612345678），不会撞上 */
  private val TestMobile = "13900000001"

  private val TestPassword = "test-password"

  /** 本用例造出来的用户，供 @AfterEach 注销会话用 */
  private var testUser: SysUser = _

  /**
   * 注销登录会话（在 Redis 里），再物理删除测试用户。无论测试成功失败都会执行。
   * 用户经 Mapper 插入，MyBatis-Flex 会把值为 null 的列显式写成 NULL，所以 NOT NULL 的列都赋了值。
   */
  @AfterEach
  def cleanup(): Unit = {
    try {
      if (Objects.nonNull(testUser)) {
        StpUtil.logout(testUser.getUserId)
      }
    } finally {
      // 兜底：按用户名前缀清理，即使 id 没记录到也能清掉
      jdbcTemplate.update("DELETE FROM sys_user WHERE username LIKE ?", Array[AnyRef](s"$TestUsername%"): _*)
    }
  }

  @Test
  @DisplayName("菜单导航：登录后 GET /sys/menu/nav 返回完整的菜单树，各节点字段与库中一致")
  def navReturnsMenuTreeMatchingDatabase(): Unit = {
    val (tokenName, tokenValue) = loginAsTestUser()

    val (status, body) = perform(get("/sys/menu/nav").header(tokenName, tokenValue))

    assertThat(status).isEqualTo(200)
    assertThat(body.get("code").asInt()).isEqualTo(0)

    // 期望值直接取库：导航树只含目录和菜单（type 0、1，查询里已过滤），按 parentId 分组后从根（parentId = 0）往下递归
    val menus = sysMenuMapper.getMenuList(null)
    val childrenOf = menus.stream().collect(Collectors.groupingBy((menu: SysMenu) => menu.getParentId))
    val roots = childrenOf.get(0)
    assertThat(roots).as("库里应有根菜单，否则这个用例什么都没验证到").isNotEmpty

    val menuList = body.get("data").get("menuList")
    assertThat(menuList).isNotNull
    roots.forEach((root: SysMenu) => assertMenuMatches(findById(menuList, root.getMenuId), root, childrenOf))
    // 节点总数等于目录和菜单的总数：每个菜单恰好出现一次，不多也不漏
    assertThat(countNodes(menuList)).isEqualTo(menus.size())

    // 注销会话后同一个 token 应被拒绝，确认不会在 Redis 里留下登录会话
    StpUtil.logout(testUser.getUserId)
    testUser = null
    val (_, afterLogout) = perform(get("/sys/menu/nav").header(tokenName, tokenValue))
    assertThat(afterLogout.get("code").asInt()).isEqualTo(20000)
  }

  /** 经 Mapper 造一个用户并走真实的登录接口，返回 token 的名字和值 */
  private def loginAsTestUser(): (String, String) = {
    val user = new SysUser()
    user.setUsername(TestUsername)
    user.setPassword(DigestUtils.sha256Hex(TestPassword))
    user.setSalt("test-salt")
    user.setEmail("")
    user.setMobile(TestMobile)
    user.setStatus(1)
    user.setInsertUser(0)
    user.setInsertTime(Timestamp.from(Instant.now()))
    sysUserMapper.insert(user)
    testUser = user

    val (_, body) = perform(post("/login").contentType(MediaType.APPLICATION_JSON)
      .content(s"""{"mobile":"$TestMobile","password":"$TestPassword","captcha":"x","uuid":"x"}"""))
    assertThat(body.get("code").asInt()).as("测试用户应能登录").isEqualTo(0)
    val tokenInfo = body.get("data")
    (tokenInfo.get("tokenName").asText(), tokenInfo.get("tokenValue").asText())
  }

  /** 在节点数组里按 menuId 找节点；找不到返回 null，由断言报错 */
  private def findById(nodes: JsonNode, menuId: Integer): JsonNode = {
    val iterator = nodes.elements()
    while (iterator.hasNext) {
      val node = iterator.next()
      if (node.get("menuId").asInt() == menuId) {
        return node
      }
    }
    null
  }

  /** 断言节点逐字段等于库中的菜单行，再对它的子菜单递归做同样的检查 */
  private def assertMenuMatches(node: JsonNode, menu: SysMenu,
                                childrenOf: util.Map[Integer, util.List[SysMenu]]): Unit = {
    assertThat(node).as("菜单「%s」应出现在导航树里", menu.getName).isNotNull
    assertThat(node.get("menuId").asInt()).isEqualTo(menu.getMenuId)
    assertThat(node.get("parentId").asInt()).isEqualTo(menu.getParentId)
    assertTextField(node, "name", menu.getName)
    assertTextField(node, "url", menu.getUrl)
    assertTextField(node, "perms", menu.getPerms)
    assertThat(node.get("type").asInt()).isEqualTo(menu.getType)
    assertTextField(node, "icon", menu.getIcon)
    assertThat(node.get("orderNum").asInt()).isEqualTo(menu.getOrderNum)
    // 返回对象里有 parentName，但它没有来源字段，一直是空的
    assertThat(isAbsentOrNull(node, "parentName")).isTrue

    // 没有子菜单时 children 为空（null 或不出现）；有则子菜单的 id 集合与库里一致
    val expectedChildren = childrenOf.getOrDefault(menu.getMenuId, util.Collections.emptyList())
    if (expectedChildren.isEmpty) {
      assertThat(isAbsentOrNull(node, "children")).isTrue
    } else {
      val children = node.get("children")
      assertThat(children).as("菜单「%s」应带 children", menu.getName).isNotNull
      val expectedIds = new util.TreeSet[Integer]()
      expectedChildren.forEach((child: SysMenu) => expectedIds.add(child.getMenuId))
      val actualIds = new util.TreeSet[Integer]()
      children.forEach(child => actualIds.add(child.get("menuId").asInt()))
      assertThat(actualIds).isEqualTo(expectedIds)
      expectedChildren.forEach((child: SysMenu) => assertMenuMatches(findById(children, child.getMenuId), child, childrenOf))
    }
  }

  /** 断言字符串字段：库里是 null 时响应里应为空，否则逐字相等 */
  private def assertTextField(node: JsonNode, field: String, expected: String): Unit = {
    if (Objects.isNull(expected)) {
      assertThat(isAbsentOrNull(node, field)).isTrue
    } else {
      assertThat(node.get(field).asText()).isEqualTo(expected)
    }
  }

  /** 字段在响应里是否为空：不出现，或值为 null */
  private def isAbsentOrNull(node: JsonNode, field: String): Boolean = {
    val value = node.get(field)
    Objects.isNull(value) || value.isNull
  }

  /** 树里的节点总数 */
  private def countNodes(nodes: JsonNode): Int = {
    var count = 0
    val iterator = nodes.elements()
    while (iterator.hasNext) {
      val node = iterator.next()
      count += 1
      val children = node.get("children")
      if (Objects.nonNull(children) && children.isArray) {
        count += countNodes(children)
      }
    }
    count
  }

  /** 执行请求，返回 HTTP 状态码和 JSON 响应体 */
  private def perform(request: RequestBuilder): (Int, JsonNode) = {
    val response = mockMvc.perform(request).andReturn.getResponse
    val content = response.getContentAsString(StandardCharsets.UTF_8)
    (response.getStatus, objectMapper.readTree(content))
  }

}
