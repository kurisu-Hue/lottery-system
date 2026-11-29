package org.example.lotterysystem.controller.handler;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.binding.BindingException;
import org.example.lotterysystem.common.errorcode.GlobalErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ControllerException;
import org.example.lotterysystem.common.exceotion.ServiceException;
import org.example.lotterysystem.common.pojo.CommonResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


@Slf4j
//全局异常捕获
@RestControllerAdvice
public class GlobalExceptionHandler {
   private final static Logger logger= LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value = ServiceException.class)
    public CommonResult<?> exception(ServiceException e) {
        //打印日志
        logger.error("serviceException",e);
        //构造返回
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),e.getMessage());
    }

    @ExceptionHandler(value = ControllerException.class)
    public CommonResult<?> exception(ControllerException e) {
        logger.error("controllerException",e);
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),e.getMessage());
    }

    /**
     * 访问的页面/静态资源不存在（比如登录成功后跳转到还没写的 admin.html）
     * <p>
     * 这类情况必须返回 404，不能落到下面的 Exception 兜底被当成 500“系统异常”，
     * 否则排查时会误以为服务端出错了
     */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public CommonResult<?> noResourceFound(Exception e) {
        String path = "";
        if (e instanceof NoResourceFoundException nrf) {
            path = nrf.getResourcePath();
        } else if (e instanceof NoHandlerFoundException nhf) {
            path = nhf.getRequestURL();
        }
        logger.warn("请求的资源不存在，path={}", path);
        return CommonResult.error(GlobalErrorCodeConstants.NOT_FOUND);
    }

    /**
     * 请求方式不对，例如接口只支持 POST，却用 GET 访问
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public CommonResult<?> methodNotSupported(HttpRequestMethodNotSupportedException e) {
        logger.warn("请求方式不支持: {}", e.getMessage());
        return CommonResult.error(GlobalErrorCodeConstants.METHOD_NOT_ALLOWED);
    }

    /**
     * @Validated 校验不通过，或者缺必填参数，属于客户端问题，返回 400
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, MissingServletRequestParameterException.class})
    public CommonResult<?> badRequest(Exception e) {
        String message = GlobalErrorCodeConstants.PARAMETER_ERROR.getMessage();
        if (e instanceof MethodArgumentNotValidException mav && mav.getBindingResult().getFieldError() != null) {
            message = mav.getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof MissingServletRequestParameterException missing) {
            message = "缺少必填参数: " + missing.getParameterName();
        }
        logger.warn("请求参数不合法: {}", message);
        return CommonResult.error(GlobalErrorCodeConstants.PARAMETER_ERROR.getCode(), message);
    }

    /**
     * 请求体 JSON 解析失败（字段类型不匹配、格式错误等）
     * <p>
     * 典型场景：前端把姓名字符串传给了 Long 字段，不加这个会落到 Exception 兜底变成"系统异常"
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public CommonResult<?> messageNotReadable(HttpMessageNotReadableException e) {
        logger.warn("请求体解析失败: {}", e.getMessage());
        return CommonResult.error(GlobalErrorCodeConstants.PARAMETER_ERROR.getCode(),
                "请求参数格式不正确，请检查字段类型");
    }

    /**
     * 上传文件超过大小限制
     * <p>
     * 这个异常在 DispatcherServlet 解析 multipart 时就抛了，请求还没进 Controller
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public CommonResult<?> uploadSizeExceeded(MaxUploadSizeExceededException e) {
        logger.warn("上传文件超过限制: {}", e.getMessage());
        return CommonResult.error(GlobalErrorCodeConstants.PARAMETER_ERROR.getCode(),
                "上传文件过大，请压缩后重试");
    }

    /**
     * MyBatis 参数绑定失败，一般是 @Param 名字和 SQL 里的 #{} 不一致
     * <p>
     * 这属于代码 bug，但要明确告诉排查的人去看哪，而不是只给一个"系统异常"
     */
    @ExceptionHandler(BindingException.class)
    public CommonResult<?> bindingException(BindingException e) {
        logger.error("MyBatis 参数绑定失败，请检查 @Param 与 #{} 是否一致: {}", e.getMessage(), e);
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),
                "数据库参数绑定失败，请联系管理员查看日志");
    }

    @ExceptionHandler(value = Exception.class)
    public CommonResult<?> exception(Exception e) {
        logger.error("exception",e);
        return CommonResult.error(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR);
    }

}
