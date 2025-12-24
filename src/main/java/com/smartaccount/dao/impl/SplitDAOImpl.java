package com.smartaccount.dao.impl;

import com.smartaccount.dao.SplitDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Split;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 交易分录数据访问实现类
 */
public class SplitDAOImpl implements SplitDAO {

    @Override
    public int add(Split split) {
        String sql = "INSERT INTO splits (id, transactionId, accountId, quantity, price, tax, amount, direction, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, split.getId());
            pstmt.setString(2, split.getTransactionId());
            pstmt.setString(3, split.getAccountId());
            pstmt.setInt(4, split.getQuantity());
            pstmt.setFloat(5, split.getPrice());
            pstmt.setFloat(6, split.getTax());
            pstmt.setFloat(7, split.getAmount());
            pstmt.setString(8, split.getDirection());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM splits WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Split split) {
        String sql = "UPDATE splits SET transactionId = ?, accountId = ?, quantity = ?, price = ?, tax = ?, amount = ?, direction = ? WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, split.getTransactionId());
            pstmt.setString(2, split.getAccountId());
            pstmt.setInt(3, split.getQuantity());
            pstmt.setFloat(4, split.getPrice());
            pstmt.setFloat(5, split.getTax());
            pstmt.setFloat(6, split.getAmount());
            pstmt.setString(7, split.getDirection());
            pstmt.setString(8, split.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Split getById(String id) {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractSplitFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Split> listAll() {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits ORDER BY transactionId, id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Split> splits = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                splits.add(extractSplitFromResultSet(rs));
            }

            return splits;

        } catch (SQLException e) {
            throw new DaoException("查询所有分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Split> listByTransactionId(String transactionId) {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits WHERE transactionId = ? ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Split> splits = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                splits.add(extractSplitFromResultSet(rs));
            }

            return splits;

        } catch (SQLException e) {
            throw new DaoException("按交易ID查询分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Split> listByAccountId(String accountId) {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits WHERE accountId = ? ORDER BY created_at DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Split> splits = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accountId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                splits.add(extractSplitFromResultSet(rs));
            }

            return splits;

        } catch (SQLException e) {
            throw new DaoException("按账户ID查询分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Split> listByDirection(String direction) {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits WHERE direction = ? ORDER BY created_at DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Split> splits = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, direction);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                splits.add(extractSplitFromResultSet(rs));
            }

            return splits;

        } catch (SQLException e) {
            throw new DaoException("按借贷方向查询分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Split> listByTransactionIdAndDirection(String transactionId, String direction) {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits WHERE transactionId = ? AND direction = ? ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Split> splits = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            pstmt.setString(2, direction);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                splits.add(extractSplitFromResultSet(rs));
            }

            return splits;

        } catch (SQLException e) {
            throw new DaoException("按交易ID和借贷方向查询分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Split> listByAccountIdAndTransactionId(String accountId, String transactionId) {
        String sql = "SELECT id, transactionId, accountId, quantity, price, tax, amount, direction, created_at FROM splits WHERE accountId = ? AND transactionId = ? ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Split> splits = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accountId);
            pstmt.setString(2, transactionId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                splits.add(extractSplitFromResultSet(rs));
            }

            return splits;

        } catch (SQLException e) {
            throw new DaoException("按账户ID和交易ID查询分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public double sumDebitAmountByTransactionId(String transactionId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) as total FROM splits WHERE transactionId = ? AND direction = 'debit'";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

            return 0.0;

        } catch (SQLException e) {
            throw new DaoException("计算指定交易的借方总金额失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public double sumCreditAmountByTransactionId(String transactionId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) as total FROM splits WHERE transactionId = ? AND direction = 'credit'";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

            return 0.0;

        } catch (SQLException e) {
            throw new DaoException("计算指定交易的贷方总金额失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public double sumByAccountId(String accountId, Date date) {
        return 0;
    }

    @Override
    public double sumByAccountId(String accountId) {
        return 0;
    }

    @Override
    public double sumAmountByAccountIdAndDirection(String accountId, String direction) {
        String sql = "SELECT COALESCE(SUM(amount), 0) as total FROM splits WHERE accountId = ? AND direction = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, accountId);
            pstmt.setString(2, direction);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

            return 0.0;

        } catch (SQLException e) {
            throw new DaoException("计算账户总金额失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM splits WHERE id = ?";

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
            throw new DaoException("检查分录ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByTransactionId(String transactionId) {
        String sql = "SELECT COUNT(*) FROM splits WHERE transactionId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("统计交易分录数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int deleteByTransactionId(String transactionId) {
        String sql = "DELETE FROM splits WHERE transactionId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, transactionId);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除指定交易的分录失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public void save(Split split) throws DaoException {

    }

    /**
     * 从ResultSet中提取Split对象
     */
    private Split extractSplitFromResultSet(ResultSet rs) throws SQLException {
        Split split = new Split();
        split.setId(rs.getString("id"));
        split.setTransactionId(rs.getString("transactionId"));
        split.setAccountId(rs.getString("accountId"));
        split.setQuantity(rs.getInt("quantity"));
        split.setPrice(rs.getFloat("price"));
        split.setTax(rs.getFloat("tax"));
        split.setAmount(rs.getFloat("amount"));
        split.setDirection(rs.getString("direction"));
        split.setCreatedAt(rs.getTimestamp("created_at"));
        return split;
    }
}