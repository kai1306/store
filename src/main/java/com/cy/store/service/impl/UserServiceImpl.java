package com.cy.store.service.impl;

import com.cy.store.entity.User;
import com.cy.store.mapper.UserMapper;
import com.cy.store.service.IUserService;
import com.cy.store.service.ex.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.file.attribute.UserPrincipalNotFoundException;
import java.util.Date;
import java.util.UUID;

@Service
public class UserServiceImpl implements IUserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public void reg(User user) {
        String username = user.getUsername();
        User byUsername = userMapper.findByUsername(username);
        if (byUsername!=null){
            throw new UsernameDuplicatedException("用户名已存在");
        }
        //密码加密md5
        String password = user.getPassword();
        //设置盐值
        String salt= UUID.randomUUID().toString().toUpperCase();
        //密码加密
        String md5Password = getMD5Password(password, salt);
        user.setPassword(md5Password);
        user.setSalt(salt);


        user.setIsDelete(0);
        user.setCreatedUser(user.getUsername());
        user.setModifiedUser(user.getUsername());
        Date date=new Date();
        user.setCreatedTime(date);
        user.setModifiedTime(date);
        Integer insert = userMapper.insert(user);
        if (insert!=1){
            throw new InsertException("注册失败");
        }



    }

    @Override
    public User login(String username, String password) {
        User byUsername = userMapper.findByUsername(username);
        if (byUsername==null){
           throw  new UserNotFoundException("用户名不存在");
        }
        String salt = byUsername.getSalt();
        String password1 = byUsername.getPassword();
        String newpasssword = getMD5Password(password,salt);
        if (!password1.equals(newpasssword)){
            throw new PasswordErrorException("密码错误");
        }
        if (byUsername.getIsDelete()==1){
            throw new UserNotFoundException("用户不存在");
        }

        User user=new User();
        user.setUid(byUsername.getUid());
        user.setUsername(byUsername.getUsername());
        user.setAvatar(byUsername.getAvatar());
        return user;
    }

    @Override
    public void changePassword(Integer uid, String username, String oldPassword, String newPassword) {
        User result= userMapper.findByUid(uid);
        if (result==null||result.getIsDelete()==1){
            throw  new UserNotFoundException("用户不存在");
        }
        String old=getMD5Password(oldPassword,result.getSalt());
        if (!result.getPassword().equals(old)){
            throw new PasswordErrorException("密码错误");
        }
        String newmd5Password = getMD5Password(newPassword, result.getSalt());
        Integer i = userMapper.updatePasswordByUid(uid, newmd5Password, username, new Date());
        if (i!=1){
            throw new UpdateException("更新失败");

        }


    }

    @Override
    public User getByUid(Integer uid) {
        User byUid = userMapper.findByUid(uid);
        if (byUid==null||byUid.getIsDelete()==1){
            throw  new UserNotFoundException("用户不存在");
        }
        User user=new User();
        user.setUid(byUid.getUid());
        user.setUsername(byUid.getUsername());
        user.setPhone(byUid.getPhone());
        user.setEmail(byUid.getEmail());
        user.setGender(byUid.getGender());

        return user;
    }

    @Override
    public void changeInfo(Integer uid, String username, User user) {

        User user1 = userMapper.findByUid(uid);
        if (user1==null||user1.getIsDelete()==1){
            throw new UserNotFoundException("用户不存在");

        }
        user.setUid(uid);
        user.setModifiedUser(username);
        user.setModifiedTime(new Date());
        Integer i = userMapper.updateInfoByUid(user);
        if (i!=1){
            throw new UpdateException("更新错误");
        }
    }

    @Override
    public void changeAvatar(Integer uid, String avatar, String username) {
        User user1 = userMapper.findByUid(uid);
        if (user1==null||user1.getIsDelete()==1){
            throw new UserNotFoundException("用户不存在");

        }
        Integer i = userMapper.updateAvatarByUid(uid, avatar, username, new Date());
        if (i!=1){
            throw new UpdateException("更新用户头像发生异常");
        }

    }


    //    md5加密
    private String getMD5Password(String password,String salt) {
//        三次加密
       for (int i = 0; i < 3; i++) {
           password= DigestUtils.md5DigestAsHex((salt+password+salt).getBytes()).toUpperCase();
       }
        return password;
    }


}
