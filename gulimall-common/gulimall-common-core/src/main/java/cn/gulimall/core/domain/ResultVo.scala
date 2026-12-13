package cn.gulimall.core.domain

import com.alibaba.fastjson2.JSONObject

/**
 * @author Z
 */
class ResultVo extends JSONObject {

  override def put(key: String, value: AnyRef): ResultVo = {
    super.put(key, value)
    this
  }

}

object ResultVo {

  private def getInstance(error: IResultError): ResultVo = {
    new ResultVo().put("code", error.getCode).put("msg", error.getMsg)
  }

  def ok(): ResultVo = {
    getInstance(ResultErrorEnum.OK)
  }

  def ok(data: AnyRef): ResultVo = {
    getInstance(ResultErrorEnum.OK).put("data", data)
  }

  def error(): ResultVo = {
    getInstance(ResultErrorEnum.ERROR)
  }

  def error(msg: String): ResultVo = {
    getInstance(ResultErrorEnum.ERROR).put("msg", msg)
  }

  def error(error: IResultError): ResultVo = {
    getInstance(error)
  }

  def error(error: IResultError, msg: String): ResultVo = {
    getInstance(error).put("msg", msg)
  }

  def error(error: IResultError, msg: String, data: AnyRef): ResultVo = {
    getInstance(error).put("msg", msg).put("data", data)
  }

}
