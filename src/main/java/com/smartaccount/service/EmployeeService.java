package com.smartaccount.service;

import com.smartaccount.model.Employee;
import com.smartaccount.exception.ServiceException;

import java.util.List;

/**
 * 员工管理服务接口
 */
public interface EmployeeService {

    /**
     * 新增员工
     * @param employee 员工对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean addEmployee(Employee employee) throws ServiceException;

    /**
     * 修改员工信息
     * @param employee 员工对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateEmployee(Employee employee) throws ServiceException;

    /**
     * 删除员工
     * @param employeeId 员工ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deleteEmployee(String employeeId) throws ServiceException;

    /**
     * 按ID查询员工
     * @param employeeId 员工ID
     * @return 员工对象
     * @throws ServiceException 业务异常
     */
    Employee getById(String employeeId) throws ServiceException;

    /**
     * 查询所有员工
     * @return 员工列表
     * @throws ServiceException 业务异常
     */
    List<Employee> listAll() throws ServiceException;

    /**
     * 员工登录验证
     * @param loginAccount 登录账号
     * @param loginPassword 登录密码
     * @return 员工对象，验证失败返回null
     * @throws ServiceException 业务异常
     */
    Employee login(String loginAccount, String loginPassword) throws ServiceException;

    /**
     * 修改员工密码
     * @param employeeId 员工ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updatePassword(String employeeId, String oldPassword, String newPassword) throws ServiceException;

    /**
     * 按角色查询员工
     * @param role 角色
     * @return 员工列表
     * @throws ServiceException 业务异常
     */
    List<Employee> getByRole(String role) throws ServiceException;

    /**
     * 按权限等级查询员工
     * @param permission 权限等级
     * @return 员工列表
     * @throws ServiceException 业务异常
     */
    List<Employee> getByPermission(int permission) throws ServiceException;

    /**
     * 按名称模糊查询员工
     * @param name 员工姓名关键字
     * @return 员工列表
     * @throws ServiceException 业务异常
     */
    List<Employee> getByNameLike(String name) throws ServiceException;

    /**
     * 检查登录账号是否存在
     * @param loginAccount 登录账号
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsByLoginAccount(String loginAccount) throws ServiceException;

    /**
     * 检查员工ID是否存在
     * @param employeeId 员工ID
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsById(String employeeId) throws ServiceException;

    /**
     * 重置员工密码
     * @param employeeId 员工ID
     * @param newPassword 新密码
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean resetPassword(String employeeId, String newPassword) throws ServiceException;

    /**
     * 检查员工是否有关联业务操作
     * @param employeeId 员工ID
     * @return 有关联业务返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean hasRelatedOperations(String employeeId) throws ServiceException;
}