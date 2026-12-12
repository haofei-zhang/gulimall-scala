package cn.gulimall.product

import cn.gulimall.demo.model.po.PmsCategory
import cn.gulimall.product.mapper.PmsCategoryMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{AfterEach, DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate

/**
 * 逻辑删除行为验证：在带 del 字段的实体上，删除执行的是 UPDATE（标记 del）而不是物理 DELETE。
 * <p>
 * 设计说明：
 * - 不使用 @Transactional。要验证的正是"删除并提交之后"的最终状态，靠事务回滚会让测试永远看不到结果。
 * - 自造自清：测试自己插入一条数据，结束时由 cleanup 物理删除，不留残余。
 * - 每个测试方法独立准备、独立清理，互不依赖。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
class LogicDeleteTests @Autowired()(categoryMapper: PmsCategoryMapper,
                                     jdbcTemplate: JdbcTemplate) {

  /** 测试数据名称，带固定前缀便于识别和兜底清理 */
  private val TestName = "逻辑删除测试分类"

  /** 当前测试插入的数据 id，供清理使用 */
  private var catId: Int = 0

  /**
   * 每个测试结束后物理删除本测试造的数据。无论测试成功失败都会执行。
   * 用原生 SQL 而不是 Mapper，因为 Mapper 的删除是逻辑删除，清不掉 del = 1 的行。
   */
  @AfterEach
  def cleanup(): Unit = {
    // 兜底：按名称前缀清理，即使 catId 没记录到也能清掉
    jdbcTemplate.update("DELETE FROM pms_category WHERE name = ?", Array[AnyRef](TestName): _*)
    catId = 0
  }

  /** 插入一条测试数据并返回其 id。表中各列均 NOT NULL，必须全部显式赋值。 */
  private def insertTestCategory(): PmsCategory = {
    val category = new PmsCategory()
    category.setName(TestName)
    category.setParentCid(0)
    category.setCatLevel(1)
    category.setSort(0)
    category.setIcon("")
    category.setProductUnit("")
    category.setProductCount(0)
    category.setDel(false)
    categoryMapper.insert(category)
    catId = category.getCatId
    category
  }

  @Test
  @DisplayName("删除后数据行仍在，del 被置为 1")
  def deleteMarksRowInsteadOfRemovingIt(): Unit = {
    val category = insertTestCategory()
    val id = category.getCatId

    // 执行：删除
    val affected = categoryMapper.deleteBatchByIds(java.util.List.of(id))

    // 验证：确实删除了一行
    assertThat(affected).isEqualTo(1)

    // 验证：数据行物理上仍然存在，del 被置为 1 —— 这是逻辑删除区别于物理删除的证据。
    // 用原生 SQL 直查，绕过 Mapper 自动附加的逻辑删除条件。
    val delValue = jdbcTemplate.queryForObject(
      "SELECT del FROM pms_category WHERE cat_id = ?", classOf[java.lang.Integer], Array[AnyRef](Integer.valueOf(id)): _*)
    assertThat(delValue).isEqualTo(1)
  }

  @Test
  @DisplayName("常规查询自动过滤已删除的数据")
  def regularQueryExcludesDeletedRow(): Unit = {
    val category = insertTestCategory()
    val id = category.getCatId

    // 前置：删除前能查到
    assertThat(categoryMapper.selectOneById(id)).isNotNull

    // 执行：删除
    categoryMapper.deleteBatchByIds(java.util.List.of(id))

    // 验证：常规查询已查不到（逻辑删除条件 del = 0 自动生效）
    assertThat(categoryMapper.selectOneById(id)).isNull
  }

}
