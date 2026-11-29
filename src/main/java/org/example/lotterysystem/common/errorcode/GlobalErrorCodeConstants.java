package org.example.lotterysystem.common.errorcode;

//全局错误码

import org.example.lotterysystem.common.pojo.CommonResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

public interface GlobalErrorCodeConstants {

     ErrorCode SUCCESS = new ErrorCode(200, "成功");

     ErrorCode INTERNAL_SERVER_ERROR=new ErrorCode(500,"系统异常");

     //路径/静态资源不存在：页面地址写错、还没建页面时应该返回 404，而不是 500 系统异常
     ErrorCode NOT_FOUND=new ErrorCode(404,"请求的资源不存在");

     ErrorCode METHOD_NOT_ALLOWED=new ErrorCode(405,"请求方式不支持");

     ErrorCode PARAMETER_ERROR=new ErrorCode(400,"请求参数不合法");

     ErrorCode UNKNOWN=new ErrorCode(999,"未知错误");




}
