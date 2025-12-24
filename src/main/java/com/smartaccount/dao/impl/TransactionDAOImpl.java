package com.smartaccount.dao.impl;

import com.smartaccount.dao.TransactionDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Transaction;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 交易数据访问实现类
 */
public class TransactionDAOImpl implements TransactionDAO {

    @Override
    public int add(Transaction transaction) {
        String sql = "INSERT INTO transactions (id, description, date, paymentDate, status, bookId, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, transaction.getId());
            pstmt.setString(2, transaction.getDescription());
            pstmt.setTimestamp(3, new Timestamp(transaction.getDate().getTime()));
            pstmt.setTimestamp(4, transaction.getPaymentDate() != null ?
                new Timestamp(transaction.getPaymentDate().getTime()) : null);
            pstmt.setString(5, transaction.getStatus());
            pstmt.setString(6, transaction.getBookId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM transactions WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Transaction transaction) {
        String sql = "UPDATE transactions SET description = ?, date = ?, paymentDate = ?, status = ?, bookId = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, transaction.getDescription());
            pstmt.setTimestamp(2, new Timestamp(transaction.getDate().getTime()));
            pstmt.setTimestamp(3, transaction.getPaymentDate() != null ?
                new Timestamp(transaction.getPaymentDate().getTime()) : null);
            pstmt.setString(4, transaction.getStatus());
            pstmt.setString(5, transaction.getBookId());
            pstmt.setString(6, transaction.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Transaction getById(String id) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at FROM transactions WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractTransactionFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> listAll() {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at FROM transactions ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("查询所有交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> listByBookIdAndDate(String bookId, Date startDate, Date endDate) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at " +
                    "FROM transactions WHERE bookId = ? AND date BETWEEN ? AND ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bookId);
            pstmt.setTimestamp(2, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(3, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("按账簿ID和日期查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> listByBookId(String bookId) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at " +
                    "FROM transactions WHERE bookId = ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bookId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("按账簿ID查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> listByStatus(String status) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at " +
                    "FROM transactions WHERE status = ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("按状态查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> listByBookIdAndStatus(String bookId, String status) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at " +
                    "FROM transactions WHERE bookId = ? AND status = ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bookId);
            pstmt.setString(2, status);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("按账簿ID和状态查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> listByDateRange(Date startDate, Date endDate) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at " +
                    "FROM transactions WHERE date BETWEEN ? AND ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("按日期范围查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Transaction> getByDescriptionLike(String description) {
        String sql = "SELECT id, description, date, paymentDate, status, bookId, created_at, updated_at " +
                    "FROM transactions WHERE description LIKE ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Transaction> transactions = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + description + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new DaoException("按描述模糊查询交易失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE id = ?";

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
            throw new DaoException("检查交易ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByBookId(String bookId) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE bookId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bookId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("统计账簿交易数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE status = ?";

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
            throw new DaoException("按状态统计交易数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Transaction对象
     */
    private Transaction extractTransactionFromResultSet(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getString("id"));
        transaction.setDescription(rs.getString("description"));
        transaction.setDate(rs.getTimestamp("date"));
        transaction.setPaymentDate(rs.getTimestamp("paymentDate"));
        transaction.setStatus(rs.getString("status"));
        transaction.setBookId(rs.getString("bookId"));
        transaction.setCreatedAt(rs.getTimestamp("created_at"));
        transaction.setUpdatedAt(rs.getTimestamp("updated_at"));
        return transaction;
    }
}