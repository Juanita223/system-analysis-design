package com.smartaccount.dao.impl;

import com.smartaccount.dao.TaxDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Tax;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 税种数据访问实现类
 */
public class TaxDAOImpl implements TaxDAO {

    @Override
    public int add(Tax tax) {
        String sql = "INSERT INTO taxes (id, name, taxRate, date, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, tax.getId());
            pstmt.setString(2, tax.getName());
            pstmt.setFloat(3, tax.getTaxRate());
            pstmt.setTimestamp(4, new Timestamp(tax.getDate().getTime()));

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM taxes WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Tax tax) {
        String sql = "UPDATE taxes SET name = ?, taxRate = ?, date = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, tax.getName());
            pstmt.setFloat(2, tax.getTaxRate());
            pstmt.setTimestamp(3, new Timestamp(tax.getDate().getTime()));
            pstmt.setString(4, tax.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Tax getById(String id) {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractTaxFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Tax> listAll() {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Tax> taxes = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                taxes.add(extractTaxFromResultSet(rs));
            }

            return taxes;

        } catch (SQLException e) {
            throw new DaoException("查询所有税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Tax> getByTaxRate(float taxRate) {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes WHERE taxRate = ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Tax> taxes = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setFloat(1, taxRate);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                taxes.add(extractTaxFromResultSet(rs));
            }

            return taxes;

        } catch (SQLException e) {
            throw new DaoException("按税率查询税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Tax> getByNameLike(String name) {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes WHERE name LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Tax> taxes = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                taxes.add(extractTaxFromResultSet(rs));
            }

            return taxes;

        } catch (SQLException e) {
            throw new DaoException("按名称模糊查询税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Tax> getEffectiveByDate(Date date) {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes WHERE date <= ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Tax> taxes = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(date.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                taxes.add(extractTaxFromResultSet(rs));
            }

            return taxes;

        } catch (SQLException e) {
            throw new DaoException("按生效日期查询税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public Tax getByName(String name) {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes WHERE name = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractTaxFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("按名称查询税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM taxes WHERE id = ?";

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
            throw new DaoException("检查税种ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM taxes WHERE name = ?";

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
            throw new DaoException("检查税种名称是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Tax> getEffectiveTaxes() {
        String sql = "SELECT id, name, taxRate, date, created_at, updated_at FROM taxes WHERE date <= NOW() ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Tax> taxes = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                taxes.add(extractTaxFromResultSet(rs));
            }

            return taxes;

        } catch (SQLException e) {
            throw new DaoException("查询当前有效税种失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Tax对象
     */
    private Tax extractTaxFromResultSet(ResultSet rs) throws SQLException {
        Tax tax = new Tax();
        tax.setId(rs.getString("id"));
        tax.setName(rs.getString("name"));
        tax.setTaxRate(rs.getFloat("taxRate"));
        tax.setDate(rs.getTimestamp("date"));
        tax.setCreatedAt(rs.getTimestamp("created_at"));
        tax.setUpdatedAt(rs.getTimestamp("updated_at"));
        return tax;
    }
}