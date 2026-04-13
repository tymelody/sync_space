package com.syncspace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syncspace.entity.Room;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface RoomMapper extends BaseMapper<Room> {

    @Select("SELECT host_id FROM room WHERE id = #{id} AND status = 1")
    Long selectHostIdByActiveRoom(@Param("id") Long id);
}
