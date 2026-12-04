/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.control;

import java.util.List;
import manager.entity.ThongTinSinhVien;
import manager.util.TienIchHibernate;
import org.hibernate.CacheMode;
import org.hibernate.HibernateException;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 *
 * @author Dell
 */
public class DieuKhienThongTin {
    private final ThongTinSinhVien informationEntity;
    private String mssv;

    public String getMssv() {
        return mssv;
    }

    public void setMssv(String mssv) {
        this.mssv = mssv;
    }

    public DieuKhienThongTin(String mssv) {
        this.mssv = mssv;
        informationEntity = new ThongTinSinhVien();
    }

    public ThongTinSinhVien getInformation() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC [dbo].getThongTinSv :mssv")
                    .addEntity(ThongTinSinhVien.class)
                    .setParameter("mssv", mssv);

            List result = query.list();
            tx.commit();

            if (result == null || result.isEmpty()) {
                return null;
            }
            return (ThongTinSinhVien) result.get(0);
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
    
    public void setInfo(String email, String address, String phoneNumber) {
        if(email.equals("")) {
            informationEntity.setEmail(null);
        } else {
            informationEntity.setEmail(email);
        }
        if(address.equals("")) {
            informationEntity.setDiaChi(null);
        } else {
            informationEntity.setDiaChi(address);
        }
        if(phoneNumber.equals("")) {
            informationEntity.setSoDT(null);
        } else {
            informationEntity.setSoDT(phoneNumber);
        }
    }
    
    public boolean update() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            
            query = (SQLQuery) session.createSQLQuery("UPDATE [dbo].SinhVien "
                    + "SET dia_chi=:dia_chi,email=:email,so_dt=:so_dt WHERE mssv=:mssv")
                    .setString("dia_chi", informationEntity.getDiaChi())
                    .setString("email", informationEntity.getEmail())
                    .setString("so_dt", informationEntity.getSoDT())
                    .setString("mssv", mssv);
            
            int affected = query.executeUpdate();
            tx.commit();
            return affected == 1;
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
        return false;
    }
    
    public boolean changePassword(String oldPass, String newPass) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
         
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC [dbo].changePassword"
                    + " :oldPass, :newPass, :userName")
                    .setString("userName", mssv)
                    .setString("newPass", newPass)
                    .setString("oldPass", oldPass)
                    .setCacheMode(CacheMode.GET);

            List result = query.list();
            tx.commit();
            if (result == null || result.isEmpty()) {
                return false;
            }
            int retVal = (int) result.get(0);
            return retVal == 0;
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            he.printStackTrace();
        } finally {
            session.close();
        }
        return false;
    }
}
