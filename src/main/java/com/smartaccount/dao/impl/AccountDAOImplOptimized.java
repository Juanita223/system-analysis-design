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
 * 账户数据访问实现类（优化版）
 * <p>
 * 提供账户数据的增删改查功能，集成本地缓存提高查询性能
 * 缓存有效期30分钟，支持自动过���清理和缓存失效策略
 * </p>
 *
 * @author SmartAccount Team
 * @version 2.0
 * @since 2024-01-01
 */
public class AccountDAOImplOptimized implements AccountDAO {

    /**
     * 缓存键前缀
     */
    private static final String CACHE_PREFIX = "account";

    /**
     * 缓存过期时间（毫秒）- 30分钟
     */
    private static final long CACHE_EXPIRY_TIME = TimeUnit.MINUTES.toMillis(30);

    /**
     * 生成单个账户的缓存键
     *
     * @param accountId 账户ID
     * @return 缓存键
     */
    private String generateAccountKey(String accountId) {
        return CacheUtils.getKeyWithPrefix(CACHE_PREFIX, accountId);
    }

    /**
     * 生成按类型查询的缓存键
     *
     * @param accountType 账户类型
     * @return 缓存键
     */
    private String generateTypeKey(String accountType) {
        return CacheUtils.getKeyWithPrefix(CACHE_PREFIX, "type", accountType);
    }

    /**
     * 生成按父账户ID查询的缓存键
     *
     * @param parentAccountId 父账户ID
     * @return 缓存键
     */
    private String generateParentKey(String parentAccountId) {
        return CacheUtils.getKeyWithPrefix(CACHE_PREFIX, "parent", parentAccountId);
    }

    /**
     * 生成所有账户的缓存键
     *
     * @return 缓存键
     */
    private String generateAllKey() {
        return CacheUtils.getKeyWithPrefix(CACHE_PREFIX, "all");
    }

    /**
     * 清理相关的缓存
     * <p>
     * 当账户数据发生变化时，清理所有相关的缓存项
     * </p>
     *
     * @param account 账户对象
     */
    private void clearRelatedCache(Account account) {
        // 清理单个账户缓存
        if (account.getId() != null) {
            CacheUtils.remove(generateAccountKey(account.getId()));
        }

        // 清理类型相关缓存
        if (account.getType() != null) {
            CacheUtils.remove(generateTypeKey(account.getType()));
        }

        // 清理父账户相关缓存
        if (account.getParentId() != null) {
            CacheUtils.remove(generateParentKey(account.getParentId()));
        }

        // 清理所有账户缓存
        CacheUtils.remove(generateAllKey());
    }

    @Override
    public int add(Account account) {
        if (account == null) {
            throw new DaoException("账户对象不能为空");
        }

        if (account.getId() == null || account.getId().trim().isEmpty()) {
            throw new DaoException("账户ID不能为空");
        }

        String sql = "INSERT INTO accounts (id, name, type, parent_id, balance, created_at, updated_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);

            preparedStatement.setString(1, account.getId());
            preparedStatement.setString(2, account.getName());
            preparedStatement.setString(3, account.getType());
            preparedStatement.setString(4, account.getParentId());
            preparedStatement.setFloat(5, account.getBalance());

            int affectedRows = preparedStatement.executeUpdate();

            // 清理相关缓存
            clearRelatedCache(account);

            return affectedRows;

        } catch (SQLException sqlException) {
            throw new DaoException("新增账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement);
        }
    }

    @Override
    public int deleteById(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new DaoException("账户ID不能为空");
        }

        String sql = "DELETE FROM accounts WHERE id = ?";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;

        try {
            // 先查询账户信息用于缓存清理
            Account accountToDelete = getById(accountId);

            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, accountId);

            int affectedRows = preparedStatement.executeUpdate();

            // 清理相关缓存
            if (accountToDelete != null) {
                clearRelatedCache(accountToDelete);
            }

            // 直接删除可能相关的缓存
            CacheUtils.remove(generateAccountKey(accountId));

            return affectedRows;

        } catch (SQLException sqlException) {
            throw new DaoException("删除账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement);
        }
    }

    @Override
    public int update(Account account) {
        if (account == null) {
            throw new DaoException("账户对象不能为空");
        }

        if (account.getId() == null || account.getId().trim().isEmpty()) {
            throw new DaoException("账户ID不能为空");
        }

        String sql = "UPDATE accounts SET name = ?, type = ?, parent_id = ?, balance = ?, updated_at = NOW() WHERE id = ?";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);

            preparedStatement.setString(1, account.getName());
            preparedStatement.setString(2, account.getType());
            preparedStatement.setString(3, account.getParentId());
            preparedStatement.setFloat(4, account.getBalance());
            preparedStatement.setString(5, account.getId());

            int affectedRows = preparedStatement.executeUpdate();

            // 清理相关缓存
            clearRelatedCache(account);

            return affectedRows;

        } catch (SQLException sqlException) {
            throw new DaoException("更新账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement);
        }
    }

    @Override
    public Account getById(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            return null;
        }

        String cacheKey = generateAccountKey(accountId);

        // 尝试从缓存获取
        Account cachedAccount = CacheUtils.get(cacheKey);
        if (cachedAccount != null) {
            return cachedAccount;
        }

        // 缓存未命中，从数据库查询
        String sql = "SELECT id, name, type, parent_id, balance, created_at, updated_at FROM accounts WHERE id = ?";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, accountId);

            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                Account account = mapResultSetToAccount(resultSet);

                // 存入缓存
                CacheUtils.put(cacheKey, account, CACHE_EXPIRY_TIME);

                return account;
            }

            return null;

        } catch (SQLException sqlException) {
            throw new DaoException("查询账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public List<Account> listAll() {
        String cacheKey = generateAllKey();

        // 尝试从缓存获取
        List<Account> cachedAccounts = CacheUtils.get(cacheKey);
        if (cachedAccounts != null) {
            return new ArrayList<>(cachedAccounts);
        }

        // 缓存未命中，从数据库查询
        String sql = "SELECT id, name, type, parent_id, balance, created_at, updated_at FROM accounts ORDER BY id";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            resultSet = preparedStatement.executeQuery();

            List<Account> accountList = new ArrayList<>();

            while (resultSet.next()) {
                Account account = mapResultSetToAccount(resultSet);
                accountList.add(account);
            }

            // 存入缓存
            CacheUtils.put(cacheKey, accountList, CACHE_EXPIRY_TIME);

            return accountList;

        } catch (SQLException sqlException) {
            throw new DaoException("查询所有账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public List<Account> getByType(String accountType) {
        if (accountType == null || accountType.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String cacheKey = generateTypeKey(accountType);

        // 尝试从缓存获取
        List<Account> cachedAccounts = CacheUtils.get(cacheKey);
        if (cachedAccounts != null) {
            return new ArrayList<>(cachedAccounts);
        }

        // 缓存未命中，从数据库查询
        String sql = "SELECT id, name, type, parent_id, balance, created_at, updated_at FROM accounts WHERE type = ? ORDER BY id";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, accountType);

            resultSet = preparedStatement.executeQuery();

            List<Account> accountList = new ArrayList<>();

            while (resultSet.next()) {
                Account account = mapResultSetToAccount(resultSet);
                accountList.add(account);
            }

            // 存入缓存
            CacheUtils.put(cacheKey, accountList, CACHE_EXPIRY_TIME);

            return accountList;

        } catch (SQLException sqlException) {
            throw new DaoException("按类型查询账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public List<Account> getByNameLike(String name) {
        // 生成缓存键（可基于name拼接，或直接返回数据库查询结果，因为模糊查询缓存命中率低）
        String cacheKey = generateAccountKey("nameLike:" + name);

        // 尝试从缓存获取
        List<Account> cachedAccounts = (List<Account>) CacheUtils.get(cacheKey);
        if (cachedAccounts != null) {
            return cachedAccounts;
        }

        // 缓存未命中，从数据库查询
        String sql = "SELECT id, name, type, parent_id, balance, created_at, updated_at FROM accounts WHERE name LIKE ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Account> accounts = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%"); // 模糊查询拼接%
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Account account = new Account();
                account.setId(rs.getString("id"));
                account.setName(rs.getString("name"));
                account.setType(rs.getString("type"));
                account.setParentId(rs.getString("parent_id"));
                account.setBalance(rs.getFloat("balance"));
                account.setCreatedAt(rs.getTimestamp("created_at"));
                account.setUpdatedAt(rs.getTimestamp("updated_at"));
                accounts.add(account);
            }

            // 4. 查询结果写入缓存
            CacheUtils.put(cacheKey, accounts, CACHE_EXPIRY_TIME);
        } catch (SQLException e) {
            throw new DaoException("按名称模糊查询账户失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }

        return accounts;
    }

    @Override
    public List<Account> getRootAccounts() {
        String cacheKey = CacheUtils.getKeyWithPrefix(CACHE_PREFIX, "root");

        // 尝试从缓存获取
        List<Account> cachedRootAccounts = CacheUtils.get(cacheKey);
        if (cachedRootAccounts != null) {
            return new ArrayList<>(cachedRootAccounts);
        }

        // 缓存未命中，从数据库查询parentId为null的根科目
        String sql = "SELECT id, name, type, parent_id, balance, created_at, updated_at FROM accounts WHERE parent_id IS NULL ORDER BY id";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            resultSet = preparedStatement.executeQuery();

            List<Account> rootAccounts = new ArrayList<>();
            while (resultSet.next()) {
                Account account = mapResultSetToAccount(resultSet);
                rootAccounts.add(account);
            }

            // 存入缓存
            CacheUtils.put(cacheKey, rootAccounts, CACHE_EXPIRY_TIME);

            return rootAccounts;
        } catch (SQLException sqlException) {
            throw new DaoException("查询根科目失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public List<Account> getByParentId(String parentAccountId) {
        if (parentAccountId == null || parentAccountId.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String cacheKey = generateParentKey(parentAccountId);

        // 尝试从缓存获取
        List<Account> cachedAccounts = CacheUtils.get(cacheKey);
        if (cachedAccounts != null) {
            return new ArrayList<>(cachedAccounts);
        }

        // 缓存未命中，从数据库查询
        String sql = "SELECT id, name, type, parent_id, balance, created_at, updated_at FROM accounts WHERE parent_id = ? ORDER BY id";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, parentAccountId);

            resultSet = preparedStatement.executeQuery();

            List<Account> accountList = new ArrayList<>();

            while (resultSet.next()) {
                Account account = mapResultSetToAccount(resultSet);
                accountList.add(account);
            }

            // 存入缓存
            CacheUtils.put(cacheKey, accountList, CACHE_EXPIRY_TIME);

            return accountList;

        } catch (SQLException sqlException) {
            throw new DaoException("按父账户ID查询账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }


    public long countByParentId() {
        // 对于count操作，使用较短的缓存时间
        String cacheKey = CacheUtils.getKeyWithPrefix(CACHE_PREFIX, "count");
        long shortCacheExpiry = TimeUnit.MINUTES.toMillis(5); // 5分钟缓存

        // 尝试从缓存获取
        Long cachedCount = CacheUtils.get(cacheKey);
        if (cachedCount != null) {
            return cachedCount;
        }

        String sql = "SELECT COUNT(*) FROM accounts";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                long count = resultSet.getLong(1);

                // 存入缓存（较短的有效期）
                CacheUtils.put(cacheKey, count, shortCacheExpiry);

                return count;
            }

            return 0L;

        } catch (SQLException sqlException) {
            throw new DaoException("统计账户数量失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public boolean existsById(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            return false;
        }

        // 先尝试从缓存查询
        Account cachedAccount = CacheUtils.get(generateAccountKey(accountId));
        if (cachedAccount != null) {
            return true;
        }

        String sql = "SELECT 1 FROM accounts WHERE id = ? LIMIT 1";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, accountId);

            resultSet = preparedStatement.executeQuery();

            return resultSet.next();

        } catch (SQLException sqlException) {
            throw new DaoException("检查账户是否存在失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public int countByParentId(String parentId) {
        return 0;
    }

    @Override
    public boolean hasTransactions(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            return false;
        }

        String sql = "SELECT 1 FROM splits WHERE account_id = ? LIMIT 1";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, accountId);

            resultSet = preparedStatement.executeQuery();

            return resultSet.next();

        } catch (SQLException sqlException) {
            throw new DaoException("检查账户是否有交易记录失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    @Override
    public boolean hasChildren(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            return false;
        }

        String sql = "SELECT 1 FROM accounts WHERE parent_id = ? LIMIT 1";

        Connection databaseConnection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            databaseConnection = DatabaseUtil.getConnection();
            preparedStatement = databaseConnection.prepareStatement(sql);
            preparedStatement.setString(1, accountId);

            resultSet = preparedStatement.executeQuery();

            return resultSet.next();

        } catch (SQLException sqlException) {
            throw new DaoException("检查账户是否有子账户失败", sqlException);
        } finally {
            DatabaseUtil.close(databaseConnection, preparedStatement, resultSet);
        }
    }

    /**
     * 将ResultSet映射为Account对象
     *
     * @param resultSet 数据库结果集
     * @return Account对象
     * @throws SQLException 如果数据库访问失败
     */
    private Account mapResultSetToAccount(ResultSet resultSet) throws SQLException {
        Account account = new Account();
        account.setId(resultSet.getString("id"));
        account.setName(resultSet.getString("name"));
        account.setType(resultSet.getString("type"));
        account.setParentId(resultSet.getString("parent_id"));
        account.setBalance(resultSet.getFloat("balance"));
        account.setCreatedAt(resultSet.getTimestamp("created_at"));
        account.setUpdatedAt(resultSet.getTimestamp("updated_at"));
        return account;
    }

    /**
     * 清空所有账户相关缓存
     * <p>
     * 用于系统初始化或数据重置场景
     * </p>
     */
    public void clearAllCache() {
        // 这里可以实现更精细的缓存清理策略
        // 目前简单调用clear方法清空所有缓存
        CacheUtils.clear();
    }

    /**
     * 预热缓存
     * <p>
     * 加载常用数据到缓存中，提高系统启动后的查询性能
     * </p>
     */
    public void warmUpCache() {
        try {
            // 预加载所有账户数据
            listAll();

            // 预加载各类型的账户数据
            getByType("ASSET");
            getByType("LIABILITY");
            getByType("EQUITY");
            getByType("REVENUE");
            getByType("EXPENSE");

        } catch (Exception exception) {
            // 预热失败不应该影响系统正常启动
            System.err.println("Cache warm-up failed: " + exception.getMessage());
        }
    }
}