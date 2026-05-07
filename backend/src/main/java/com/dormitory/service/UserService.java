package com.dormitory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dormitory.entity.User;

public interface UserService extends IService<User> {

    User getByUsername(String username);

    boolean checkUsernameExists(String username);
}
