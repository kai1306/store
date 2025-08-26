package com.cy.store.service;

import com.cy.store.entity.User;
import com.cy.store.mapper.UserMapper;
import com.cy.store.service.ex.ServiceException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;

@SpringBootTest
@RunWith(SpringRunner.class)
public class UserServiceTests {
    @Autowired
   private IUserService userService;
    @Test
    public void reg() {
        try {
            User user=new User();
            user.setUsername("单轩");
            user.setPassword("123");
            userService.reg(user);
            System.out.println("ok");
        } catch (ServiceException e) {
            System.out.println(e.getClass().getSimpleName());
            System.out.println(e.getMessage());
        }
    }
    @Test
    public void changePassword() {
        userService.changePassword(5,"管理员","123","321");

    }
    @Test
    public  void getByUid(){

        System.out.println(userService.getByUid(6));
    }
    @Test
    public void changeInfo(){
        User user=new User();
        user.setPhone("19565070735");
        user.setEmail("danxuan@qq.com");
        user.setGender(0);
        userService.changeInfo(6,"管理员",user);
    }
    @Test
    public  void changeAvatar(){
        userService.changeAvatar(6,
                "/upload/test.png",
                "单轩");
    }

}
