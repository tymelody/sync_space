package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.syncspace.dto.LoginRequest;
import com.syncspace.dto.RegisterRequest;
import com.syncspace.dto.UserProfileStats;
import com.syncspace.dto.UserVO;
import com.syncspace.entity.Follow;
import com.syncspace.entity.User;
import com.syncspace.mapper.FollowMapper;
import com.syncspace.mapper.UserMapper;
import com.syncspace.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final FollowMapper followMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserMapper userMapper, FollowMapper followMapper,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.followMapper = followMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> register(RegisterRequest req) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname() != null ? req.getNickname() : req.getUsername());
        user.setAvatar("/files/default-avatar.png");
        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toVO(user, null));
        return result;
    }

    public Map<String, Object> login(LoginRequest req) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toVO(user, null));
        return result;
    }

    public UserVO getProfile(Long userId, Long currentUserId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return toVO(user, currentUserId);
    }

    public UserVO updateProfile(Long userId, User updates) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");

        if (updates.getNickname() != null) user.setNickname(updates.getNickname());
        if (updates.getAvatar() != null) user.setAvatar(updates.getAvatar());
        if (updates.getBio() != null) user.setBio(updates.getBio());
        if (updates.getTags() != null) user.setTags(updates.getTags());
        if (updates.getGender() != null) user.setGender(updates.getGender());

        userMapper.updateById(user);
        return toVO(user, userId);
    }

    public boolean toggleFollow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new RuntimeException("不能关注自己");
        }

        Follow existing = followMapper.selectOne(
                new LambdaQueryWrapper<Follow>()
                        .eq(Follow::getFollowerId, followerId)
                        .eq(Follow::getFollowingId, followingId));

        if (existing != null) {
            followMapper.deleteById(existing.getId());
            return false;
        } else {
            Follow follow = new Follow();
            follow.setFollowerId(followerId);
            follow.setFollowingId(followingId);
            followMapper.insert(follow);
            return true;
        }
    }

    private UserVO toVO(User user, Long currentUserId) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setBio(user.getBio());
        vo.setTags(user.getTags());
        vo.setGender(user.getGender());
        vo.setCreateTime(user.getCreateTime());

        UserProfileStats stats = userMapper.selectProfileStats(user.getId(), currentUserId);
        vo.setNoteCount(stats != null && stats.getNoteCount() != null ? stats.getNoteCount().intValue() : 0);
        vo.setFollowerCount(stats != null && stats.getFollowerCount() != null ? stats.getFollowerCount().intValue() : 0);
        vo.setFollowingCount(stats != null && stats.getFollowingCount() != null ? stats.getFollowingCount().intValue() : 0);
        vo.setIsFollowed(stats != null && stats.getIsFollowed() != null && stats.getIsFollowed() > 0);

        return vo;
    }
}
