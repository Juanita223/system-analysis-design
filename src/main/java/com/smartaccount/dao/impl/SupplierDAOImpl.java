package com.smartaccount.dao.impl;

import com.smartaccount.dao.SupplierDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Supplier;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 供应商数据访问实现类
 */
public class SupplierDAOImpl implements SupplierDAO {

    @Override
    public int add(Supplier supplier) {
        String sql = "INSERT INTO suppliers (id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, supplier.getId());
            pstmt.setString(2, supplier.getName());
            pstmt.setString(3, supplier.getContactInfo());
            pstmt.setString(4, supplier.getAddress());
            pstmt.setString(5, supplier.getDescription());
            pstmt.setString(6, supplier.getBankAccount());
            pstmt.setString(7, supplier.getContactPerson());
            pstmt.setString(8, supplier.getEmail());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM suppliers WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Supplier supplier) {
        String sql = "UPDATE suppliers SET name = ?, contactInfo = ?, address = ?, description = ?, bankAccount = ?, contactPerson = ?, email = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, supplier.getName());
            pstmt.setString(2, supplier.getContactInfo());
            pstmt.setString(3, supplier.getAddress());
            pstmt.setString(4, supplier.getDescription());
            pstmt.setString(5, supplier.getBankAccount());
            pstmt.setString(6, supplier.getContactPerson());
            pstmt.setString(7, supplier.getEmail());
            pstmt.setString(8, supplier.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Supplier getById(String id) {
        String sql = "SELECT id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at FROM suppliers WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractSupplierFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Supplier> listAll() {
        String sql = "SELECT id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at FROM suppliers ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Supplier> suppliers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                suppliers.add(extractSupplierFromResultSet(rs));
            }

            return suppliers;

        } catch (SQLException e) {
            throw new DaoException("查询所有供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Supplier> getByNameLike(String name) {
        String sql = "SELECT id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at FROM suppliers WHERE name LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Supplier> suppliers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                suppliers.add(extractSupplierFromResultSet(rs));
            }

            return suppliers;

        } catch (SQLException e) {
            throw new DaoException("按名称模糊查询供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Supplier> getByContactPerson(String contactPerson) {
        String sql = "SELECT id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at FROM suppliers WHERE contactPerson = ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Supplier> suppliers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, contactPerson);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                suppliers.add(extractSupplierFromResultSet(rs));
            }

            return suppliers;

        } catch (SQLException e) {
            throw new DaoException("按联系人查询供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public Supplier getByEmail(String email) {
        String sql = "SELECT id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at FROM suppliers WHERE email = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractSupplierFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("按邮箱查询供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Supplier> getByContactInfoLike(String contactInfo) {
        String sql = "SELECT id, name, contactInfo, address, description, bankAccount, contactPerson, email, created_at, updated_at FROM suppliers WHERE contactInfo LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Supplier> suppliers = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + contactInfo + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                suppliers.add(extractSupplierFromResultSet(rs));
            }

            return suppliers;

        } catch (SQLException e) {
            throw new DaoException("按联系方式模糊查询供应商失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM suppliers WHERE id = ?";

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
            throw new DaoException("检查供应商ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM suppliers WHERE email = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            return false;

        } catch (SQLException e) {
            throw new DaoException("检查供应商邮箱是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM suppliers";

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
            throw new DaoException("统计供应商总数失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Supplier对象
     */
    private Supplier extractSupplierFromResultSet(ResultSet rs) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setId(rs.getString("id"));
        supplier.setName(rs.getString("name"));
        supplier.setContactInfo(rs.getString("contactInfo"));
        supplier.setAddress(rs.getString("address"));
        supplier.setDescription(rs.getString("description"));
        supplier.setBankAccount(rs.getString("bankAccount"));
        supplier.setContactPerson(rs.getString("contactPerson"));
        supplier.setEmail(rs.getString("email"));
        supplier.setCreatedAt(rs.getTimestamp("created_at"));
        supplier.setUpdatedAt(rs.getTimestamp("updated_at"));
        return supplier;
    }
}