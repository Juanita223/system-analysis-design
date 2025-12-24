package com.smartaccount.service;

import com.smartaccount.model.Account;
import com.smartaccount.exception.ServiceException;


import java.util.List;
import java.util.Map;

/**
 * 会计科目管理服务接口
 * 匹配用例 UC001
 */
public interface AccountService {

    /**
     * 新增会计科目
     * @param account 账户对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean addAccount(Account account) throws ServiceException;

    /**
     * 修改会计科目
     * @param account 账户对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateAccount(Account account) throws ServiceException;

    /**
     * 删除会计科目
     * @param accountId 科目ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deleteAccount(String accountId) throws ServiceException;

    boolean deleteAccount(String accountId, String targetAccountId) throws ServiceException;

    /**
     * 获取科目树结构
     * @return 科目树结构数据
     * @throws ServiceException 业务异常
     */
    Map<String, Object> getAccountTree() throws ServiceException;

    /**
     * 按ID查询科目
     * @param accountId 科目ID
     * @return 科目对象
     * @throws ServiceException 业务异常
     */
    Account getById(String accountId) throws ServiceException;

    /**
     * 按父科目ID查询子科目
     * @param parentId 父科目ID
     * @return 子科目列表
     * @throws ServiceException 业务异常
     */
    List<Account> getByParentId(String parentId) throws ServiceException;

    /**
     * 查询所有科目
     * @return 科目列表
     * @throws ServiceException 业务异常
     */
    List<Account> listAll() throws ServiceException;

    /**
     * 检查科目编码是否存在
     * @param code 科目编码
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsByCode(String code) throws ServiceException;

    /**
     * 按科目类型查询科目
     * @param type 科目类型
     * @return 科目列表
     * @throws ServiceException 业务异常
     */
    List<Account> getByType(String type) throws ServiceException;

    /**
     * 获取科目的完整路径
     * @param accountId 科目ID
     * @return 科目路径（如：资产/流动资产/银行存款）
     * @throws ServiceException 业务异常
     */
    String getAccountPath(String accountId) throws ServiceException;

    /**
     * 获取按层次顺序排列的账户列表（父节点在前，子节点在后）
     * @return 层次化的账户列表
     * @throws ServiceException 业务异常
     */
    List<Account> getAccountHierarchy() throws ServiceException;

    /**
     * 验证账户信息的合法性（类型、ID、名称等）
     * @param account 待验证的账户对象
     * @throws ServiceException 验证失败时抛出业务异常
     */
    void validateAccount(Account account) throws ServiceException;

    /**
     * 按账户类型查询账户列表
     * @param type 账户类型（如ASSET/LIABILITY/INCOME/EXPENSE等）
     * @return 对应类型的账户列表，无数据时返回空列表（而非null）
     * @throws ServiceException 类型参数非法/查询失败时抛出业务异常
     */
    List<Account> getAccountsByType(String type) throws ServiceException;
}