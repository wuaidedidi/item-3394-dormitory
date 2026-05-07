package com.dormitory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dormitory.entity.Room;
import com.dormitory.mapper.BuildingMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.entity.Building;
import com.dormitory.service.BuildingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BuildingServiceImpl extends ServiceImpl<BuildingMapper, Building> implements BuildingService {

    private static final Logger logger = LoggerFactory.getLogger(BuildingServiceImpl.class);

    private final RoomMapper roomMapper;

    public BuildingServiceImpl(RoomMapper roomMapper) {
        this.roomMapper = roomMapper;
    }

    @Override
    public boolean hasRooms(Long buildingId) {
        long count = roomMapper.selectCount(
            new LambdaQueryWrapper<Room>().eq(Room::getBuildingId, buildingId)
        );
        logger.debug("楼栋ID={}下共有{}个房间", buildingId, count);
        return count > 0;
    }
}
