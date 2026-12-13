package cn.gulimall.product

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.{DisplayName, Test}
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping

import java.util

/**
 * 接口清单验证：从 Spring MVC 的映射注册表读出 product 的全部接口（HTTP 方法 + 路径），与清单逐项比对。
 * <p>
 * 清单与 AGENTS.md §8 的接口表一致，新增、删除或改动接口时两处要一起改。
 * 比对是双向的：多出清单外的接口、或清单上的接口不在了，都会失败——所以动作式的地址（如 POST /xxx/insert）一出现就会变红。
 * <p>
 * 有两类路径不计入清单：Spring Boot 自带的错误页控制器 /error，以及只存在于测试代码、以 /probe/ 开头的探针接口
 * （ExceptionProbeController 和本类同包，会被扫描进测试容器的）。
 *
 * @author zhanghaofei
 *         Create at 2026/12/13
 */
@SpringBootTest
class ApiInventoryTests @Autowired()(requestMappingHandlerMapping: RequestMappingHandlerMapping) {

  /** product 的接口清单，写法与 Controller 上的注解一致 */
  private val Inventory = Set(
    "GET /category/list/tree",
    "POST /category",
    "PUT /category",
    "DELETE /category/{catIds}",
    "PUT /spuInfo/{id}/up"
  )

  /** 不计入清单的路径前缀 */
  private val Excluded = Seq("/error", "/probe/")

  @Test
  @DisplayName("product 的全部接口与清单一致：没有清单外的接口，清单上的接口也都在")
  def endpointsMatchInventory(): Unit = {
    val actual = new util.HashSet[String]()
    requestMappingHandlerMapping.getHandlerMethods.keySet.forEach { info =>
      // 没限定方法的映射记作 ANY，不让它悄悄漏掉
      val methodNames = new util.ArrayList[String]()
      val methods = info.getMethodsCondition.getMethods
      if (methods.isEmpty) {
        methodNames.add("ANY")
      } else {
        methods.forEach(method => methodNames.add(method.name))
      }
      info.getPatternValues.forEach { path =>
        if (!Excluded.exists(prefix => path.startsWith(prefix))) {
          methodNames.forEach(methodName => actual.add(s"$methodName $path"))
        }
      }
    }

    val expected = new util.HashSet[String]()
    Inventory.foreach(expected.add(_))

    assertThat(actual).isEqualTo(expected)
  }

}
