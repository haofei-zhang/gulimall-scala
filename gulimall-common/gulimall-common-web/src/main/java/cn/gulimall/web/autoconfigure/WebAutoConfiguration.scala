package cn.gulimall.web.autoconfigure

import com.fasterxml.jackson.module.scala.DefaultScalaModule
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.context.annotation.Bean
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder

/**
 * common-web 的自动配置：为 Jackson 注册 Scala 模块，使 Scala 集合、样例类等能正确序列化。
 * <p>
 * 通过自动装配生效，服务只要依赖 common-web 即可，不依赖启动类的包扫描范围。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@AutoConfiguration
@ConditionalOnClass(Array(classOf[Jackson2ObjectMapperBuilder]))
class WebAutoConfiguration {

  @Bean
  def jacksonBuilder(): Jackson2ObjectMapperBuilder = {
    val builder = new Jackson2ObjectMapperBuilder()
    builder.modules(new DefaultScalaModule())
    builder
  }

}
