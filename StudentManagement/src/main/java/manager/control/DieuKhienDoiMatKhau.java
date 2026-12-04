package manager.control;

import manager.util.TienIchHibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class DieuKhienDoiMatKhau {
    private final String userName;

    public DieuKhienDoiMatKhau(String userName) {
        this.userName = userName;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            int changed = session.createSQLQuery(
                    "UPDATE dbo.Users SET pass_word = :newPassword "
                    + "WHERE user_name = :userName AND pass_word = :oldPassword")
                    .setString("userName", userName)
                    .setString("oldPassword", oldPassword)
                    .setString("newPassword", newPassword)
                    .executeUpdate();
            transaction.commit();
            return changed == 1;
        } catch (RuntimeException failure) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw failure;
        } finally {
            session.close();
        }
    }
}
