package com.dormitory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dormitory.entity.Building;

public interface BuildingService extends IService<Building> {

    boolean hasRooms(Long buildingId);
}
