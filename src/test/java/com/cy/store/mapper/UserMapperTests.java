package com.cy.store.mapper;

import com.cy.store.entity.User;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;

@SpringBootTest
@RunWith(SpringRunner.class)
public class UserMapperTests {
    @Autowired
    private UserMapper userMapper;
    @Test
    public void insert() {
        User user=new User();
        user.setUsername("test_"+System.currentTimeMillis());
        user.setPassword("123456");
        Integer rows=userMapper.insert(user);
        System.out.println(rows);
    }
    @Test
    public void findByUsername() {
        User user=userMapper.findByUsername("test1");
        System.out.println(user);
    }
    @Test
    public  void  updatePasswordByUid(){
        userMapper.updatePasswordByUid(5,"123","管理员",new Date());
    }
    @Test
    public void  finByUid(){
        userMapper.findByUid(3);

    }
    @Test
    public void updateInfoByUid(){
        User user=new User();
        user.setUid(6);
        user.setPhone("195679890");
        user.setEmail("test002@qq.com");
        user.setGender(1);
        userMapper.updateInfoByUid(user);
    }
    @Test
    public void updateAvatarByUid(){
        userMapper.updateAvatarByUid(6,"/upload/avatar.png","管理员",new Date());
    }

}
