package com.syncspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.syncspace.entity.Follow;
import com.syncspace.entity.User;
import com.syncspace.mapper.FollowMapper;
import com.syncspace.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FollowService {

    private final FollowMapper followMapper;
    private final UserMapper userMapper;

    public FollowService(FollowMapper followMapper, UserMapper userMapper) {
        this.followMapper = followMapper;
        this.userMapper = userMapper;
    }

    public void follow(Long followerId, Long followeeId) {
        if (followerId.equals(followeeId)) {
            throw new RuntimeException("不能关注自己");
        }

        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, followerId).eq(Follow::getFolloweeId, followeeId);

        if (followMapper.selectCount(wrapper).intValue() > 0) {
            followMapper.delete(wrapper);
        } else {
            Follow follow = new Follow();
            follow.setFollowerId(followerId);
            follow.setFolloweeId(followeeId);
            follow.setCreateTime(LocalDateTime.now());
            followMapper.insert(follow);
        }
    }

    public boolean isFollowing(Long followerId, Long followeeId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, followerId).eq(Follow::getFolloweeId, followeeId);
        return followMapper.selectCount(wrapper).intValue() > 0;
    }

    public List<User> getFollowers(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFolloweeId, userId);
        List<Follow> follows = followMapper.selectList(wrapper);

        return follows.stream()
            .map(f -> userMapper.selectById(f.getFollowerId()))
            .toList();
    }

    public List<User> getFollowees(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, userId);
        List<Follow> follows = followMapper.selectList(wrapper);

        return follows.stream()
            .map(f -> userMapper.selectById(f.getFolloweeId()))
            .toList();
    }

    public int getFollowerCount(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFolloweeId, userId);
        return followMapper.selectCount(wrapper).intValue();
    }

    public int getFolloweeCount(Long userId) {
        LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Follow::getFollowerId, userId);
        return followMapper.selectCount(wrapper).intValue();
    }
}
