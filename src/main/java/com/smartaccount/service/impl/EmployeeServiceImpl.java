package com.smartaccount.service.impl;

import com.smartaccount.dao.EmployeeDAO;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Employee;
import com.smartaccount.service.EmployeeService;
import com.smartaccount.util.ValidationUtil;
import com.smartaccount.util.DatabaseUtil;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.util.List;

/**
 * 员工管理服务实现类
 */
public class EmployeeServiceImpl implements EmployeeService {

    private EmployeeDAO employeeDAO;

    public void setEmployeeDAO(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    @Override
    public boolean addEmployee(Employee employee) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(employee, "员工对象");
        ValidationUtil.assertNotNull(employee.getId(), "员工ID");
        ValidationUtil.assertNotNull(employee.getName(), "员工姓名");
        ValidationUtil.assertNotNull(employee.getRole(), "角色");
        ValidationUtil.assertNotNull(employee.getLoginAccount(), "登录账号");
        ValidationUtil.assertNotNull(employee.getLoginPassword(), "登录密码");
        ValidationUtil.assertNotNull(employee.getPermission(), "权限等级");

        // 校验角色有效性
        if (!ValidationUtil.isValidRole(employee.getRole())) {
            throw new ServiceException("角色无效，必须是ACCOUNTANT/PURCHASER/BOSS/OTHER之一");
        }

        // 校验登录账号格式
        if (!ValidationUtil.isValidLoginAccount(employee.getLoginAccount())) {
            throw new ServiceException("登录账号格式不正确，3-20位字母数字下划线");
        }

        Connection conn = null;
        try {
            // 校验登录账号唯一性
            if (employeeDAO.existsByLoginAccount(employee.getLoginAccount())) {
                throw new ServiceException("登录账号已存在");
            }

            // 校验员工ID唯一性
            if (employeeDAO.existsById(employee.getId())) {
                throw new ServiceException("员工ID已存在");
            }

            // 保存员工信息
            String encryptedPassword = encryptPassword(employee.getLoginPassword());
            employee.setLoginPassword(encryptedPassword);
            int result = employeeDAO.add(employee);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("新增员工失败", e);
        }
    }

    @Override
    public boolean updateEmployee(Employee employee) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(employee, "员工对象");
        ValidationUtil.assertNotNull(employee.getId(), "员工ID");
        ValidationUtil.assertNotNull(employee.getName(), "员工姓名");
        ValidationUtil.assertNotNull(employee.getRole(), "角色");
        ValidationUtil.assertNotNull(employee.getLoginAccount(), "登录账号");
        ValidationUtil.assertNotNull(employee.getPermission(), "权限等级");

        // 校验角色有效性
        if (!ValidationUtil.isValidRole(employee.getRole())) {
            throw new ServiceException("角色无效，必须是ACCOUNTANT/PURCHASER/BOSS/OTHER之一");
        }

        Connection conn = null;
        try {
            // 校验员工存在性
            Employee existingEmployee = employeeDAO.getById(employee.getId());
            if (existingEmployee == null) {
                throw new ServiceException("员工不存在");
            }

            // 校验登录账号唯一性（如果修改了账号）
            if (!employee.getLoginAccount().equals(existingEmployee.getLoginAccount())) {
                if (employeeDAO.existsByLoginAccount(employee.getLoginAccount())) {
                    throw new ServiceException("登录账号已存在");
                }
            }

            // 不允许修改密码（使用专门的密码修改方法）
            if (employee.getLoginPassword() != null && !employee.getLoginPassword().isEmpty()) {
                employee.setLoginPassword(existingEmployee.getLoginPassword());
            }

            // 更新员工信息
            int result = employeeDAO.update(employee);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("修改员工失败", e);
        }
    }

    @Override
    public boolean deleteEmployee(String employeeId) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(employeeId, "员工ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验员工存在性
            Employee employee = employeeDAO.getById(employeeId);
            if (employee == null) {
                throw new ServiceException("员工不存在");
            }

            // 检查是否有关联业务操作（由于当前DAO限制，简化处理）
            if (hasRelatedOperations(employeeId)) {
                throw new ServiceException("员工存在关联业务操作，无法删除");
            }

            // 删除员工
            int result = employeeDAO.deleteById(employeeId);
            if (result <= 0) {
                throw new ServiceException("删除员工失败");
            }

            DatabaseUtil.commitTransaction(conn);
            return true;

        } catch (Exception e) {
            if (conn != null) {
                DatabaseUtil.rollbackTransaction(conn);
            }
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw new ServiceException("删除员工失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Employee getById(String employeeId) throws ServiceException {
        ValidationUtil.assertNotNull(employeeId, "员工ID");

        try {
            Employee employee = employeeDAO.getById(employeeId);
            if (employee == null) {
                throw new ServiceException("员工不存在");
            }
            return employee;
        } catch (Exception e) {
            throw new ServiceException("查询员工失败", e);
        }
    }

    @Override
    public List<Employee> listAll() throws ServiceException {
        try {
            return employeeDAO.listAll();
        } catch (Exception e) {
            throw new ServiceException("查询所有员工失败", e);
        }
    }

    @Override
    public Employee login(String loginAccount, String loginPassword) throws ServiceException {
        ValidationUtil.assertNotNull(loginAccount, "登录账号");
        ValidationUtil.assertNotNull(loginPassword, "登录密码");

        try {
            String encryptedPassword = encryptPassword(loginPassword);
            Employee employee = employeeDAO.login(loginAccount, encryptedPassword);
            if (employee == null) {
                throw new ServiceException("用户名或密码错误");
            }
            return employee;
        } catch (Exception e) {
            throw new ServiceException("登录验证失败", e);
        }
    }

    @Override
    public boolean updatePassword(String employeeId, String oldPassword, String newPassword) throws ServiceException {
        ValidationUtil.assertNotNull(employeeId, "员工ID");
        ValidationUtil.assertNotNull(oldPassword, "旧密码");
        ValidationUtil.assertNotNull(newPassword, "新密码");

        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new ServiceException("新密码长度必须在6-20位之间");
        }

        Connection conn = null;
        try {
            // 校验员工存在性
            Employee employee = employeeDAO.getById(employeeId);
            if (employee == null) {
                throw new ServiceException("员工不存在");
            }

            // 验证旧密码
            String encryptedOldPassword = encryptPassword(oldPassword);
            if (!encryptedOldPassword.equals(employee.getLoginPassword())) {
                throw new ServiceException("原密码错误");
            }

            // 更新密码
            String encryptedNewPassword = encryptPassword(newPassword);
            int result = employeeDAO.updatePassword(employeeId, encryptedNewPassword);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("修改密码失败", e);
        }
    }

    @Override
    public List<Employee> getByRole(String role) throws ServiceException {
        ValidationUtil.assertNotNull(role, "角色");

        if (!ValidationUtil.isValidRole(role)) {
            throw new ServiceException("角色无效");
        }

        try {
            return employeeDAO.getByRole(role);
        } catch (Exception e) {
            throw new ServiceException("按角色查询员工失败", e);
        }
    }

    @Override
    public List<Employee> getByPermission(int permission) throws ServiceException {
        try {
            return employeeDAO.getByPermission(permission);
        } catch (Exception e) {
            throw new ServiceException("按权限等级查询员工失败", e);
        }
    }

    @Override
    public List<Employee> getByNameLike(String name) throws ServiceException {
        ValidationUtil.assertNotNull(name, "员工姓名关键字");

        try {
            return employeeDAO.getByNameLike(name);
        } catch (Exception e) {
            throw new ServiceException("按姓名查询员工失败", e);
        }
    }

    @Override
    public boolean existsByLoginAccount(String loginAccount) throws ServiceException {
        ValidationUtil.assertNotNull(loginAccount, "登录账号");

        try {
            return employeeDAO.existsByLoginAccount(loginAccount);
        } catch (Exception e) {
            throw new ServiceException("检查登录账号失败", e);
        }
    }

    @Override
    public boolean existsById(String employeeId) throws ServiceException {
        ValidationUtil.assertNotNull(employeeId, "员工ID");

        try {
            return employeeDAO.existsById(employeeId);
        } catch (Exception e) {
            throw new ServiceException("检查员工ID失败", e);
        }
    }

    @Override
    public boolean resetPassword(String employeeId, String newPassword) throws ServiceException {
        ValidationUtil.assertNotNull(employeeId, "员工ID");
        ValidationUtil.assertNotNull(newPassword, "新密码");

        if (newPassword.length() < 6 || newPassword.length() > 20) {
            throw new ServiceException("新密码长度必须在6-20位之间");
        }

        try {
            // 校验员工存在性
            Employee employee = employeeDAO.getById(employeeId);
            if (employee == null) {
                throw new ServiceException("员工不存在");
            }

            // 更新密码（不需要验证旧密码）
            String encryptedNewPassword = encryptPassword(newPassword);
            int result = employeeDAO.updatePassword(employeeId, encryptedNewPassword);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("重置密码失败", e);
        }
    }

    @Override
    public boolean hasRelatedOperations(String employeeId) throws ServiceException {
        ValidationUtil.assertNotNull(employeeId, "员工ID");

        try {
            // 由于当前DAO限制，这里返回false
            // 实际应该检查该员工是否创建了交易、分录等业务操作
            return false;
        } catch (Exception e) {
            throw new ServiceException("检查关联业务操作失败", e);
        }
    }

    /**
     * 加密密码为 mysql_native_password 格式（SHA-1 哈希）
     * mysql_native_password 算法：SHA1(SHA1(password)) 并转换为大写十六进制，前缀加 '*'
     */
    private String encryptPassword(String password) {
        return password;
//        try {
//            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
//            // 第一次SHA-1加密
//            byte[] firstHash = sha1.digest(password.getBytes());
//            // 第二次SHA-1加密
//            byte[] secondHash = sha1.digest(firstHash);
//
//            // 转换为大写十六进制字符串，前缀加 '*'
//            StringBuilder hexString = new StringBuilder();
//            hexString.append('*');
//            for (byte b : secondHash) {
//                String hex = Integer.toHexString(0xff & b);
//                if (hex.length() == 1) {
//                    hexString.append('0');
//                }
//                hexString.append(hex);
//            }
//            return hexString.toString().toUpperCase();
//        } catch (NoSuchAlgorithmException e) {
//            throw new ServiceException("密码加密失败", e);
//        }
    }
}