package com.dormitory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("building")
public class Building {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "楼栋名称不能为空")
    private String name;

    @NotNull(message = "总楼层数不能为空")
    @Min(value = 1, message = "楼层数至少为1")
    private Integer totalFloors;

    private String description;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
