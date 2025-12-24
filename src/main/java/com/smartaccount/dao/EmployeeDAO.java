package com.smartaccount.dao;

import com.smartaccount.model.Employee;

import java.util.List;

/**
 * 员工数据访问接口
 */
public interface EmployeeDAO {

    /**
     * 新增员工
     * @param employee 员工对象
     * @return 影响的行数
     */
    int add(Employee employee);

    /**
     * 按ID删除员工
     * @param id 员工ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新员工信息
     * @param employee 员工对象
     * @return 影响的行数
     */
    int update(Employee employee);

    /**
     * 按ID查询员工
     * @param id 员工ID
     * @return 员工对象，不存在返回null
     */
    Employee getById(String id);

    /**
     * 查询所有员工
     * @return 员工列表
     */
    List<Employee> listAll();

    /**
     * 按登录账号查询员工
     * @param loginAccount 登录账号
     * @return 员工对象，不存在返回null
     */
    Employee getByLoginAccount(String loginAccount);

    /**
     * 按角色查询员工
     * @param role 角色
     * @return 员工列表
     */
    List<Employee> getByRole(String role);

    /**
     * 按权限等级查询员工
     * @param permission 权限等级
     * @return 员工列表
     */
    List<Employee> getByPermission(int permission);

    /**
     * 按名称模糊查询员工
     * @param name 员工姓名关键字
     * @return 员工列表
     */
    List<Employee> getByNameLike(String name);

    /**
     * 按联系方式模糊查询员工
     * @param contactInfo 联系方式关键字
     * @return 员工列表
     */
    List<Employee> getByContactInfoLike(String contactInfo);

    /**
     * 检查登录账号是否存在
     * @param loginAccount 登录账号
     * @return 存在返回true，否则返回false
     */
    boolean existsByLoginAccount(String loginAccount);

    /**
     * 检查员工ID是否存在
     * @param id 员工ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 按权限等级统计员工数量
     * @param permission 权限等级
     * @return 员工数量
     */
    int countByPermission(int permission);

    /**
     * 统计员工总数
     * @return 员工总数
     */
    int countAll();

    /**
     * 验证登录
     * @param loginAccount 登录账号
     * @param loginPassword 登录密码
     * @return 员工对象，验证失败返回null
     */
    Employee login(String loginAccount, String loginPassword);

    /**
     * 更新员工密码
     * @param id 员工ID
     * @param newPassword 新密码
     * @return 影响的行数
     */
    int updatePassword(String id, String newPassword);
}