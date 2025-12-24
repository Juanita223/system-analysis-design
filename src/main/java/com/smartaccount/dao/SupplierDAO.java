package com.smartaccount.dao;

import com.smartaccount.model.Supplier;
import com.smartaccount.model.Supplier;

import java.util.List;

/**
 * 供应商数据访问接口
 */
public interface SupplierDAO {

    /**
     * 新增供应商
     * @param supplier 供应商对象
     * @return 影响的行数
     */
    int add(Supplier supplier);


    /**
     * 按ID删除供应商
     * @param id 供应商ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新供应商信息
     * @param supplier 供应商对象
     * @return 影响的行数
     */
    int update(Supplier supplier);

    /**
     * 按ID查询供应商
     * @param id 供应商ID
     * @return 供应商对象，不存在返回null
     */
    Supplier getById(String id);

    /**
     * 查询所有供应商
     * @return 供应商列表
     */
    List<Supplier> listAll();

    /**
     * 按名称模糊查询供应商
     * @param name 供应商名称关键字
     * @return 供应商列表
     */
    List<Supplier> getByNameLike(String name);

    /**
     * 按联系人查询供应商
     * @param contactPerson 联系人
     * @return 供应商列表
     */
    List<Supplier> getByContactPerson(String contactPerson);

    /**
     * 按邮箱查询供应商
     * @param email 邮箱
     * @return 供应商对象，不存在返回null
     */
    Supplier getByEmail(String email);

    /**
     * 按联系方式模糊查询供应商
     * @param contactInfo 联系方式关键字
     * @return 供应商列表
     */
    List<Supplier> getByContactInfoLike(String contactInfo);

    /**
     * 检查供应商ID是否存在
     * @param id 供应商ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 检查供应商邮箱是否存在
     * @param email 邮箱
     * @return 存在返回true，否则返回false
     */
    boolean existsByEmail(String email);

    /**
     * 统计供应商总数
     * @return 供应商总数
     */
    int countAll();
}