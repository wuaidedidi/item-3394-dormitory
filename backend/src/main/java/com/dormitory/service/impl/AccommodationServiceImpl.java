package com.dormitory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dormitory.entity.Accommodation;
import com.dormitory.entity.Room;
import com.dormitory.mapper.AccommodationMapper;
import com.dormitory.mapper.RoomMapper;
import com.dormitory.service.AccommodationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AccommodationServiceImpl extends ServiceImpl<AccommodationMapper, Accommodation> implements AccommodationService {

    private static final Logger logger = LoggerFactory.getLogger(AccommodationServiceImpl.class);

    private final RoomMapper roomMapper;

    public AccommodationServiceImpl(RoomMapper roomMapper) {
        this.roomMapper = roomMapper;
    }

    @Override
    public IPage<Accommodation> pageWithDetails(Page<Accommodation> page, String keyword, Integer status) {
        logger.debug("分页查询住宿记录: keyword={}, status={}", keyword, status);
        return baseMapper.selectPageWithDetails(page, keyword, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Accommodation accommodation) {
        Room room = roomMapper.selectById(accommodation.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("房间不存在");
        }
        if (room.getStatus() == 2) {
            throw new IllegalArgumentException("该房间正在维修中，无法入住");
        }
        if (room.getCurrentCount() >= room.getCapacity()) {
            throw new IllegalArgumentException("该房间已满，无法入住");
        }

        long activeCount = count(new LambdaQueryWrapper<Accommodation>()
            .eq(Accommodation::getStudentId, accommodation.getStudentId())
            .eq(Accommodation::getStatus, 1));
        if (activeCount > 0) {
            throw new IllegalArgumentException("该学生已有在住记录，请先办理退宿");
        }

        accommodation.setStatus(1);
        save(accommodation);

        room.setCurrentCount(room.getCurrentCount() + 1);
        if (room.getCurrentCount() >= room.getCapacity()) {
            room.setStatus(0);
        }
        roomMapper.updateById(room);

        logger.info("学生ID={}成功入住房间ID={}", accommodation.getStudentId(), accommodation.getRoomId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long id) {
        Accommodation accommodation = getById(id);
        if (accommodation == null) {
            throw new IllegalArgumentException("住宿记录不存在");
        }
        if (accommodation.getStatus() == 0) {
            throw new IllegalArgumentException("该学生已退宿，无需重复操作");
        }

        accommodation.setStatus(0);
        accommodation.setCheckOutDate(LocalDate.now());
        updateById(accommodation);

        Room room = roomMapper.selectById(accommodation.getRoomId());
        if (room != null) {
            room.setCurrentCount(Math.max(0, room.getCurrentCount() - 1));
            if (room.getStatus() == 0) {
                room.setStatus(1);
            }
            roomMapper.updateById(room);
        }

        logger.info("住宿记录ID={}已退宿", id);
    }
}
