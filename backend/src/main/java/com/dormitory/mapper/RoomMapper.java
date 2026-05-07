package com.dormitory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormitory.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoomMapper extends BaseMapper<Room> {

    @Select("<script>" +
            "SELECT r.*, b.name AS building_name FROM room r " +
            "LEFT JOIN building b ON r.building_id = b.id " +
            "<where>" +
            "  <if test='buildingId != null'> AND r.building_id = #{buildingId}</if>" +
            "  <if test='keyword != null and keyword != \"\"'> AND r.room_number LIKE CONCAT('%', #{keyword}, '%')</if>" +
            "</where>" +
            " ORDER BY r.building_id, r.room_number" +
            "</script>")
    IPage<Room> selectPageWithBuilding(Page<Room> page,
                                       @Param("buildingId") Long buildingId,
                                       @Param("keyword") String keyword);
}
