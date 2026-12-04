/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.control.admin;

import java.util.ArrayList;
import java.util.List;
import manager.entity.admin.TaiKhoan;
import manager.util.TienIchHibernate;
import org.hibernate.HibernateException;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.IntegerType;
import org.hibernate.type.StringType;

/**
 *
 * @author Dell
 */
public class DieuKhienTaiKhoan {
    public List<?> searchAccounts(String keyword) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT user_name, permission FROM dbo.Users "
                    + "WHERE :keyword = '' OR CHARINDEX(:keyword, user_name) > 0 ORDER BY user_name")
                    .addScalar("user_name", StringType.INSTANCE)
                    .addScalar("permission", StringType.INSTANCE)
                    .setString("keyword", keyword).list();
        } finally {
            session.close();
        }
    }

    public void createAccounts(List<String> names, String role, String passwordHash) {
        writeAccounts("INSERT dbo.Users (user_name, permission, pass_word) VALUES (:name, :role, :password)",
                names, role, passwordHash);
    }

    public void resetPassword(String name, String passwordHash) {
        writeAccounts("UPDATE dbo.Users SET pass_word = :password WHERE user_name = :name",
                java.util.Collections.singletonList(name), null, passwordHash);
    }

    public void deleteAccount(String name, String administrator) {
        if (name.equalsIgnoreCase(administrator)) {
            throw new IllegalArgumentException("Không thể xóa tài khoản đang đăng nhập.");
        }
        writeAccounts("DELETE FROM dbo.Users WHERE user_name = :name",
                java.util.Collections.singletonList(name), null, null);
    }

    private void writeAccounts(String sql, List<String> names, String role, String passwordHash) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            for (String name : names) {
                SQLQuery query = session.createSQLQuery(sql);
                query.setString("name", name);
                if (role != null) {
                    query.setString("role", role);
                }
                if (passwordHash != null) {
                    query.setString("password", passwordHash);
                }
                if (query.executeUpdate() != 1) {
                    throw new IllegalStateException("Tài khoản không còn tồn tại.");
                }
            }
            transaction.commit();
        } catch (RuntimeException failure) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw failure;
        } finally {
            session.close();
        }
    }

    public TaiKhoan findAccount(String userName) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT * FROM Users WHERE user_name=:userName")
                    .addEntity(TaiKhoan.class)
                    .setString("userName", userName);

            List result = query.list();
            tx.commit();
            if (result == null || result.isEmpty()) {
                return null;
            }

            return (TaiKhoan) result.get(0);
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
        return null;
    }
    
    public void updatePassWord(TaiKhoan acc) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("UPDATE dbo.Users SET pass_word=:passWord WHERE user_name=:userName")
                    .setString("userName", acc.getUserName())
                    .setString("passWord", acc.getPassWord());
            query.executeUpdate();

            tx.commit();
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
        } finally {
            session.close();
        }
    }
    
    public int insertAccount(TaiKhoan acc) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC dbo.insertAccount :userName,:passWord,:type")
                    .addScalar("errorCode", IntegerType.INSTANCE)
                    .setString("userName", acc.getUserName())
                    .setString("passWord", acc.getPassWord())
                    .setString("type", acc.getAccountType());

            List result = query.list();
            tx.commit();
            return result != null && !result.isEmpty() ? (int) result.get(0) : 0;
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
        } finally {
            session.close();
        }
        return 0;
    }
    
    public int insertGroupAccount(String from, String to) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC dbo.insertGroupStudentAccount :from,:to")
                    .addScalar("errorCode", IntegerType.INSTANCE)
                    .setString("from", from)
                    .setString("to", to);

            List result = query.list();
            tx.commit();
            return result != null && !result.isEmpty() ? (int) result.get(0) : 0;
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
        } finally {
            session.close();
        }
        return 0;
    }
    
    public void removeGroupAccount(ArrayList<String> removeList) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            for(String userName: removeList) {
                query = (SQLQuery) session.createSQLQuery("DELETE FROM Users WHERE user_name=:userName")
                    .setString("userName", userName);
                query.executeUpdate();
            }

            tx.commit();
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
    }
    
    
    public List<TaiKhoan> getAccount(int firstResult) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT * FROM Users ORDER BY permission, user_name ASC;")
                    .addEntity(TaiKhoan.class);
            query.setFirstResult(firstResult);
            query.setMaxResults(maxResult);
            List result = query.list();
            tx.commit();
            return result;
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
        return null;
    }

    public int getTotalAccount() {
        return totalAccount;
    }

    public void setTotalAccount() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT COUNT(*) FROM Users");

            List result = query.list();
            tx.commit();
            totalAccount = result != null && !result.isEmpty() ? (int) result.get(0) : 0;
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
    }

    public int getMaxResult() {
        return maxResult;
    }

    public void setMaxResult(int maxResult) {
        this.maxResult = maxResult;
    }
    
    private int totalAccount = 0;
    private int maxResult = 0;   
}
