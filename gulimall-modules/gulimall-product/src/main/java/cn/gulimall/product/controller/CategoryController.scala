package cn.gulimall.product.controller

import cn.gulimall.core.domain.ResultVo
import cn.gulimall.demo.model.dto.PmsCategoryDto
import cn.gulimall.product.service.PmsCategoryService
import org.springframework.web.bind.annotation.{DeleteMapping, GetMapping, PathVariable, PostMapping, PutMapping, RequestBody, RequestMapping, RestController}

import java.util

/**
 *
 * @author Z
 * @since 2024/7/2 下午11:21
 */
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

  /**
   * 批量删除
   *
   * @param catIds 路径变量，逗号分隔的分类 id，例如 DELETE /category/1,2,3
   */
  @DeleteMapping(Array("/{catIds}"))
  def delete(@PathVariable catIds: Array[Integer]): ResultVo = {
    pmsCategoryService.delete(util.Arrays.asList(catIds: _*))
    ResultVo.ok()
  }

}
