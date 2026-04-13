package com.syncspace.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.syncspace.entity.User;
import com.syncspace.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Ensures README demo accounts ({@code demo} / {@code alice} with password {@code 123456})
 * match the runtime {@link PasswordEncoder}, independent of static SQL bcrypt strings.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        for (String username : List.of("demo", "alice")) {
            User u = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
            if (u == null) {
                continue;
            }
            String p = u.getPassword();
            if (p == null || !passwordEncoder.matches("123456", p)) {
                u.setPassword(passwordEncoder.encode("123456"));
                userMapper.updateById(u);
            }
        }
    }
}
