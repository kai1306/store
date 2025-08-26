package com.cy.store.controller;

import com.cy.store.controller.ex.*;
import com.cy.store.entity.User;
import com.cy.store.service.IUserService;
import com.cy.store.service.ex.InsertException;
import com.cy.store.service.ex.UsernameDuplicatedException;
import com.cy.store.util.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.MultipartConfigElement;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
public class UserController extends BaseController {
    @Autowired
    private IUserService userService;
    
    @RequestMapping("/reg")
    public JsonResult<Void> reg(User user) {
    userService.reg(user);
   return new JsonResult<>(OK);
}
    @RequestMapping("/login")
    public JsonResult<User> login(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpSession session) {
        User data = userService.login(username, password);
        // 登录成功后，将用户uid和username存入session
        session.setAttribute("uid", data.getUid());
        session.setAttribute("username", data.getUsername());
        return new JsonResult<>(OK, data);
    }

    @RequestMapping("change_password")
    public  JsonResult<Void>changePassword(@RequestParam("oldPassword") String oldPassword,
                                           @RequestParam("newPassword") String newPassword,
                                           HttpSession session) {
        Integer uid = getuidFromSession(session);
        String username = getUsernaemFromSession(session);
        userService.changePassword(uid,username,oldPassword,newPassword);
        return new  JsonResult<>(OK);


    }

    @RequestMapping("get_by_uid")
    public JsonResult<User>getByUid(HttpSession session) {
        User byUid = userService.getByUid(getuidFromSession(session));

        return new JsonResult<>(OK, byUid);
    }
    @RequestMapping("change_info")
    public JsonResult<Void>changeInfo(User user, HttpSession session) {
        Integer getuid = getuidFromSession(session);
        String usernaemFromSession = getUsernaemFromSession(session);
        userService.changeInfo(getuid,usernaemFromSession,user);
        return new JsonResult<>(OK);
    }

    public  static final  int AVATAR_MAX_SIZE=10*1024*1024;
    public static final List<String >AVATAR_TYPE=new ArrayList<>();
    static {
        AVATAR_TYPE.add("image/png");
        AVATAR_TYPE.add("image/gif");
        AVATAR_TYPE.add("image/bmp");
        AVATAR_TYPE.add("image/jpeg");
    }
    /**
     * MultipartFile 接口可以获取文件类型的数据（任何file）
     * @param session
     * @param file
     * @return
     */
    @RequestMapping("change_avator")
    public JsonResult<String>changeAvatar(HttpSession session,
                                           @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileEmptyException("文件为空");
        }
        if (file.getSize()>AVATAR_MAX_SIZE){
            throw new FileSizeException("文件超出限制");
        }
        String contentType=file.getContentType();
        if (!AVATAR_TYPE.contains(contentType)){
            throw  new FileTypeException("文件类型不支持");
        }
       String parent= session.getServletContext().getRealPath("upload");

        File dir=new File(parent);
        if (!dir.exists()){//检测目录是否存在
            dir.mkdirs();//创建当前目录
        }
        String originalFilename = file.getOriginalFilename();
        System.out.println("originalFilename:"+originalFilename);

        int index=originalFilename.lastIndexOf(".");
        String suffix=originalFilename.substring(index);
        String filename= UUID.randomUUID().toString().toUpperCase()+suffix;
        File dest=new File(dir,filename);
        try {
            file.transferTo(dest);//将file文件数据写入到dest中
        } catch (IOException e) {
            throw new FileUploadIOException("文件读写异常");
        }catch (FileStateException e){
            throw  new FileStateException("文件状态异常");
        }
        Integer uid=getuidFromSession(session);
        String username=getUsernaemFromSession(session);
        //返回头像路径/upload/test.png
        String avatar="/upload/"+filename;
        userService.changeAvatar(uid,avatar,username);
        return new JsonResult<>(OK, avatar);

    }



}
