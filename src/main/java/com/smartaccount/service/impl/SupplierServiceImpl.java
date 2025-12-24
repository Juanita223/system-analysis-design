package com.smartaccount.service.impl;

import com.smartaccount.dao.BillDAO;
import com.smartaccount.dao.SupplierDAO;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Supplier;
import com.smartaccount.service.SupplierService;
import com.smartaccount.util.ValidationUtil;
import com.smartaccount.util.DatabaseUtil;


import java.sql.Connection;
import java.util.List;

/**
 * 供应商管理服务实现类
 * 匹配用例 UC005
 */
public class SupplierServiceImpl implements SupplierService {

    private SupplierDAO supplierDAO;
    private BillDAO billDAO;

    public void setSupplierDAO(SupplierDAO supplierDAO) {
        this.supplierDAO = supplierDAO;
    }

    public void setBillDAO(BillDAO billDAO) {
        this.billDAO = billDAO;
    }

    @Override
    public boolean addSupplier(Supplier supplier) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(supplier, "供应商对象");
        ValidationUtil.assertNotNull(supplier.getId(), "供应商编号");
        ValidationUtil.assertNotNull(supplier.getName(), "供应商名称");
        ValidationUtil.assertNotNull(supplier.getContactInfo(), "联系方式");
        ValidationUtil.assertNotNull(supplier.getAddress(), "地址");

        Connection conn = null;
        try {
            // 校验供应商ID唯一性
            if (supplierDAO.existsById(supplier.getId())) {
                throw new ServiceException("供应商编号已存在");
            }

            // 校验邮箱唯一性（如果提供了邮箱）
            if (supplier.getEmail() != null && !supplier.getEmail().isEmpty()) {
                if (supplierDAO.existsByEmail(supplier.getEmail())) {
                    throw new ServiceException("邮箱已被其他供应商使用");
                }
            }

            // 保存供应商信息
            int result = supplierDAO.add(supplier);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("新增供应商失败", e);
        }
    }

    @Override
    public boolean updateSupplier(Supplier supplier) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(supplier, "供应商对象");
        ValidationUtil.assertNotNull(supplier.getId(), "供应商编号");
        ValidationUtil.assertNotNull(supplier.getName(), "供应商名称");
        ValidationUtil.assertNotNull(supplier.getContactInfo(), "联系方式");
        ValidationUtil.assertNotNull(supplier.getAddress(), "地址");

        Connection conn = null;
        try {
            // 校验供应商存在性
            Supplier existingSupplier = supplierDAO.getById(supplier.getId());
            if (existingSupplier == null) {
                throw new ServiceException("供应商不存在");
            }

            // 校验邮箱唯一性（如果修改了邮箱）
            if (supplier.getEmail() != null && !supplier.getEmail().isEmpty()) {
                // 如果邮箱有变更，检查新邮箱是否已被使用
                if (!supplier.getEmail().equals(existingSupplier.getEmail())) {
                    if (supplierDAO.existsByEmail(supplier.getEmail())) {
                        throw new ServiceException("邮箱已被其他供应商使用");
                    }
                }
            }

            // 更新供应商信息
            int result = supplierDAO.update(supplier);
            return result > 0;

        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("修改供应商失败", e);
        }
    }

    @Override
    public boolean deleteSupplier(String supplierId) throws ServiceException {
        // 参数校验
        ValidationUtil.assertNotNull(supplierId, "供应商ID");

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            DatabaseUtil.beginTransaction(conn);

            // 校验供应商存在性
            Supplier supplier = supplierDAO.getById(supplierId);
            if (supplier == null) {
                throw new ServiceException("供应商不存在");
            }

            // 检查是否有关联采购单
            int billCount = billDAO.countBySupplierId(supplierId);
            if (billCount > 0) {
                throw new ServiceException("供应商存在关联采购单，无法删除");
            }

            // 删除供应商
            int result = supplierDAO.deleteById(supplierId);
            if (result <= 0) {
                throw new ServiceException("删除供应商失败");
            }

            DatabaseUtil.commitTransaction(conn);
            return true;

        } catch (Exception e) {
            if (conn != null) {
                DatabaseUtil.rollbackTransaction(conn);
            }
            if (e instanceof ServiceException) {
                throw (ServiceException) e;
            }
            throw new ServiceException("删除供应商失败", e);
        } finally {
            DatabaseUtil.close(conn);
        }
    }

    @Override
    public Supplier getById(String supplierId) throws ServiceException {
        ValidationUtil.assertNotNull(supplierId, "供应商ID");

        try {
            Supplier supplier = supplierDAO.getById(supplierId);
            if (supplier == null) {
                throw new ServiceException("供应商不存在");
            }
            return supplier;
        } catch (Exception e) {
            throw new ServiceException("查询供应商失败", e);
        }
    }

    @Override
    public List<Supplier> listAll() throws ServiceException {
        try {
            return supplierDAO.listAll();
        } catch (Exception e) {
            throw new ServiceException("查询所有供应商失败", e);
        }
    }

    @Override
    public List<Supplier> getByNameLike(String name) throws ServiceException {
        ValidationUtil.assertNotNull(name, "供应商名称关键字");

        try {
            return supplierDAO.getByNameLike(name);
        } catch (Exception e) {
            throw new ServiceException("按名称查询供应商失败", e);
        }
    }

    @Override
    public List<Supplier> getByContactPerson(String contactPerson) throws ServiceException {
        ValidationUtil.assertNotNull(contactPerson, "联系人");

        try {
            return supplierDAO.getByContactPerson(contactPerson);
        } catch (Exception e) {
            throw new ServiceException("按联系人查询供应商失败", e);
        }
    }

    @Override
    public boolean existsById(String supplierId) throws ServiceException {
        ValidationUtil.assertNotNull(supplierId, "供应商ID");

        try {
            return supplierDAO.existsById(supplierId);
        } catch (Exception e) {
            throw new ServiceException("检查供应商ID失败", e);
        }
    }

    @Override
    public boolean existsByEmail(String email) throws ServiceException {
        ValidationUtil.assertNotNull(email, "邮箱");

        try {
            return supplierDAO.existsByEmail(email);
        } catch (Exception e) {
            throw new ServiceException("检查邮箱失败", e);
        }
    }

    @Override
    public boolean hasRelatedPurchaseOrders(String supplierId) throws ServiceException {
        ValidationUtil.assertNotNull(supplierId, "供应商ID");

        try {
            int billCount = billDAO.countBySupplierId(supplierId);
            return billCount > 0;
        } catch (Exception e) {
            throw new ServiceException("检查关联采购单失败", e);
        }
    }

    @Override
    public List<Supplier> getByContactInfoLike(String contactInfo) throws ServiceException {
        ValidationUtil.assertNotNull(contactInfo, "联系方式关键字");

        try {
            return supplierDAO.getByContactInfoLike(contactInfo);
        } catch (Exception e) {
            throw new ServiceException("按联系方式查询供应商失败", e);
        }
    }
}