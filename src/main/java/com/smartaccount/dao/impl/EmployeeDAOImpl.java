package com.smartaccount.dao.impl;

import com.smartaccount.dao.EmployeeDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Employee;
import com.smartaccount.util.DatabaseUtil;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 员工数据访问实现类
 */
public class EmployeeDAOImpl implements EmployeeDAO {

    @Override
    public int add(Employee employee) {
        String sql = "INSERT INTO employees (id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, employee.getId());
            pstmt.setString(2, employee.getName());
            pstmt.setString(3, employee.getRole());
            pstmt.setString(4, employee.getLoginAccount());
            pstmt.setString(5, employee.getLoginPassword());
            pstmt.setString(6, employee.getContactInfo());
            pstmt.setInt(7, employee.getPermission());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM employees WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Employee employee) {
        String sql = "UPDATE employees SET name = ?, role = ?, loginAccount = ?, contactInfo = ?, permission = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getRole());
            pstmt.setString(3, employee.getLoginAccount());
            pstmt.setString(4, employee.getContactInfo());
            pstmt.setInt(5, employee.getPermission());
            pstmt.setString(6, employee.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Employee getById(String id) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractEmployeeFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Employee> listAll() {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }

            return employees;

        } catch (SQLException e) {
            throw new DaoException("查询所有员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public Employee getByLoginAccount(String loginAccount) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE loginAccount = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginAccount);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractEmployeeFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("按登录账号查询员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Employee> getByRole(String role) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE role = ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, role);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }

            return employees;

        } catch (SQLException e) {
            throw new DaoException("按角色查询员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Employee> getByPermission(int permission) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE permission = ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, permission);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }

            return employees;

        } catch (SQLException e) {
            throw new DaoException("按权限等级查询员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Employee> getByNameLike(String name) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE name LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }

            return employees;

        } catch (SQLException e) {
            throw new DaoException("按姓名模糊查询员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Employee> getByContactInfoLike(String contactInfo) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE contactInfo LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Employee> employees = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + contactInfo + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                employees.add(extractEmployeeFromResultSet(rs));
            }

            return employees;

        } catch (SQLException e) {
            throw new DaoException("按联系方式模糊查询员工失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsByLoginAccount(String loginAccount) {
        String sql = "SELECT COUNT(*) FROM employees WHERE loginAccount = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginAccount);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            return false;

        } catch (SQLException e) {
            throw new DaoException("检查登录账号是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM employees WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            return false;

        } catch (SQLException e) {
            throw new DaoException("检查员工ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByPermission(int permission) {
        String sql = "SELECT COUNT(*) FROM employees WHERE permission = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, permission);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("按权限等级统计员工数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM employees";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("统计员工总数失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public Employee login(String loginAccount, String loginPassword) {
        String sql = "SELECT id, name, role, loginAccount, loginPassword, contactInfo, permission, created_at, updated_at FROM employees WHERE loginAccount = ? AND loginPassword = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, loginAccount);
            pstmt.setString(2, loginPassword);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractEmployeeFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("登录验证失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int updatePassword(String id, String newPassword) {
        String sql = "UPDATE employees SET loginPassword = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, newPassword);
            pstmt.setString(2, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新员工密码失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    /**
     * 从ResultSet中提取Employee对象
     */
    private Employee extractEmployeeFromResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getString("id"));
        employee.setName(rs.getString("name"));
        employee.setRole(rs.getString("role"));
        employee.setLoginAccount(rs.getString("loginAccount"));
        employee.setLoginPassword(rs.getString("loginPassword"));
        employee.setContactInfo(rs.getString("contactInfo"));
        employee.setPermission(rs.getInt("permission"));
        employee.setCreatedAt(rs.getTimestamp("created_at"));
        employee.setUpdatedAt(rs.getTimestamp("updated_at"));
        return employee;
    }

}