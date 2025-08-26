package com.cy.store;

import com.cy.store.entity.User;
import com.cy.store.mapper.UserMapper;
import com.cy.store.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;

@SpringBootTest
@MapperScan("com.cy.store.mapper")
class StoreApplicationTests {
    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoads() {
    }

    @Test
    void getConnection() throws Exception {
        System.out.println(dataSource.getConnection());
    }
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
    @Autowired
    UserServiceImpl userServiceImpl;
    @Test
    public void select() {
        User user = userServiceImpl.login("单轩", "123");
        System.out.println(user+"================================================================");
    }

}
