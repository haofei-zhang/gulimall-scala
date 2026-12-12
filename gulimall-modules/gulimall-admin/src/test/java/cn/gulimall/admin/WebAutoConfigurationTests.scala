package cn.gulimall.admin

import com.fasterxml.jackson.databind.ObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

/**
 * common-web 自动装配验证：容器中的 ObjectMapper 能正确序列化 Scala 数据结构。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@SpringBootTest
class WebAutoConfigurationTests @Autowired()(objectMapper: ObjectMapper) {

  @Test
  @DisplayName("Scala List 序列化为 JSON 数组")
  def scalaListSerializesAsJsonArray(): Unit = {
    assertThat(objectMapper.writeValueAsString(List(1, 2, 3))).isEqualTo("[1,2,3]")
  }

  @Test
  @DisplayName("Scala Map 序列化为 JSON 对象")
  def scalaMapSerializesAsJsonObject(): Unit = {
    assertThat(objectMapper.writeValueAsString(scala.collection.immutable.Map("name" -> "gulimall")))
      .isEqualTo("{\"name\":\"gulimall\"}")
  }

  @Test
  @DisplayName("Java 类型序列化不受影响")
  def javaTypesStillSerialize(): Unit = {
    assertThat(objectMapper.writeValueAsString(java.util.List.of(1, 2, 3))).isEqualTo("[1,2,3]")
  }

}
