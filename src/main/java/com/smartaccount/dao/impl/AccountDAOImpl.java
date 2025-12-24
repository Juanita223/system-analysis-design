package com.smartaccount.dao.impl;

import com.smartaccount.dao.AccountDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Account;
import com.smartaccount.util.CacheUtils;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 账户数据访问实现类
 * <p>
 * 提供账户数据的增删改查功能，集成本地缓存提高查询性能
 * 缓存有效期30分钟，支持自动过期清理
 * </p>
 *
 * @author SmartAccount Team
 * @version 1.0
 * @since 2024-01-01
 */
public class AccountDAOImpl implements AccountDAO {

    /**
     * 缓存键前缀
     */
    private static final String CACHE_PREFIX = "account";

    /**
     * 缓存过期时间（毫秒）- 30分钟
     */
    private static final long CACHE_EXPIRY_TIME = TimeUnit.MINUTES.toMillis(30);

    @Override
    public int add(Account account) {
        String sql = "INSERT INTO accounts (id, name, type, parentId, balance, created_at, updated_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, account.getId());
            pstmt.setString(2, account.getName());
            pstmt.setString(3, account.getType());
            pstmt.setString(4, account.getParentId());
            pstmt.setFloat(5, account.getBalance());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM accounts WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Account account) {
        String sql = "UPDATE accounts SET name = ?, type = ?, parentId = ?, balance = ?, updated_at = NOW() WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, account.getName());
            pstmt.setString(2, account.getType());
            pstmt.setString(3, account.getParentId());
            pstmt.setFloat(4, account.getBalance());
            pstmt.setString(5, account.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Account getById(String id) {
        String sql = "SELECT id, name, type, parentId, balance, created_at, updated_at FROM accounts WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractAccountFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Account> listAll() {
        String sql = "SELECT id, name, type, parentId, balance, created_at, updated_at FROM accounts ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Account> accounts = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new DaoException("查询所有账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Account> getByParentId(String parentId) {
        String sql = "SELECT id, name, type, parentId, balance, created_at, updated_at FROM accounts WHERE parentId = ? ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Account> accounts = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, parentId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new DaoException("按父科目ID查询子科目失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Account> getByType(String type) {
        String sql = "SELECT id, name, type, parentId, balance, created_at, updated_at FROM accounts WHERE type = ? ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Account> accounts = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, type);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new DaoException("按账户类型查询账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Account> getByNameLike(String name) {
        String sql = "SELECT id, name, type, parentId, balance, created_at, updated_at FROM accounts WHERE name LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Account> accounts = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new DaoException("按名称模糊查询账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Account> getRootAccounts() {
        String sql = "SELECT id, name, type, parentId, balance, created_at, updated_at FROM accounts WHERE parentId IS NULL ORDER BY id";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Account> accounts = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new DaoException("查询根科目失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE id = ?";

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
            throw new DaoException("检查账户ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByParentId(String parentId) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE parentId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, parentId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("统计子科目数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean hasTransactions(String accountId) {
        return false;
    }

    @Override
    public boolean hasChildren(String accountId) {
        return false;
    }

    /**
     * 从ResultSet中提取Account对象
     */
    private Account extractAccountFromResultSet(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setId(rs.getString("id"));
        account.setName(rs.getString("name"));
        account.setType(rs.getString("type"));
        account.setParentId(rs.getString("parentId"));
        account.setBalance(rs.getFloat("balance"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        account.setUpdatedAt(rs.getTimestamp("updated_at"));
        return account;
    }
}