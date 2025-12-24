package com.smartaccount.dao;

import com.smartaccount.model.Transaction;

import java.util.Date;
import java.util.List;

/**
 * 交易数据访问接口
 */
public interface TransactionDAO {

    /**
     * 新增交易
     * @param transaction 交易对象
     * @return 影响的行数
     */
    int add(Transaction transaction);

    /**
     * 按ID删除交易
     * @param id 交易ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新交易信息
     * @param transaction 交易对象
     * @return 影响的行数
     */
    int update(Transaction transaction);

    /**
     * 按ID查询交易
     * @param id 交易ID
     * @return 交易对象，不存在返回null
     */
    Transaction getById(String id);

    /**
     * 查询所有交易
     * @return 交易列表
     */
    List<Transaction> listAll();

    /**
     * 按账簿ID和日期范围查询交易
     * @param bookId 账簿ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易列表
     */
    List<Transaction> listByBookIdAndDate(String bookId, Date startDate, Date endDate);

    /**
     * 按账簿ID查询交易
     * @param bookId 账簿ID
     * @return 交易列表
     */
    List<Transaction> listByBookId(String bookId);

    /**
     * 按状态查询交易
     * @param status 状态
     * @return 交易列表
     */
    List<Transaction> listByStatus(String status);

    /**
     * 按账簿ID和状态查询交易
     * @param bookId 账簿ID
     * @param status 状态
     * @return 交易列表
     */
    List<Transaction> listByBookIdAndStatus(String bookId, String status);

    /**
     * 按日期范围查询交易
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易列表
     */
    List<Transaction> listByDateRange(Date startDate, Date endDate);

    /**
     * 按描述模糊查询交易
     * @param description 描述关键字
     * @return 交易列表
     */
    List<Transaction> getByDescriptionLike(String description);

    /**
     * 检查交易编号是否存在
     * @param id 交易编号
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 按账簿ID统计交易数量
     * @param bookId 账簿ID
     * @return 交易数量
     */
    int countByBookId(String bookId);

    /**
     * 按状态统计交易数量
     * @param status 状态
     * @return 交易数量
     */
    int countByStatus(String status);
}