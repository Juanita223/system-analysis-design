package com.smartaccount.dao;
import com.smartaccount.model.Account;

import java.util.List;

/**
 * 账户数据访问接口
 */
public interface AccountDAO {

    /**
     * 新增账户
     * @param account 账户对象
     * @return 影响的行数
     */
    int add(Account account);

    /**
     * 按ID删除账户
     * @param id 账户ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新账户信息
     * @param account 账户对象
     * @return 影响的行数
     */
    int update(Account account);

    /**
     * 按ID查询账户
     * @param id 账户ID
     * @return 账户对象，不存在返回null
     */
    Account getById(String id);

    /**
     * 查询所有账户
     * @return 账户列表
     */
    List<Account> listAll();

    /**
     * 按父科目ID查询子科目
     * @param parentId 父科目ID
     * @return 子科目列表
     */
    List<Account> getByParentId(String parentId);

    /**
     * 按账户类型查询账户
     * @param type 账户类型
     * @return 账户列表
     */
    List<Account> getByType(String type);

    /**
     * 按账户名称模糊查询
     * @param name 账户名称关键字
     * @return 账户列表
     */
    List<Account> getByNameLike(String name);

    /**
     * 查询根科目（parentId为null的科目）
     * @return 根科目列表
     */
    List<Account> getRootAccounts();

    /**
     * 检查账户编码是否存在
     * @param id 账户编码
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 统计指定父科目下的子科目数量
     * @param parentId 父科目ID
     * @return 子科目数量
     */
    int countByParentId(String parentId);

    /**
     * 检查账户是否有交易记录
     * @param accountId 账户ID
     * @return 有交易记录返回true，否则返回false
     */
    boolean hasTransactions(String accountId);

    /**
     * 检查账户是否有子账户
     * @param accountId 账户ID
     * @return 有子账户返回true，否则返回false
     */
    boolean hasChildren(String accountId);
}