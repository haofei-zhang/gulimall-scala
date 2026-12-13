package cn.gulimall.web.autoconfigure

import cn.gulimall.web.handler.GlobalExceptionHandler
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.{ConditionalOnClass, ConditionalOnMissingBean}
import org.springframework.context.annotation.Bean
import org.springframework.web.servlet.DispatcherServlet

/**
 * common-web 的自动配置：注册全局异常处理，把异常统一转成 `{code, msg, data}`。
 * <p>
 * 服务只要依赖 common-web（且有 Spring MVC）即可生效，不依赖启动类的包扫描范围。
 * 服务里自己注册了 GlobalExceptionHandler（一般是子类，用于补充处理）时，这里让位。
 *
 * @author zhanghaofei
 *         Create at 2026/12/12
 */
@AutoConfiguration
@ConditionalOnClass(Array(classOf[DispatcherServlet]))
class GlobalExceptionAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(Array(classOf[GlobalExceptionHandler]))
  def globalExceptionHandler(): GlobalExceptionHandler = new GlobalExceptionHandler

}
