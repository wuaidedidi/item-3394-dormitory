package com.dormitory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dormitory.entity.Accommodation;

public interface AccommodationService extends IService<Accommodation> {

    IPage<Accommodation> pageWithDetails(Page<Accommodation> page, String keyword, Integer status);

    void checkIn(Accommodation accommodation);

    void checkOut(Long id);
}
