package com.smartaccount.dao.impl;

import com.smartaccount.dao.InvoiceDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Invoice;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 发票数据访问实现类（对应销售单功能）
 */
public class InvoiceDAOImpl implements InvoiceDAO {

    @Override
    public int add(Invoice invoice) {
        String sql = "INSERT INTO invoices (id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, invoice.getId());
            pstmt.setString(2, invoice.getCustomerId());
            pstmt.setTimestamp(3, new Timestamp(invoice.getIssueDate().getTime()));
            pstmt.setTimestamp(4, invoice.getPaymentDate() != null ?
                new Timestamp(invoice.getPaymentDate().getTime()) : null);
            pstmt.setString(5, invoice.getStatus());
            pstmt.setString(6, invoice.getTransactionId());
            pstmt.setString(7, invoice.getDescription());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM invoices WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Invoice invoice) {
        String sql = "UPDATE invoices SET customerId = ?, issueDate = ?, paymentDate = ?, status = ?, transactionId = ?, description = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, invoice.getCustomerId());
            pstmt.setTimestamp(2, new Timestamp(invoice.getIssueDate().getTime()));
            pstmt.setTimestamp(3, invoice.getPaymentDate() != null ?
                new Timestamp(invoice.getPaymentDate().getTime()) : null);
            pstmt.setString(4, invoice.getStatus());
            pstmt.setString(5, invoice.getTransactionId());
            pstmt.setString(6, invoice.getDescription());
            pstmt.setString(7, invoice.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Invoice getById(String id) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at FROM invoices WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractInvoiceFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> listAll() {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at FROM invoices ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("查询所有发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByCustomerId(String customerId) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE customerId = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按客户ID查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByCustomerIdAndStatus(String customerId, String status) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE customerId = ? AND status = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            pstmt.setString(2, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按客户ID和状态查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByStatus(String status) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE status = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按状态查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByTransactionId(String transactionId) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE transactionId = ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按交易ID查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByDateRange(Date startDate, Date endDate) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE issueDate BETWEEN ? AND ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按日期范围查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByPaymentDateRange(Date startDate, Date endDate) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE paymentDate BETWEEN ? AND ? ORDER BY paymentDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按付款日期范围查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Invoice> getByDescriptionLike(String description) {
        String sql = "SELECT id, customerId, issueDate, paymentDate, status, transactionId, description, created_at, updated_at " +
                    "FROM invoices WHERE description LIKE ? ORDER BY issueDate DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Invoice> invoices = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + description + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                invoices.add(extractInvoiceFromResultSet(rs));
            }

            return invoices;

        } catch (SQLException e) {
            throw new DaoException("按描述模糊查询发票失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM invoices WHERE id = ?";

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
            throw new DaoException("检查发票ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByCustomerId(String customerId) {
        String sql = "SELECT COUNT(*) FROM invoices WHERE customerId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("按客户ID统计发票数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM invoices WHERE status = ?";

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
            throw new DaoException("按状态统计发票数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM invoices";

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
            throw new DaoException("统计发票总数失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Invoice对象
     */
    private Invoice extractInvoiceFromResultSet(ResultSet rs) throws SQLException {
        Invoice invoice = new Invoice();
        invoice.setId(rs.getString("id"));
        invoice.setCustomerId(rs.getString("customerId"));
        invoice.setIssueDate(rs.getTimestamp("issueDate"));
        invoice.setPaymentDate(rs.getTimestamp("paymentDate"));
        invoice.setStatus(rs.getString("status"));
        invoice.setTransactionId(rs.getString("transactionId"));
        invoice.setDescription(rs.getString("description"));
        invoice.setCreatedAt(rs.getTimestamp("created_at"));
        invoice.setUpdatedAt(rs.getTimestamp("updated_at"));
        return invoice;
    }
}