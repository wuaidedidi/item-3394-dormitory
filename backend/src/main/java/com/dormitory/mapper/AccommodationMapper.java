package com.dormitory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormitory.entity.Accommodation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AccommodationMapper extends BaseMapper<Accommodation> {

    @Select("<script>" +
            "SELECT a.*, s.name AS student_name, s.student_no, " +
            "r.room_number, b.name AS building_name " +
            "FROM accommodation a " +
            "LEFT JOIN student s ON a.student_id = s.id " +
            "LEFT JOIN room r ON a.room_id = r.id " +
            "LEFT JOIN building b ON r.building_id = b.id " +
            "<where>" +
            "  <if test='keyword != null and keyword != \"\"'>" +
            "    AND (s.name LIKE CONCAT('%', #{keyword}, '%') OR s.student_no LIKE CONCAT('%', #{keyword}, '%'))" +
            "  </if>" +
            "  <if test='status != null'> AND a.status = #{status}</if>" +
            "</where>" +
            " ORDER BY a.created_at DESC" +
            "</script>")
    IPage<Accommodation> selectPageWithDetails(Page<Accommodation> page,
                                                @Param("keyword") String keyword,
                                                @Param("status") Integer status);
}
