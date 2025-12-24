package com.smartaccount.servlet;

import com.smartaccount.exception.DaoException;
import com.smartaccount.exception.ServiceException;
import com.smartaccount.model.Account;
import com.smartaccount.service.AccountService;
import com.smartaccount.util.ResponseUtil;
import com.smartaccount.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 会计科目管理Servlet
 * 匹配用例 UC001、业务序列图 7.1
 */
@WebServlet("/account/*")
public class AccountServlet extends HttpServlet {

    private AccountService accountService;

    @Override
    public void init() throws ServletException {
        super.init();
        // 初始化Service实例
        accountService = new com.smartaccount.service.impl.AccountServiceImpl();

        // 注入DAO依赖
        ((com.smartaccount.service.impl.AccountServiceImpl) accountService).setAccountDAO(
            new com.smartaccount.dao.impl.AccountDAOImpl());
        ((com.smartaccount.service.impl.AccountServiceImpl) accountService).setSplitDAO(
            new com.smartaccount.dao.impl.SplitDAOImpl());
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            String action = request.getParameter("action");

            switch (action) {
                case "getById":
                    doGetById(request, response);
                    break;
                case "getAccountTree":
                    doGetAccountTree(request, response);
                    break;
                case "listAll":
                    doListAll(request, response);
                    break;
                case "getByParentId":
                    doGetByParentId(request, response);
                    break;
                default:
                    ResponseUtil.sendErrorResponse(response, "无效的操作类型");
                    break;
            }
        } catch (ServiceException | DaoException e) {
            ResponseUtil.sendErrorResponse(response, e);
        } catch (Exception e) {
            ResponseUtil.sendErrorResponse(response, "系统内部错误：" + e.getMessage());
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置字符编码和响应格式
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            String action = request.getParameter("action");

            switch (action) {
                case "add":
                    doAdd(request, response);
                    break;
                case "update":
                    doUpdate(request, response);
                    break;
                case "delete":
                    doDelete(request, response);
                    break;
                default:
                    ResponseUtil.sendErrorResponse(response, "无效的操作类型");
                    break;
            }
        } catch (ServiceException | DaoException e) {
            ResponseUtil.sendErrorResponse(response, e);
        } catch (Exception e) {
            ResponseUtil.sendErrorResponse(response, "系统内部错误：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取科目
     */
    private void doGetById(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        ResponseUtil.validateRequiredParameter(accountId, "科目ID");

        Account account = accountService.getById(accountId);
        ResponseUtil.sendSuccessResponse(response, account);
    }

    /**
     * 获取科目树结构
     */
    private void doGetAccountTree(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        Map<String, Object> accountTree = accountService.getAccountTree();
        ResponseUtil.sendSuccessResponse(response, accountTree);
    }

    /**
     * 获取所有科目列表
     */
    private void doListAll(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        List<Account> accounts = accountService.listAll();
        ResponseUtil.sendSuccessResponse(response, accounts);
    }

    /**
     * 根据父科目ID获取子科目
     */
    private void doGetByParentId(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String parentId = ResponseUtil.getParameter(request, "parentId");

        List<Account> accounts;
        if (parentId == null || parentId.trim().isEmpty()) {
            // 如果parentId为空，获取根科目
            accounts = accountService.listAll();
            // 过滤出根科目
            accounts.removeIf(account -> account.getParentId() != null && !account.getParentId().trim().isEmpty());
        } else {
            accounts = accountService.getByParentId(parentId);
        }

        ResponseUtil.sendSuccessResponse(response, accounts);
    }

    /**
     * 新增科目
     */
    private void doAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String name = ResponseUtil.getParameter(request, "name");
        String type = ResponseUtil.getParameter(request, "type");
        String parentId = ResponseUtil.getParameter(request, "parentId");
        String description = ResponseUtil.getParameter(request, "description");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "科目编号");
        ResponseUtil.validateRequiredParameter(name, "科目名称");
        ResponseUtil.validateRequiredParameter(type, "科目类型");

        // 创建Account对象
        Account account = new Account();
        account.setId(id);
        account.setName(name);
        account.setType(type);
        account.setParentId((parentId != null && !parentId.trim().isEmpty()) ? parentId : null);
        account.setDescription(description);
        account.setBalance(0.0f);

        // 调用Service新增
        boolean success = accountService.addAccount(account);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "科目新增成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "科目新增失败");
        }
    }

    /**
     * 修改科目
     */
    public void doUpdate(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String id = ResponseUtil.getParameter(request, "id");
        String name = ResponseUtil.getParameter(request, "name");
        String type = ResponseUtil.getParameter(request, "type");
        String parentId = ResponseUtil.getParameter(request, "parentId");
        String description = ResponseUtil.getParameter(request, "description");

        // 参数校验
        ResponseUtil.validateRequiredParameter(id, "科目ID");
        ResponseUtil.validateRequiredParameter(name, "科目名称");
        ResponseUtil.validateRequiredParameter(type, "科目类型");

        // 创建Account对象
        Account account = new Account();
        account.setId(id);
        account.setName(name);
        account.setType(type);
        account.setParentId((parentId != null && !parentId.trim().isEmpty()) ? parentId : null);
        account.setDescription(description);
        // 保留原余额
        Account existingAccount = accountService.getById(id);
        if (existingAccount != null) {
            account.setBalance(existingAccount.getBalance());
        }

        // 调用Service修改
        boolean success = accountService.updateAccount(account);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "科目修改成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "科目修改失败");
        }
    }

    /**
     * 删除科目
     */
    public void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accountId = ResponseUtil.getParameter(request, "accountId");
        String targetAccountId = ResponseUtil.getParameter(request, "targetAccountId");


        ResponseUtil.validateRequiredParameter(accountId, "科目ID");


        boolean success = accountService.deleteAccount(accountId, targetAccountId);
        if (success) {
            ResponseUtil.sendSuccessResponse(response, "科目删除成功");
        } else {
            ResponseUtil.sendErrorResponse(response, "科目删除失败");
        }
    }
}

// 调用Service删除
//private void doDelete(HttpServletRequest request, HttpServletResponse response)
//        throws Exception {
//    String accountId = ResponseUtil.getParameter(request, "accountId");
//    String targetAccountId = ResponseUtil.getParameter(request, "targetAccountId");
//
//
//    ResponseUtil.validateRequiredParameter(accountId, "科目ID");
//
//
//    boolean success = accountService.deleteAccount(accountId, targetAccountId);
//    if (success) {
//        ResponseUtil.sendSuccessResponse(response, "科目删除成功");
//    } else {
//        ResponseUtil.sendErrorResponse(response, "科目删除失败");
//    }
//}