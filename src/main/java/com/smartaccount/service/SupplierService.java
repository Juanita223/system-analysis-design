package com.smartaccount.service;

import com.smartaccount.model.Supplier;

import java.util.List;
import com.smartaccount.exception.ServiceException;

/**
 * 供应商管理服务接口
 * 匹配用例 UC005
 */
public interface SupplierService {

    /**
     * 新增供应商
     * @param supplier 供应商对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean addSupplier(Supplier supplier) throws ServiceException;

    /**
     * 修改供应商信息
     * @param supplier 供应商对象
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean updateSupplier(Supplier supplier) throws ServiceException;


    /**
     * 删除供应商
     * @param supplierId 供应商ID
     * @return 操作是否成功
     * @throws ServiceException 业务异常
     */
    boolean deleteSupplier(String supplierId) throws ServiceException;

    /**
     * 按ID查询供应商
     * @param supplierId 供应商ID
     * @return 供应商对象
     * @throws ServiceException 业务异常
     */
    Supplier getById(String supplierId) throws ServiceException;

    /**
     * 查询所有供应商
     * @return 供应商列表
     * @throws ServiceException 业务异常
     */
    List<Supplier> listAll() throws ServiceException;

    /**
     * 按名称模糊查询供应商
     * @param name 供应商名称关键字
     * @return 供应商列表
     * @throws ServiceException 业务异常
     */
    List<Supplier> getByNameLike(String name) throws ServiceException;

    /**
     * 按联系人查询供应商
     * @param contactPerson 联系人
     * @return 供应商列表
     * @throws ServiceException 业务异常
     */
    List<Supplier> getByContactPerson(String contactPerson) throws ServiceException;

    /**
     * 检查供应商ID是否存在
     * @param supplierId 供应商ID
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsById(String supplierId) throws ServiceException;

    /**
     * 检查供应商邮箱是否存在
     * @param email 邮箱
     * @return 存在返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean existsByEmail(String email) throws ServiceException;

    /**
     * 检查供应商是否有关联采购单
     * @param supplierId 供应商ID
     * @return 有关联采购单返回true，否则返回false
     * @throws ServiceException 业务异常
     */
    boolean hasRelatedPurchaseOrders(String supplierId) throws ServiceException;

    /**
     * 按联系方式模糊查询供应商
     * @param contactInfo 联系方式关键字
     * @return 供应商列表
     * @throws ServiceException 业务异常
     */
    List<Supplier> getByContactInfoLike(String contactInfo) throws ServiceException;
}