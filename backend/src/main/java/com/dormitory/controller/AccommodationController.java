package com.dormitory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormitory.common.Result;
import com.dormitory.entity.Accommodation;
import com.dormitory.service.AccommodationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accommodations")
public class AccommodationController {

    private static final Logger logger = LoggerFactory.getLogger(AccommodationController.class);

    private final AccommodationService accommodationService;

    public AccommodationController(AccommodationService accommodationService) {
        this.accommodationService = accommodationService;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer status) {
        logger.debug("查询住宿记录: page={}, size={}, keyword={}, status={}", page, size, keyword, status);
        Page<Accommodation> pageParam = new Page<>(page, size);
        return Result.success(accommodationService.pageWithDetails(pageParam, keyword, status));
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        Accommodation accommodation = accommodationService.getById(id);
        if (accommodation == null) {
            return Result.error("住宿记录不存在");
        }
        return Result.success(accommodation);
    }

    @PostMapping
    public Result<?> checkIn(@Valid @RequestBody Accommodation accommodation) {
        logger.info("办理入住: 学生ID={}, 房间ID={}", accommodation.getStudentId(), accommodation.getRoomId());
        accommodationService.checkIn(accommodation);
        return Result.success("入住办理成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody Accommodation accommodation) {
        Accommodation existing = accommodationService.getById(id);
        if (existing == null) {
            return Result.error("住宿记录不存在");
        }
        accommodation.setId(id);
        accommodationService.updateById(accommodation);
        logger.info("更新住宿记录ID={}", id);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}/checkout")
    public Result<?> checkOut(@PathVariable Long id) {
        logger.info("办理退宿: 记录ID={}", id);
        accommodationService.checkOut(id);
        return Result.success("退宿办理成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Accommodation existing = accommodationService.getById(id);
        if (existing == null) {
            return Result.error("住宿记录不存在");
        }
        if (existing.getStatus() == 1) {
            return Result.error("该学生仍在住，请先办理退宿再删除记录");
        }
        accommodationService.removeById(id);
        logger.info("删除住宿记录ID={}", id);
        return Result.success("删除成功");
    }
}
