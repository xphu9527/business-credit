package com.lesheng.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lesheng.bean.ErrorMsg;
import com.lesheng.enums.ErrorCodeEnum;
import com.lesheng.exception.ErrorCodeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * 公共基础类
 *
 * @author xphu
 * @version 1.0
 * @date 2023/11/14
 * @company lesheng.com
 **/
@Slf4j
public class BaseController {
    @ExceptionHandler()
    @ResponseBody
    public Object handleException(Exception e) {
        log.error("", e);
        StringBuilder errorCode = new StringBuilder();
        if (e instanceof ErrorCodeException) {
            ErrorCodeException errorcodeException = (ErrorCodeException) e;
            errorCode.append(errorcodeException.getErrcode());
            String errorMessage = errorcodeException.getMessage();
            return new ErrorMsg(errorCode.toString(), errorcodeException.getMessage(errorMessage),
                    errorcodeException.getArgs());
        } else if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            BindingResult bindingResult = ex.getBindingResult();
            String message = null;
            if (bindingResult.hasErrors()) {
                FieldError fieldError = bindingResult.getFieldError();
                if (fieldError != null) {
                    message = fieldError.getDefaultMessage();
                }
            }
            return new ErrorMsg(ErrorCodeEnum.PARAM_VALIDATE_FAILED.code(), message);
        } else if (e instanceof HttpMessageNotReadableException) {
            return new ErrorMsg(ErrorCodeEnum.PARAM_TYPE_ERROR.code(), ErrorCodeEnum.PARAM_TYPE_ERROR.msg());
        }
        return new ErrorMsg(ErrorCodeEnum.FAILED.code(),
                ErrorCodeEnum.FAILED.msg());
    }

    /**
     * mybatis-plus返回处理
     *
     * @param pageInfo
     * @return
     */
    protected Map<String, Object> getDataTable(IPage<?> pageInfo) {
        Map<String, Object> data = new HashMap<>(2);
        data.put("rows", pageInfo.getRecords());
        data.put("total", pageInfo.getTotal());
        return data;
    }

    protected HttpServletRequest getRequest() {
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
    }
}
