package com.cy.store.service.impl;

import com.cy.store.entity.Address;
import com.cy.store.mapper.AddressMapper;
import com.cy.store.service.IAddressService;
import com.cy.store.service.IUserService;
import com.cy.store.service.ex.AddressCountLimitException;
import com.cy.store.service.ex.InsertException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AddressServiceImpl implements IAddressService {

    @Autowired
    private AddressMapper  addressMapper;
    @Value("${user.address.max-count}")
    private Integer maxCount;
    @Override
    public void addNewAddress(Integer uid, String username, Address address) {

        Integer i = addressMapper.countByUid(uid);
        if (i>=maxCount){
            throw new AddressCountLimitException("用户地址超出上限");

        }
        address.setUid(uid);
        Integer isDefalt=i==0?1:0;
        address.setIsDefault(isDefalt);
        address.setCreatedUser(username);
        address.setModifiedUser(username);
        address.setCreatedTime(new Date());
        address.setModifiedTime(new Date());
        Integer insert = addressMapper.insert(address);
        if (insert!=1){
            throw new InsertException("添加用户收货信息异常");

        }
    }
}
