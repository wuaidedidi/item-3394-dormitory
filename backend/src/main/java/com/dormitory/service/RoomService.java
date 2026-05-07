package com.dormitory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dormitory.entity.Room;

public interface RoomService extends IService<Room> {

    IPage<Room> pageWithBuilding(Page<Room> page, Long buildingId, String keyword);

    boolean hasAccommodations(Long roomId);

    void deleteRoom(Long roomId);
}
