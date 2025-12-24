package com.smartaccount.dao;

import com.smartaccount.model.Book;

import java.util.Date;
import java.util.List;

/**
 * 账簿数据访问接口
 */
public interface BookDAO {

    /**
     * 新增账簿
     * @param book 账簿对象
     * @return 影响的行数
     */
    int add(Book book);

    /**
     * 按ID删除账簿
     * @param id 账簿ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新账簿信息
     * @param book 账簿对象
     * @return 影响的行数
     */
    int update(Book book);

    /**
     * 按ID查询账簿
     * @param id 账簿ID
     * @return 账簿对象，不存在返回null
     */
    Book getById(String id);

    /**
     * 查询所有账簿
     * @return 账簿列表
     */
    List<Book> listAll();

    /**
     * 按名称模糊查询账簿
     * @param name 账簿名称关键字
     * @return 账簿列表
     */
    List<Book> getByNameLike(String name);

    /**
     * 按根科目ID查询账簿
     * @param rootAccountId 根科目ID
     * @return 账簿列表
     */
    List<Book> getByRootAccountId(String rootAccountId);

    /**
     * 按创建日期范围查询账簿
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 账簿列表
     */
    List<Book> getByDateRange(Date startDate, Date endDate);

    /**
     * 按日期查询账簿
     * @param date 日期
     * @return 账簿列表
     */
    List<Book> getByDate(Date date);

    /**
     * 检查账簿ID是否存在
     * @param id 账簿ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 检查账簿名称是否存在
     * @param name 账簿名称
     * @return 存在返回true，否则返回false
     */
    boolean existsByName(String name);

    /**
     * 统计账簿总数
     * @return 账簿总数
     */
    int countAll();

    /**
     * 按根科目ID统计账簿数量
     * @param rootAccountId 根科目ID
     * @return 账簿数量
     */
    int countByRootAccountId(String rootAccountId);
}