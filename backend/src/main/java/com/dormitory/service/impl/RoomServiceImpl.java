package com.dormitory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dormitory.entity.Accommodation;
import com.dormitory.entity.Room;
import com.dormitory.mapper.AccommodationMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    private static final Logger logger = LoggerFactory.getLogger(RoomServiceImpl.class);

    private final AccommodationMapper accommodationMapper;

    public RoomServiceImpl(AccommodationMapper accommodationMapper) {
        this.accommodationMapper = accommodationMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoom(Long roomId) {
        accommodationMapper.delete(
            new LambdaQueryWrapper<Accommodation>()
                .eq(Accommodation::getRoomId, roomId)
        );
        removeById(roomId);
        logger.info("删除房间ID={}及其历史住宿记录", roomId);
    }

    @Override
    public IPage<Room> pageWithBuilding(Page<Room> page, Long buildingId, String keyword) {
        logger.debug("分页查询房间: buildingId={}, keyword={}", buildingId, keyword);
        return baseMapper.selectPageWithBuilding(page, buildingId, keyword);
    }

    @Override
    public boolean hasAccommodations(Long roomId) {
        long count = accommodationMapper.selectCount(
            new LambdaQueryWrapper<Accommodation>()
                .eq(Accommodation::getRoomId, roomId)
                .eq(Accommodation::getStatus, 1)
        );
        logger.debug("房间ID={}下共有{}条在住记录", roomId, count);
        return count > 0;
    }
}
