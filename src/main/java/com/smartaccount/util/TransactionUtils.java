package com.smartaccount.util;

import com.smartaccount.exception.DaoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/**
 * 事务工具类
 * <p>
 * 提供数据库事务的开启、提交、回滚等操作的封装方法
 * 确保事务操作的一致性和安全性
 * </p>
 *
 * @author SmartAccount Team
 * @version 1.0
 * @since 2024-01-01
 */
public final class TransactionUtils {

    private static final Logger logger = LogManager.getLogger(TransactionUtils.class);

    /**
     * 私有构造函数，防止实例化
     */
    private TransactionUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * 执行事务操作
     * <p>
     * 自动管理事务的开启、提交和回滚。如果在操作过程中发生异常，
     * 将自动回滚事务并重新抛出异常
     * </p>
     *
     * @param connection 数据库连接对象
     * @param operation  需要在事务中执行的操作
     * @param <T>        操作返回值的类型
     * @return 操作的返回值
     * @throws DaoException 如果数据库操作失败
     */
    public static <T> T executeInTransaction(Connection connection, Supplier<T> operation) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        boolean originalAutoCommit = false;
        try {
            // 保存原始自动提交设置
            originalAutoCommit = connection.getAutoCommit();

            // 开启事务
            connection.setAutoCommit(false);
            logger.debug("Transaction started for connection: {}", connection.hashCode());

            // 执行业务操作
            T result = operation.get();

            // 提交事务
            connection.commit();
            logger.debug("Transaction committed successfully for connection: {}", connection.hashCode());

            return result;

        } catch (SQLException sqlException) {
            // 发生异常时回滚事务
            try {
                connection.rollback();
                logger.error("Transaction rolled back due to SQLException for connection: {}",
                           connection.hashCode(), sqlException);
            } catch (SQLException rollbackException) {
                logger.error("Failed to rollback transaction for connection: {}",
                           connection.hashCode(), rollbackException);
                // 将回滚异常包装为DAO异常
                throw new DaoException("事务回滚失败", rollbackException);
            }

            // 将原始SQL异常包装为DAO异常
            throw new DaoException("事务执行失败", sqlException);

        } catch (Exception exception) {
            // 发生其他异常时回滚事务
            try {
                connection.rollback();
                logger.error("Transaction rolled back due to general exception for connection: {}",
                           connection.hashCode(), exception);
            } catch (SQLException rollbackException) {
                logger.error("Failed to rollback transaction for connection: {}",
                           connection.hashCode(), rollbackException);
                throw new DaoException("事务回滚失败", rollbackException);
            }

            // 将原始异常包装为DAO异常
            throw new DaoException("事务执行失败", exception);

        } finally {
            // 恢复原始自动提交设置
            try {
                connection.setAutoCommit(originalAutoCommit);
            } catch (SQLException sqlException) {
                logger.error("Failed to restore auto-commit setting for connection: {}",
                           connection.hashCode(), sqlException);
                // 不抛出异常，避免掩盖原始异常
            }
        }
    }

    /**
     * 执行无返回值的事务操作
     * <p>
     * 适用于不需要返回结果的数据库操作
     * </p>
     *
     * @param connection 数据库连接对象
     * @param operation  需要在事务中执行的操作
     * @throws DaoException 如果数据库操作失败
     */
    public static void executeInTransaction(Connection connection, Runnable operation) throws DaoException {
        executeInTransaction(connection, () -> {
            operation.run();
            return null;
        });
    }

    /**
     * 开始事务
     * <p>
     * 关闭连接的自动提交模式，开始一个新事务
     * </p>
     *
     * @param connection 数据库连接对象
     * @throws DaoException 如果开始事务失败
     */
    public static void beginTransaction(Connection connection) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        try {
            connection.setAutoCommit(false);
            logger.debug("Transaction started for connection: {}", connection.hashCode());
        } catch (SQLException sqlException) {
            throw new DaoException("开始事务失败", sqlException);
        }
    }

    /**
     * 提交事务
     * <p>
     * 提交当前事务的所有操作
     * </p>
     *
     * @param connection 数据库连接对象
     * @throws DaoException 如果提交事务失败
     */
    public static void commitTransaction(Connection connection) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        try {
            connection.commit();
            logger.debug("Transaction committed successfully for connection: {}", connection.hashCode());
        } catch (SQLException sqlException) {
            throw new DaoException("提交事务失败", sqlException);
        }
    }

    /**
     * 回滚事务
     * <p>
     * 回滚当前事务的所有操作
     * </p>
     *
     * @param connection 数据库连接对象
     * @throws DaoException 如果回滚事务失败
     */
    public static void rollbackTransaction(Connection connection) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        try {
            connection.rollback();
            logger.debug("Transaction rolled back successfully for connection: {}", connection.hashCode());
        } catch (SQLException sqlException) {
            throw new DaoException("回滚事务失败", sqlException);
        }
    }

    /**
     * 安全地提交事务
     * <p>
     * 如果提交失败，尝试回滚事务
     * </p>
     *
     * @param connection 数据库连接对象
     * @return 提交是否成功
     */
    public static boolean safeCommitTransaction(Connection connection) {
        if (connection == null) {
            logger.warn("Cannot commit transaction: connection is null");
            return false;
        }

        try {
            connection.commit();
            logger.debug("Transaction committed successfully for connection: {}", connection.hashCode());
            return true;
        } catch (SQLException sqlException) {
            logger.error("Failed to commit transaction for connection: {}, attempting rollback",
                        connection.hashCode(), sqlException);
            try {
                connection.rollback();
                logger.debug("Transaction rolled back after commit failure for connection: {}",
                           connection.hashCode());
            } catch (SQLException rollbackException) {
                logger.error("Failed to rollback transaction after commit failure for connection: {}",
                           connection.hashCode(), rollbackException);
            }
            return false;
        }
    }

    /**
     * 安全地回滚事务
     * <p>
     * 静默地回滚事务，不抛出异常
     * </p>
     *
     * @param connection 数据库连接对象
     */
    public static void safeRollbackTransaction(Connection connection) {
        if (connection == null) {
            logger.warn("Cannot rollback transaction: connection is null");
            return;
        }

        try {
            connection.rollback();
            logger.debug("Transaction rolled back successfully for connection: {}", connection.hashCode());
        } catch (SQLException sqlException) {
            logger.error("Failed to rollback transaction for connection: {}",
                        connection.hashCode(), sqlException);
        }
    }

    /**
     * 检查连接是否在事务中
     *
     * @param connection 数据库连接对象
     * @return 如果连接在事务中返回true，否则返回false
     * @throws DaoException 如果检查失败
     */
    public static boolean isInTransaction(Connection connection) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        try {
            return !connection.getAutoCommit();
        } catch (SQLException sqlException) {
            throw new DaoException("检查事务状态失败", sqlException);
        }
    }

    /**
     * 设置事务隔离级别
     *
     * @param connection        数据库连接对象
     * @param transactionIsolation 事务隔离级别
     * @throws DaoException 如果设置失败
     * @see Connection#TRANSACTION_READ_UNCOMMITTED
     * @see Connection#TRANSACTION_READ_COMMITTED
     * @see Connection#TRANSACTION_REPEATABLE_READ
     * @see Connection#TRANSACTION_SERIALIZABLE
     */
    public static void setTransactionIsolation(Connection connection, int transactionIsolation) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        try {
            connection.setTransactionIsolation(transactionIsolation);
            logger.debug("Transaction isolation set to {} for connection: {}",
                        transactionIsolation, connection.hashCode());
        } catch (SQLException sqlException) {
            throw new DaoException("设置事务隔离级别失败", sqlException);
        }
    }

    /**
     * 设置事务为只读模式
     * <p>
     * 只读事务可以优化数据库性能，某些数据库会针对只读事务进行特殊优化
     * </p>
     *
     * @param connection 数据库连接对象
     * @param readOnly   是否只读
     * @throws DaoException 如果设置失败
     */
    public static void setReadOnly(Connection connection, boolean readOnly) throws DaoException {
        if (connection == null) {
            throw new DaoException("数据库连接不能为空");
        }

        try {
            connection.setReadOnly(readOnly);
            logger.debug("Transaction read-only set to {} for connection: {}",
                        readOnly, connection.hashCode());
        } catch (SQLException sqlException) {
            throw new DaoException("设置事务只读模式失败", sqlException);
        }
    }
}