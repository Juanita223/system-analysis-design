package com.smartaccount.dao.impl;

import com.smartaccount.dao.BookDAO;
import com.smartaccount.exception.DaoException;
import com.smartaccount.model.Book;
import com.smartaccount.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 账簿数据访问实现类
 */
public class BookDAOImpl implements BookDAO {

    @Override
    public int add(Book book) {
        String sql = "INSERT INTO books (id, name, date, rootAccountId, created_at) VALUES (?, ?, ?, ?, NOW())";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, book.getId());
            pstmt.setString(2, book.getName());
            pstmt.setTimestamp(3, new Timestamp(book.getDate().getTime()));
            pstmt.setString(4, book.getRootAccountId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("新增账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int deleteById(String id) {
        String sql = "DELETE FROM books WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("删除账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public int update(Book book) {
        String sql = "UPDATE books SET name = ?, date = ?, rootAccountId = ? WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, book.getName());
            pstmt.setTimestamp(2, new Timestamp(book.getDate().getTime()));
            pstmt.setString(3, book.getRootAccountId());
            pstmt.setString(4, book.getId());

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("更新账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt);
        }
    }

    @Override
    public Book getById(String id) {
        String sql = "SELECT id, name, date, rootAccountId, created_at FROM books WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractBookFromResultSet(rs);
            }

            return null;

        } catch (SQLException e) {
            throw new DaoException("查询账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Book> listAll() {
        String sql = "SELECT id, name, date, rootAccountId, created_at FROM books ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("查询所有账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Book> getByNameLike(String name) {
        String sql = "SELECT id, name, date, rootAccountId, created_at FROM books WHERE name LIKE ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("按名称模糊查询账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Book> getByRootAccountId(String rootAccountId) {
        String sql = "SELECT id, name, date, rootAccountId, created_at FROM books WHERE rootAccountId = ? ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, rootAccountId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("按根科目ID查询账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Book> getByDateRange(Date startDate, Date endDate) {
        String sql = "SELECT id, name, date, rootAccountId, created_at FROM books WHERE date BETWEEN ? AND ? ORDER BY date DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new Timestamp(endDate.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("按日期范围查询账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public List<Book> getByDate(Date date) {
        String sql = "SELECT id, name, date, rootAccountId, created_at FROM books WHERE DATE(date) = DATE(?) ORDER BY name";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, new Timestamp(date.getTime()));
            rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }

            return books;

        } catch (SQLException e) {
            throw new DaoException("按日期查询账簿失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM books WHERE id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            return false;

        } catch (SQLException e) {
            throw new DaoException("检查账簿ID是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM books WHERE name = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            return false;

        } catch (SQLException e) {
            throw new DaoException("检查账簿名称是否存在失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM books";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("统计账簿总数失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public int countByRootAccountId(String rootAccountId) {
        String sql = "SELECT COUNT(*) FROM books WHERE rootAccountId = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, rootAccountId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new DaoException("按根科目ID统计账簿数量失败", e);
        } finally {
            DatabaseUtil.close(conn, pstmt, rs);
        }
    }

    /**
     * 从ResultSet中提取Book对象
     */
    private Book extractBookFromResultSet(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getString("id"));
        book.setName(rs.getString("name"));
        book.setDate(rs.getTimestamp("date"));
        book.setRootAccountId(rs.getString("rootAccountId"));
        book.setCreatedAt(rs.getTimestamp("created_at"));
        return book;
    }
}