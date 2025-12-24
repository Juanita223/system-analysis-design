package com.smartaccount.dao;

import com.smartaccount.model.Tax;

import java.util.Date;
import java.util.List;

/**
 * 税种数据访问接口
 */
public interface TaxDAO {

    /**
     * 新增税���
     * @param tax 税种对象
     * @return 影响的行数
     */
    int add(Tax tax);

    /**
     * 按ID删除税种
     * @param id 税种ID
     * @return 影响的行数
     */
    int deleteById(String id);

    /**
     * 更新税种信息
     * @param tax 税种对象
     * @return 影响的行数
     */
    int update(Tax tax);

    /**
     * 按ID查询税种
     * @param id 税种ID
     * @return 税种对象，不存在返回null
     */
    Tax getById(String id);

    /**
     * 查询所有税种
     * @return 税种列表
     */
    List<Tax> listAll();

    /**
     * 按税率查询税种
     * @param taxRate 税率
     * @return 税种列表
     */
    List<Tax> getByTaxRate(float taxRate);

    /**
     * 按名称模糊查询税种
     * @param name 税种名称关键字
     * @return 税种列表
     */
    List<Tax> getByNameLike(String name);

    /**
     * 查询指定日期生效的税种
     * @param date 日期
     * @return 税种列表
     */
    List<Tax> getEffectiveByDate(Date date);

    /**
     * 按名称查询税种
     * @param name 税种名称
     * @return 税种对象，不存在返回null
     */
    Tax getByName(String name);

    /**
     * 检查税种ID是否存在
     * @param id 税种ID
     * @return 存在返回true，否则返回false
     */
    boolean existsById(String id);

    /**
     * 检查税种名称是否存在
     * @param name 税种名称
     * @return 存在返回true，否则返回false
     */
    boolean existsByName(String name);

    /**
     * 查询当前有效的所有税种
     * @return 有效税种列表
     */
    List<Tax> getEffectiveTaxes();
}