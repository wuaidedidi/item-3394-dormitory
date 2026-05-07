package com.dormitory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dormitory.entity.Student;

public interface StudentService extends IService<Student> {

    boolean hasAccommodations(Long studentId);

    boolean checkStudentNoExists(String studentNo);
}
