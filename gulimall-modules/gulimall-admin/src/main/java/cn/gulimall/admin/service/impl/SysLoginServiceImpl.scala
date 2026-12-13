package cn.gulimall.admin.service.impl

import cn.dev33.satoken.stp.{SaTokenInfo, StpUtil}
import cn.gulimall.admin.mapper.{SysMenuMapper, SysRoleMenuMapper, SysUserMapper, SysUserRoleMapper}
import cn.gulimall.admin.service.SysLoginService
import cn.gulimall.core.exception.BusinessException
import cn.gulimall.core.service.impl.ServiceImpl
import cn.gulimall.core.utils.MapstructUtils
import cn.gulimall.demo.model.dto.LoginDto
import cn.gulimall.demo.model.po.SysMenu
import cn.gulimall.demo.model.vo.SysMenuVo
import cn.hutool.core.collection.CollUtil
import com.alibaba.fastjson2.JSONObject
import org.apache.commons.codec.digest.DigestUtils
import org.springframework.stereotype.Service

import java.util.Objects
import java.util.stream.Collectors
import java.{lang, util}

/**
 * 2024/5/10 下午11:32
 * @author Z
 *
 */
@Service
class SysLoginServiceImpl(sysUserMapper: SysUserMapper,
                          sysUserRoleMapper: SysUserRoleMapper,
                          sysRoleMenuMapper: SysRoleMenuMapper,
                          sysMenuMapper: SysMenuMapper) extends ServiceImpl with SysLoginService {

  override def login(loginDto: LoginDto): SaTokenInfo = {
    val user = sysUserMapper.selectByMobile(loginDto.getMobile)
    if (Objects.isNull(user)){
      throw new BusinessException("用户不存在")
    }
    if (!Objects.equals(user.getPassword, DigestUtils.sha256Hex(loginDto.getPassword))){
      throw new BusinessException("密码错误")
    }
    StpUtil.login(user.getUserId)
    StpUtil.getTokenInfo
  }

  override def logout(): Unit = {
    StpUtil.logout()
  }

  /**
   * 获取用户菜单
   *
   * @param userId
   * @return
   */
  override def getUserMenu(userId: Long): JSONObject = {
    val menuList = getUserMenuList(userId)
    val permsList = getUserPermissions(userId)
    val data = new JSONObject()
    data.put("menuList", menuList)
    data.put("permissions", permsList)
    data
  }

  override def getUserMenuList(userId: Long): util.List[SysMenuVo] = {
    getMenuList(null)
  }

  def getMenuList(list: util.List[Long]): util.List[SysMenuVo] = {
    val menuList = sysMenuMapper.getMenuList(list)
    val menuMap: util.Map[lang.Integer, util.List[SysMenuVo]] =
      MapstructUtils.convert(menuList, classOf[SysMenuVo]).stream()
        .collect(Collectors.groupingBy((x: SysMenuVo) => x.getParentId))
    val parentList = menuMap.get(0)
    fillChildrenMenu(parentList, menuMap)
    parentList
  }

  /** 把各层的子菜单填进 children：按 menuId 到 menuMap 里取子菜单，逐层递归 */
  private def fillChildrenMenu(list: util.List[SysMenuVo], map: util.Map[lang.Integer, util.List[SysMenuVo]]): Unit = {
    if (CollUtil.isEmpty(list)) {
      return
    }
    list.forEach(vo => {
      val children = map.get(vo.getMenuId)
      fillChildrenMenu(children, map)
      vo.setChildren(children)
    })
  }

  /**
   * 获取用户权限
   *
   * @return
   */
  override def getUserPermissions(userId: Long): util.List[String] = {
    val menuList = sysMenuMapper.selectAll()
    val roleIds = sysUserRoleMapper.getRoleIdList(userId)
    val menuIds = sysRoleMenuMapper.getMenuIdList(roleIds)
    //开发测试，返回所有的数据
    menuList.stream()
//      .filter(menu => menuIds.contains(menu.getId))
      .map((menu: SysMenu) => menu.getPerms)
      .distinct()
      .filter(x => Objects.nonNull(x))
      .collect(Collectors.toList())
  }

}
