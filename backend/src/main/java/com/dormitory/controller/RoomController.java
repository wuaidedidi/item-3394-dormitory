package com.dormitory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormitory.common.Result;
import com.dormitory.entity.Room;
import com.dormitory.service.RoomService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private static final Logger logger = LoggerFactory.getLogger(RoomController.class);

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) Long buildingId,
                          @RequestParam(required = false) String keyword) {
        logger.debug("查询房间列表: page={}, size={}, buildingId={}, keyword={}", page, size, buildingId, keyword);
        Page<Room> pageParam = new Page<>(page, size);
        return Result.success(roomService.pageWithBuilding(pageParam, buildingId, keyword));
    }

    @GetMapping("/available")
    public Result<?> listAvailable(@RequestParam(required = false) Long buildingId) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getStatus, 1);
        wrapper.apply("current_count < capacity");
        if (buildingId != null) {
            wrapper.eq(Room::getBuildingId, buildingId);
        }
        wrapper.orderByAsc(Room::getBuildingId, Room::getRoomNumber);
        List<Room> rooms = roomService.list(wrapper);
        return Result.success(rooms);
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        Room room = roomService.getById(id);
        if (room == null) {
            return Result.error("房间不存在");
        }
        return Result.success(room);
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody Room room) {
        logger.info("创建房间: 楼栋ID={}, 房间号={}", room.getBuildingId(), room.getRoomNumber());
        if (room.getCurrentCount() == null) {
            room.setCurrentCount(0);
        }
        if (room.getStatus() == null) {
            room.setStatus(1);
        }
        roomService.save(room);
        return Result.success("创建成功", room);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody Room room) {
        Room existing = roomService.getById(id);
        if (existing == null) {
            return Result.error("房间不存在");
        }
        room.setId(id);
        if (room.getCurrentCount() == null) {
            room.setCurrentCount(existing.getCurrentCount());
        }
        roomService.updateById(room);
        logger.info("更新房间ID={}", id);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Room existing = roomService.getById(id);
        if (existing == null) {
            return Result.error("房间不存在");
        }
        if (roomService.hasAccommodations(id)) {
            return Result.error("该房间有在住学生，无法删除");
        }
        roomService.deleteRoom(id);
        logger.info("删除房间ID={}", id);
        return Result.success("删除成功");
    }
}
