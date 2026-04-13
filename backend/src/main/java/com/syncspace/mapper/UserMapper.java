package com.syncspace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syncspace.dto.UserProfileStats;
import com.syncspace.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT "
            + "(SELECT COUNT(*) FROM note WHERE user_id = #{profileUserId} AND (deleted = 0 OR deleted IS NULL)) AS noteCount, "
            + "(SELECT COUNT(*) FROM follow WHERE following_id = #{profileUserId}) AS followerCount, "
            + "(SELECT COUNT(*) FROM follow WHERE follower_id = #{profileUserId}) AS followingCount, "
            + "(CASE WHEN #{viewerId} IS NULL THEN 0 ELSE "
            + "(SELECT COUNT(*) FROM follow WHERE follower_id = #{viewerId} AND following_id = #{profileUserId}) END) AS isFollowed")
    UserProfileStats selectProfileStats(@Param("profileUserId") Long profileUserId,
                                        @Param("viewerId") Long viewerId);
}
