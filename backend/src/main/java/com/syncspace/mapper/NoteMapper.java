package com.syncspace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syncspace.entity.Note;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface NoteMapper extends BaseMapper<Note> {

    @Update("UPDATE note SET view_count = view_count + 1 WHERE id = #{id} AND (deleted = 0 OR deleted IS NULL)")
    int incrementViewCount(@Param("id") Long id);
}
