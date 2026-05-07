package com.dormitory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormitory.common.Result;
import com.dormitory.entity.Building;
import com.dormitory.service.BuildingService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingController.class);

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword) {
        logger.debug("查询宿舍楼列表: page={}, size={}, keyword={}", page, size, keyword);
        Page<Building> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Building::getName, keyword.trim());
        }
        wrapper.orderByAsc(Building::getId);
        return Result.success(buildingService.page(pageParam, wrapper));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        List<Building> buildings = buildingService.list(
            new LambdaQueryWrapper<Building>().orderByAsc(Building::getId)
        );
        return Result.success(buildings);
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        Building building = buildingService.getById(id);
        if (building == null) {
            return Result.error("宿舍楼不存在");
        }
        return Result.success(building);
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody Building building) {
        logger.info("创建宿舍楼: {}", building.getName());
        buildingService.save(building);
        return Result.success("创建成功", building);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody Building building) {
        Building existing = buildingService.getById(id);
        if (existing == null) {
            return Result.error("宿舍楼不存在");
        }
        building.setId(id);
        buildingService.updateById(building);
        logger.info("更新宿舍楼ID={}", id);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Building existing = buildingService.getById(id);
        if (existing == null) {
            return Result.error("宿舍楼不存在");
        }
        if (buildingService.hasRooms(id)) {
            return Result.error("该宿舍楼下有房间，无法删除");
        }
        buildingService.removeById(id);
        logger.info("删除宿舍楼ID={}", id);
        return Result.success("删除成功");
    }
}
