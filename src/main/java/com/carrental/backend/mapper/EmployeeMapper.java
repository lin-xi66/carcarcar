package com.carrental.backend.mapper;

import com.carrental.backend.entity.Employee;
import com.carrental.backend.vo.EmployeeProfileVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EmployeeMapper {

    @Select("""
        SELECT id, emp_no, name, position, phone, branch_id, status
        FROM employee
        WHERE id = #{employeeId}
          AND status = 0
        LIMIT 1
        """)
    Employee selectById(@Param("employeeId") Long employeeId);

    @Select("""
        SELECT id, emp_no, name, position, phone, branch_id, status
        FROM employee
        WHERE emp_no = #{empNo}
          AND status = 0
        LIMIT 1
        """)
    Employee selectByEmpNo(@Param("empNo") String empNo);

    @Select("""
        SELECT
            e.id          AS employee_id,
            e.emp_no,
            e.name,
            e.position,
            e.phone,
            e.branch_id,
            b.location    AS branch_location,
            e.status
        FROM employee e
        LEFT JOIN branch b ON b.id = e.branch_id
        WHERE e.status = 0
        ORDER BY e.id
        """)
    List<EmployeeProfileVO> selectAllProfiles();

    @Select("""
        SELECT
            e.id          AS employee_id,
            e.emp_no,
            e.name,
            e.position,
            e.phone,
            e.branch_id,
            b.location    AS branch_location,
            e.status
        FROM employee e
        LEFT JOIN branch b ON b.id = e.branch_id
        WHERE e.id = #{employeeId}
          AND e.status = 0
        LIMIT 1
        """)
    EmployeeProfileVO selectProfileById(@Param("employeeId") Long employeeId);

    @Insert("""
        INSERT INTO employee (emp_no, name, position, phone, branch_id, status)
        VALUES (#{empNo}, #{name}, #{position}, #{phone}, #{branchId}, #{status})
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Employee employee);

    @Update("""
        UPDATE employee
        SET name = #{name},
            position = #{position},
            phone = #{phone},
            branch_id = #{branchId}
        WHERE id = #{id}
        """)
    void updateById(Employee employee);

    @Update("""
        UPDATE employee
        SET status = 1
        WHERE id = #{id}
          AND status = 0
        """)
    void softDeleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM employee WHERE status = 0")
    Integer getTotalEmployeeCount();
}
