package com.dormitory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormitory.common.Result;
import com.dormitory.entity.Student;
import com.dormitory.service.StudentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword) {
        logger.debug("查询学生列表: page={}, size={}, keyword={}", page, size, keyword);
        Page<Student> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Student::getName, kw)
                    .or().like(Student::getStudentNo, kw)
                    .or().like(Student::getMajor, kw));
        }
        wrapper.orderByAsc(Student::getStudentNo);
        return Result.success(studentService.page(pageParam, wrapper));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        List<Student> students = studentService.list(
            new LambdaQueryWrapper<Student>().orderByAsc(Student::getStudentNo)
        );
        return Result.success(students);
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        if (student == null) {
            return Result.error("学生不存在");
        }
        return Result.success(student);
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody Student student) {
        logger.info("创建学生: 学号={}, 姓名={}", student.getStudentNo(), student.getName());

        if (studentService.checkStudentNoExists(student.getStudentNo())) {
            return Result.error("学号'" + student.getStudentNo() + "'已存在");
        }

        if (student.getEmail() != null && !student.getEmail().isEmpty()) {
            if (!student.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return Result.error("邮箱格式不正确");
            }
        }
        if (student.getPhone() != null && !student.getPhone().isEmpty()) {
            if (!student.getPhone().matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }
        }

        studentService.save(student);
        return Result.success("创建成功", student);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody Student student) {
        Student existing = studentService.getById(id);
        if (existing == null) {
            return Result.error("学生不存在");
        }

        if (!existing.getStudentNo().equals(student.getStudentNo())) {
            if (studentService.checkStudentNoExists(student.getStudentNo())) {
                return Result.error("学号'" + student.getStudentNo() + "'已存在");
            }
        }

        if (student.getEmail() != null && !student.getEmail().isEmpty()) {
            if (!student.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return Result.error("邮箱格式不正确");
            }
        }
        if (student.getPhone() != null && !student.getPhone().isEmpty()) {
            if (!student.getPhone().matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }
        }

        student.setId(id);
        studentService.updateById(student);
        logger.info("更新学生ID={}", id);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Student existing = studentService.getById(id);
        if (existing == null) {
            return Result.error("学生不存在");
        }
        if (studentService.hasAccommodations(id)) {
            return Result.error("该学生有在住记录，无法删除，请先办理退宿");
        }
        studentService.removeById(id);
        logger.info("删除学生ID={}", id);
        return Result.success("删除成功");
    }
}
