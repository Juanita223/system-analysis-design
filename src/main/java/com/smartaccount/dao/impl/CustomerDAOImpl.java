package com.smartaccount.dao.impl;

import com.smartaccount.dao.CustomerDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Customer;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 客户数据访问实现类
 */
public class CustomerDAOImpl implements CustomerDAO {

    @Override
    public int add(Customer customer) {
        String sql = "INSERT INTO customers (id, name, contactInfo, address, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, customer.getId());
            pstmt.setString(2, customer.getName());
            pstmt.setString(3, customer.getContactInfo());
            pstmt.setString(4, customer.getAddress());
            pstmt.setString(5, customer.getDescription());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM customers WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Customer customer) {
        String sql = "UPDATE customers SET name = ?, contactInfo = ?, address = ?, description = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getContactInfo());
            pstmt.setString(3, customer.getAddress());
            pstmt.setString(4, customer.getDescription());
            pstmt.setString(5, customer.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Customer getById(String id) {
        String sql = "SELECT id, name, contactInfo, address, description, created_at, updated_at FROM customers WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractCustomerFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Customer> listAll() {
        String sql = "SELECT id, name, contactInfo, address, description, created_at, updated_at FROM customers ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Customer> customers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomerFromResultSet(rs));
            }

            return customers;

        } catch (SQLException e) {
            throw new DaoException("查询所有客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Customer> getByNameLike(String name) {
        String sql = "SELECT id, name, contactInfo, address, description, created_at, updated_at FROM customers WHERE name LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Customer> customers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomerFromResultSet(rs));
            }

            return customers;

        } catch (SQLException e) {
            throw new DaoException("按名称模糊查询客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Customer> getByContactInfoLike(String contactInfo) {
        String sql = "SELECT id, name, contactInfo, address, description, created_at, updated_at FROM customers WHERE contactInfo LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Customer> customers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + contactInfo + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomerFromResultSet(rs));
            }

            return customers;

        } catch (SQLException e) {
            throw new DaoException("按联系方式模糊查询客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Customer> getByAddressLike(String address) {
        String sql = "SELECT id, name, contactInfo, address, description, created_at, updated_at FROM customers WHERE address LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Customer> customers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + address + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomerFromResultSet(rs));
            }

            return customers;

        } catch (SQLException e) {
            throw new DaoException("按地址模糊查询客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM customers WHERE id = ?";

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
            throw new DaoException("检查客户ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM customers WHERE name = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            return false;

        } catch (SQLException e) {
            throw new DaoException("检查客户名称是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM customers";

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
            throw new DaoException("统计客户总数失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Customer> getByDescriptionLike(String description) {
        String sql = "SELECT id, name, contactInfo, address, description, created_at, updated_at FROM customers WHERE description LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Customer> customers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + description + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                customers.add(extractCustomerFromResultSet(rs));
            }

            return customers;

        } catch (SQLException e) {
            throw new DaoException("按描述模糊查询客户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Customer对象
     */
    private Customer extractCustomerFromResultSet(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setId(rs.getString("id"));
        customer.setName(rs.getString("name"));
        customer.setContactInfo(rs.getString("contactInfo"));
        customer.setAddress(rs.getString("address"));
        customer.setDescription(rs.getString("description"));
        customer.setCreatedAt(rs.getTimestamp("created_at"));
        customer.setUpdatedAt(rs.getTimestamp("updated_at"));
        return customer;
    }
}