package com.smartaccount.service;
import com.smartaccount.exception.ServiceException;

import java.util.Date;
import java.util.Map;

/**
 * 资产负债表服务接口
 * 匹配用例 UC004
 */
public interface BalanceSheetService {

    /**
     * 按日期生成资产负债表
     * @param reportDate 报表日期
     * @return 资产负债表数据
     * @throws ServiceException 业务异常
     */
    Map<String, Object> generateBalanceSheet(Date reportDate) throws ServiceException;

    /**
     * 检查报表生成前置条件
     * @param reportDate 报表日期
     * @return 检查结果
     * @throws ServiceException 业务异常
     */
    Map<String, Object> checkReportPreconditions(Date reportDate) throws ServiceException;

    /**
     * 获取资产负债表科目汇总
     * @param reportDate 报表日期
     * @return 科目汇总数据
     * @throws ServiceException 业务异常
     */
    Map<String, Object> getAccountSummary(Date reportDate) throws ServiceException;

    /**
     * 校验报表平衡
     * @param reportData 报表数据
     * @return 是否平衡
     * @throws ServiceException 业务异常
     */
    boolean validateBalance(Map<String, Object> reportData) throws ServiceException;

    /**
     * 导出资产负债表
     * @param reportDate 报表日期
     * @param format 导出格式（excel/pdf等）
     * @return 导出结果
     * @throws ServiceException 业务异常
     */
    boolean exportBalanceSheet(Date reportDate, String format) throws ServiceException;
}