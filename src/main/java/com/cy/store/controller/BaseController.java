package com.cy.store.controller;


import com.cy.store.controller.ex.*;
import com.cy.store.service.ex.*;
import com.cy.store.util.JsonResult;
import org.apache.tomcat.util.http.fileupload.impl.FileUploadIOException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpSession;

//异常统一处理
public class BaseController {
    public static final int OK = 200;

//    请求处理方法
    @ExceptionHandler({ServiceException.class})
    public JsonResult<Void> handleServiceException(ServiceException e){
        JsonResult<Void> result = new JsonResult<>(e);
        if (e instanceof UsernameDuplicatedException){
            result.setState(4000);
            result.setMessage("用户名被占用");
        }else if (e instanceof InsertException){
            result.setState(5000);
            result.setMessage("注册失败");
        }else if (e instanceof AddressCountLimitException) {
            result.setState(4001);
            result.setMessage("用户的收货地址超出上限");
        }else if (e instanceof UserNotFoundException){
            result.setState(5001);
            result.setMessage("用户数据不存在");
        }else if (e instanceof PasswordErrorException){
            result.setState(5002);
            result.setMessage("密码错误");
        }else if (e instanceof UpdateException){
            result.setState(5003);
            result.setMessage("更新错误");
        } else if (e instanceof FileEmptyException) {
            result.setState(6000);
        } else if (e instanceof FileSizeException) {
            result.setState(6001);
        } else if (e instanceof FileTypeException) {
            result.setState(6002);
        } else if (e instanceof FileStateException) {
            result.setState(6003);
        } else if (e instanceof FileUploadException) {
            result.setState(6004);
        }
        return result;

    }
    protected final Integer getuidFromSession(HttpSession session){
        return Integer.valueOf(session.getAttribute("uid").toString());
    }
    protected final String getUsernaemFromSession(HttpSession session){
        return session.getAttribute("username").toString();
    }
}
