/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.control;

import java.util.List;
import manager.entity.*;
import manager.util.TienIchHibernate;
import org.hibernate.HibernateException;
import org.hibernate.SQLQuery;
import org.hibernate.ScrollableResults;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.StringType;

/**
 *
 * @author Dell
 */
public final class DieuKhienDanhSachLop {
    public DieuKhienDanhSachLop() {
    }


    public List<String> getFacultyList() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT ten_khoa FROM KhoaVien ORDER BY ten_khoa ASC;")
                    .addScalar("ten_khoa", StringType.INSTANCE);
            
            tx.commit();
            return query.list();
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
    
    public List<String> getTermList() {
        Session session = manager.util.TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT DISTINCT "
                    + "RIGHT(ma_lop, NULLIF(CHARINDEX('K', REVERSE(ma_lop)), 0) - 1) AS khoa_hoc "
                    + "FROM dbo.LopSV WHERE CHARINDEX('K', REVERSE(ma_lop)) > 1 ORDER BY khoa_hoc DESC;")
                    .addScalar("khoa_hoc", StringType.INSTANCE);
            
            tx.commit();
            return query.list();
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
    
    public List<String> getClassNameList(String khoaHoc, String tenKhoa) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC [dbo].getDsTenLop :khoaHoc,:tenKhoa")
                    .addScalar("ten_lop", StringType.INSTANCE)
                    .setString("khoaHoc", khoaHoc)
                    .setString("tenKhoa", tenKhoa);
            
            tx.commit();

            return query.list();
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
    
    public List<SinhVienTrongLop> getClassList(String className, int firstResult) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT * FROM [dbo].DsLopSV WHERE ten_lop=:className")
                    .addEntity(SinhVienTrongLop.class)
                    .setString("className", className);
            query.setFirstResult(firstResult);
            query.setMaxResults(maxResult);
            tx.commit();

            return query.list();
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
    
    public List<SinhVienTrongLop> getListByStudentName(String studentName, int firstResult) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT * FROM [dbo].DsLopSV WHERE "
                    + "CHARINDEX(:studentName, STUFF(CONCAT("
                    + "CASE WHEN DsLopSV.ho IS NOT NULL THEN CONCAT(N' ', DsLopSV.ho) ELSE N'' END, "
                    + "CASE WHEN DsLopSV.dem IS NOT NULL THEN CONCAT(N' ', DsLopSV.dem) ELSE N'' END, "
                    + "CASE WHEN DsLopSV.ten IS NOT NULL THEN CONCAT(N' ', DsLopSV.ten) ELSE N'' END"
                    + "), 1, 1, N'')) > 0")
                    .addEntity(SinhVienTrongLop.class)
                    .setString("studentName", studentName);
            query.setFirstResult(firstResult);
            query.setMaxResults(maxResult);
            tx.commit();

            return query.list();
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
    
    public  List<SinhVienTrongLop> getListByStudentCode(String studentCode) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT * FROM [dbo].DsLopSV WHERE mssv=:studentCode")
                    .addEntity(SinhVienTrongLop.class)
                    .setString("studentCode", studentCode);
            
            tx.commit();

            return query.list();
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

    public int getMaxResult() {
        return maxResult;
    }
    
    public void setMaxResult(int maxResult) {
        this.maxResult = maxResult;
    }

    public int getTotalByStudentName() {
        return totalByStudentName;
    }

    public int getTotalByClass() {
        return totalByClass;
    }

    public void setTotalByStudentName(String studentName) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC [dbo].get_countByStudentName :studentName")
                    .setString("studentName", studentName);
            
            tx.commit();
            totalByStudentName = (int)query.list().get(0);
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
    }

    public void setTotalByClass(String className) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC [dbo].get_countByClass :className")
                    .setString("className", className);
            
            tx.commit();
            totalByClass = (int)query.list().get(0);
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
    }
    
    private int totalByStudentName = 0;
    private int totalByClass = 0;
    private int maxResult = 0;   
}
