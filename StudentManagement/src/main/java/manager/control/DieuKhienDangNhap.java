/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.control;
import manager.ui.FrmDangNhap;
import manager.entity.KetQuaDangNhap;
import java.util.List;
import manager.LoaiNguoiDung;
import manager.util.TienIchHibernate;
import org.hibernate.CacheMode;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.hibernate.type.IntegerType;

/**
 *
 * @author Dell
 */


public class DieuKhienDangNhap {
    private final FrmDangNhap loginUI;
    private final KetQuaDangNhap loginEntity;
    private String userName;
    private String passWord;
    
    public void setLoginParameter(String userName, String passWord) {
        this.userName = userName;
        this.passWord = passWord;
    }

    public DieuKhienDangNhap(FrmDangNhap loginUI) {
        loginEntity = new KetQuaDangNhap();
        this.loginUI = loginUI;
    }

    public LoaiNguoiDung check_login() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
         
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC [dbo].checkLogin :userName, :passWord")
                    .addScalar("retVal", IntegerType.INSTANCE)
                    .setParameter("userName", userName)
                    .setParameter("passWord", passWord)
                    .setResultTransformer(Transformers.aliasToBean(KetQuaDangNhap.class))
                    .setCacheMode(CacheMode.GET);

            List result = query.list();
            tx.commit();
            if (result == null || result.isEmpty()) {
                return null;
            }
            int retVal = ((KetQuaDangNhap) result.get(0)).getRetVal();
            return LoaiNguoiDung.getType(retVal);
        } catch (HibernateException he) {
            if (tx != null) {
                tx.rollback();
            }
            throw he;
        } finally {
            session.close();
        }
    }
}
