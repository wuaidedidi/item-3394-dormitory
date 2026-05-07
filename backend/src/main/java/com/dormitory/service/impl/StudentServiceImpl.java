package com.dormitory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dormitory.entity.Accommodation;
import com.dormitory.entity.Student;
import com.dormitory.mapper.AccommodationMapper;
import com.dormitory.mapper.StudentMapper;
import com.dormitory.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final AccommodationMapper accommodationMapper;

    public StudentServiceImpl(AccommodationMapper accommodationMapper) {
        this.accommodationMapper = accommodationMapper;
    }

    @Override
    public boolean hasAccommodations(Long studentId) {
        long count = accommodationMapper.selectCount(
            new LambdaQueryWrapper<Accommodation>()
                .eq(Accommodation::getStudentId, studentId)
                .eq(Accommodation::getStatus, 1)
        );
        logger.debug("学生ID={}共有{}条在住记录", studentId, count);
        return count > 0;
    }

    @Override
    public boolean checkStudentNoExists(String studentNo) {
        return count(new LambdaQueryWrapper<Student>().eq(Student::getStudentNo, studentNo)) > 0;
    }
}
