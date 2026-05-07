package com.dormitory.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dormitory.entity.User;
import com.dormitory.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initAdminPassword();
    }

    private void initAdminPassword() {
        User admin = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, "admin")
        );

        if (admin == null) {
            logger.warn("未找到admin用户，正在创建默认管理员账户...");
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRealName("系统管理员");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            admin.setEmail("admin@dormitory.com");
            admin.setPhone("13800000000");
            userMapper.insert(admin);
            logger.info("默认管理员账户创建成功: admin/123456");
            return;
        }

        if (!passwordEncoder.matches("123456", admin.getPassword())) {
            logger.info("正在修复admin用户密码...");
            admin.setPassword(passwordEncoder.encode("123456"));
            userMapper.updateById(admin);
            logger.info("admin用户密码已修复为: 123456");
        } else {
            logger.info("admin用户密码验证通过");
        }
    }
}
