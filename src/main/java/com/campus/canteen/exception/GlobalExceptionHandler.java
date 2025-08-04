package com.campus.canteen.exception;

import com.campus.canteen.common.ResponseResult;
import com.campus.canteen.common.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Set;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseResult<Object> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        return ResponseResult.fail(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常处理（@RequestBody）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("参数校验异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        
        StringBuilder errorMsg = new StringBuilder();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errorMsg.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append("; ");
        }
        
        return ResponseResult.fail(ResultCode.PARAM_ERROR.getCode(), errorMsg.toString());
    }

    /**
     * 参数校验异常处理（@ModelAttribute）
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Object> handleBindException(BindException e, HttpServletRequest request) {
        log.warn("参数绑定异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        
        StringBuilder errorMsg = new StringBuilder();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errorMsg.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append("; ");
        }
        
        return ResponseResult.fail(ResultCode.PARAM_ERROR.getCode(), errorMsg.toString());
    }

    /**
     * 参数校验异常处理（@RequestParam）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Object> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        log.warn("参数约束异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        
        StringBuilder errorMsg = new StringBuilder();
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        for (ConstraintViolation<?> violation : violations) {
            errorMsg.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("; ");
        }
        
        return ResponseResult.fail(ResultCode.PARAM_ERROR.getCode(), errorMsg.toString());
    }

    /**
     * 缺少请求参数异常处理
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Object> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.warn("缺少请求参数：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        return ResponseResult.fail(ResultCode.PARAM_ERROR.getCode(), "缺少必需的请求参数: " + e.getParameterName());
    }

    /**
     * 参数类型不匹配异常处理
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseResult<Object> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.warn("参数类型不匹配：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        return ResponseResult.fail(ResultCode.PARAM_ERROR.getCode(), "参数类型不匹配: " + e.getName());
    }

    /**
     * 请求方法不支持异常处理
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ResponseResult<Object> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.warn("请求方法不支持：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        return ResponseResult.fail(ResultCode.METHOD_NOT_ALLOWED);
    }

    /**
     * 404异常处理
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseResult<Object> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.warn("404异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI());
        return ResponseResult.fail(ResultCode.NOT_FOUND);
    }

    /**
     * 数据库异常处理
     */
    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseResult<Object> handleDataAccessException(DataAccessException e, HttpServletRequest request) {
        log.error("数据库异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI(), e);
        return ResponseResult.fail(ResultCode.DATABASE_ERROR);
    }

    /**
     * 空指针异常处理
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseResult<Object> handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        log.error("空指针异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI(), e);
        return ResponseResult.fail(ResultCode.SYSTEM_ERROR.getCode(), "系统内部错误");
    }

    /**
     * 其他未知异常处理
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseResult<Object> handleException(Exception e, HttpServletRequest request) {
        log.error("未知异常：{}, 请求路径：{}", e.getMessage(), request.getRequestURI(), e);
        return ResponseResult.fail(ResultCode.SYSTEM_ERROR);
    }
}
