package com.smartaccount.util;

/**
 * 验证工具类
 * 用于业务参数验证
 */
public class ValidationUtil {

    /**
     * 校验字符串非空
     * @param value 待校验值
     * @param fieldName 字段名称
     * @throws IllegalArgumentException 校验失败时抛出异常
     */

    public static void validateRequiredParameter(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + "不可为空");
        }
        // 若为字符串类型，额外校验空字符串
        if (value instanceof String) {
            String strValue = (String) value;
            if (strValue.trim().isEmpty()) {
                throw new IllegalArgumentException(fieldName + "不可为空");
            }
        }
        // 若为数字类型，额外校验非负（可选，根据系统业务规则调整）
        if (value instanceof Number) {
            Number numValue = (Number) value;
            if (numValue.intValue() <= 0) {
                throw new IllegalArgumentException(fieldName + "不可为非正数");
            }
        }
    }

//    public static void assertNotNull(String value, String fieldName) {
//        if (value == null || value.trim().isEmpty()) {
//            throw new IllegalArgumentException(fieldName + "不可为空");
//        }
//    }

//    /**
//     * 校验对象非空
//     * @param value 待校验值
//     * @param fieldName 字段名称
//     * @throws IllegalArgumentException 校验失败时抛出异常
//     */
    public static void assertNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + "不可为空");
        }
    }

    /**
     * 校验科目编码格式
     * @param code 科目编码
     * @return 符合格式返回true，否则返回false
     */
    public static boolean isValidAccountCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        // 科目编码格式：仅支持数字字母组合，长度4-20位
        return code.matches("^[a-zA-Z0-9]{4,20}$");
    }

    /**
     * 校验登录账号格式
     * @param loginAccount 登录账号
     * @return 符合格式返回true，否则返回false
     */
    public static boolean isValidLoginAccount(String loginAccount) {
        if (loginAccount == null || loginAccount.trim().isEmpty()) {
            return false;
        }
        // 登录账号格式：3-20位字母数字下划线
        return loginAccount.matches("^[a-zA-Z0-9_]{3,20}$");
    }

    /**
     * 校验金额格式
     * @param amount 金额
     * @return 符合格式返回true，否则返回false
     */
    public static boolean isValidAmount(Float amount) {
        if (amount == null) {
            return false;
        }
        // 金额不能为负数，最多两位小数
        return amount >= 0 && amount * 100 == Math.round(amount * 100);
    }

    /**
     * 校税金额格式
     * @param amount 金额
     * @return 符合格式返回true，否则返回false
     */
    public static boolean isValidAmount(Double amount) {
        if (amount == null) {
            return false;
        }
        // 金额不能为负数，最多两位小数
        return amount >= 0 && amount * 100 == Math.round(amount * 100);
    }

    /**
     * 校验角色有效性
     * @param role 角色
     * @return 有效返回true，否则返回false
     */
    public static boolean isValidRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return false;
        }
        return "ACCOUNTANT".equals(role) || "PURCHASER".equals(role)
            || "BOSS".equals(role) || "OTHER".equals(role);
    }

    /**
     * 校验借贷方向
     * @param direction 借贷方向
     * @return 有效返回true，否则返回false
     */
    public static boolean isValidDirection(String direction) {
        if (direction == null || direction.trim().isEmpty()) {
            return false;
        }
        return "debit".equals(direction) || "credit".equals(direction);
    }

    /**
     * 校验状态
     * @param status 状态
     * @return 有效返回true，否则返回false
     */
    public static boolean isValidStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return false;
        }
        return "paid".equals(status) || "unpaid".equals(status);
    }

    /**
     * 校验科目类型
     * @param type 科目类型
     * @return 有效返回true，否则返回false
     */
    public static boolean isValidAccountType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return false;
        }
        return "ASSET".equals(type) || "LIABILITY".equals(type)
            || "EQUITY".equals(type) || "INCOME".equals(type)
            || "EXPENSE".equals(type);
    }
}