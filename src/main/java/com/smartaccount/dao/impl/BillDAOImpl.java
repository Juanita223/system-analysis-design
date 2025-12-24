package com.smartaccount.dao.impl;

import com.smartaccount.dao.BillDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Bill;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 账单数据访问实现类（对应采购单功能）
 */
public class BillDAOImpl implements BillDAO {

    @Override
    public int add(Bill bill) {
        String sql = "INSERT INTO bills (id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, bill.getId());
            pstmt.setString(2, bill.getSupplierId());
            pstmt.setTimestamp(3, new Timestamp(bill.getIssueDate().getTime()));
            pstmt.setTimestamp(4, bill.getPaymentDate() != null ?
                new Timestamp(bill.getPaymentDate().getTime()) : null);
            pstmt.setString(5, bill.getStatus());
            pstmt.setString(6, bill.getTransactionId());
            pstmt.setString(7, bill.getDescription());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM bills WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Bill bill) {
        String sql = "UPDATE bills SET supplierId = ?, issueDate = ?, paymentDate = ?, status = ?, transactionId = ?, description = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, bill.getSupplierId());
            pstmt.setTimestamp(2, new Timestamp(bill.getIssueDate().getTime()));
            pstmt.setTimestamp(3, bill.getPaymentDate() != null ?
                new Timestamp(bill.getPaymentDate().getTime()) : null);
            pstmt.setString(4, bill.getStatus());
            pstmt.setString(5, bill.getTransactionId());
            pstmt.setString(6, bill.getDescription());
            pstmt.setString(7, bill.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Bill getById(String id) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at FROM bills WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractBillFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> listAll() {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at FROM bills ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("查询所有账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getBySupplierIdAndStatus(String supplierId, String status) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE supplierId = ? AND status = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, supplierId);
            pstmt.setString(2, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按供应商ID和状态查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getBySupplierId(String supplierId) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE supplierId = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, supplierId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按供应商ID查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getByStatus(String status) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE status = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按状态查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getByTransactionId(String transactionId) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE transactionId = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按交易ID查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getByDateRange(Date startDate, Date endDate) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE issueDate BETWEEN ? AND ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按日期范围查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getByPaymentDateRange(Date startDate, Date endDate) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE paymentDate BETWEEN ? AND ? ORDER BY paymentDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按付款日期范围查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Bill> getByDescriptionLike(String description) {
        String sql = "SELECT id, supplierId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM bills WHERE description LIKE ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Bill> bills = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + description + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                bills.add(extractBillFromResultSet(rs));
            }

            return bills;

        } catch (SQLException e) {
            throw new DaoException("按描述模糊查询账单失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM bills WHERE id = ?";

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
            throw new DaoException("检查账单ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countBySupplierId(String supplierId) {
        String sql = "SELECT COUNT(*) FROM bills WHERE supplierId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, supplierId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("按供应商ID统计账单数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM bills WHERE status = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("按状态统计账单数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM bills";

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
            throw new DaoException("统计账单总数失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Bill对象
     */
    private Bill extractBillFromResultSet(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setId(rs.getString("id"));
        bill.setSupplierId(rs.getString("supplierId"));
        bill.setIssueDate(rs.getTimestamp("issueDate"));
        bill.setPaymentDate(rs.getTimestamp("paymentDate"));
        bill.setStatus(rs.getString("status"));
        bill.setTransactionId(rs.getString("transactionId"));
        bill.setDescription(rs.getString("description"));
        bill.setCreatedAt(rs.getTimestamp("created_at"));
        bill.setUpdatedAt(rs.getTimestamp("updated_at"));
        return bill;
    }
}