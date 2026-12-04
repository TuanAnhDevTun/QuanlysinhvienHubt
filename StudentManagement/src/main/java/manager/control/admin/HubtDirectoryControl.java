package manager.control.admin;

import java.sql.Date;
import java.util.List;
import manager.util.HibernateUtil;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.IntegerType;
import org.hibernate.type.StringType;

public class HubtDirectoryControl {
    public List<?> findFaculties() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT ma_khoa, ten_khoa FROM dbo.KhoaVien ORDER BY ten_khoa, ma_khoa")
                    .addScalar("ma_khoa", StringType.INSTANCE)
                    .addScalar("ten_khoa", StringType.INSTANCE).list();
        } finally {
            session.close();
        }
    }

    public List<?> findStudents(String keyword, String facultyCode) {
        return findStudents(keyword, facultyCode, "", "");
    }

    public List<?> findStudents(String keyword, String facultyCode, String cohort, String classCode) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT s.mssv, CONCAT(s.ho, N' ', COALESCE(s.dem + N' ', N''), s.ten) AS ho_ten, "
                    + "l.ten_lop, k.ten_khoa, s.email, s.ho, s.dem, s.ten, "
                    + "CONVERT(char(10), s.ngay_sinh, 23) AS ngay_sinh, s.ma_lop, s.ma_ctdt "
                    + "FROM dbo.SinhVien s JOIN dbo.LopSV l ON l.ma_lop = s.ma_lop "
                    + "JOIN dbo.KhoaVien k ON k.ma_khoa = l.ma_khoa "
                    + "WHERE (:faculty = '' OR k.ma_khoa = :faculty) "
                    + "AND (:cohort = '' OR RIGHT(l.ma_lop, NULLIF(CHARINDEX('K', REVERSE(l.ma_lop)), 0) - 1) = :cohort) "
                    + "AND (:classCode = '' OR l.ma_lop = :classCode) "
                    + "AND (:keyword = '' OR CHARINDEX(:keyword, s.mssv) > 0 "
                    + "OR CHARINDEX(:keyword, CONCAT(s.ho, N' ', COALESCE(s.dem + N' ', N''), s.ten)) > 0) "
                    + "ORDER BY s.ten, s.ho, s.mssv")
                    .addScalar("mssv", StringType.INSTANCE)
                    .addScalar("ho_ten", StringType.INSTANCE)
                    .addScalar("ten_lop", StringType.INSTANCE)
                    .addScalar("ten_khoa", StringType.INSTANCE)
                    .addScalar("email", StringType.INSTANCE)
                    .addScalar("ho", StringType.INSTANCE)
                    .addScalar("dem", StringType.INSTANCE)
                    .addScalar("ten", StringType.INSTANCE)
                    .addScalar("ngay_sinh", StringType.INSTANCE)
                    .addScalar("ma_lop", StringType.INSTANCE)
                    .addScalar("ma_ctdt", IntegerType.INSTANCE)
                    .setString("faculty", facultyCode)
                    .setString("cohort", cohort)
                    .setString("classCode", classCode)
                    .setString("keyword", keyword).list();
        } finally {
            session.close();
        }
    }

    public List<?> findClasses(String facultyCode, String cohort) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT ma_lop, ten_lop FROM dbo.LopSV "
                    + "WHERE (:faculty = '' OR ma_khoa = :faculty) "
                    + "AND (:cohort = '' OR RIGHT(ma_lop, NULLIF(CHARINDEX('K', REVERSE(ma_lop)), 0) - 1) = :cohort) "
                    + "ORDER BY ten_lop, ma_lop").addScalar("ma_lop", StringType.INSTANCE)
                    .addScalar("ten_lop", StringType.INSTANCE).setString("faculty", facultyCode)
                    .setString("cohort", cohort).list();
        } finally {
            session.close();
        }
    }

    public void saveFaculty(String code, String name, boolean editing) {
        String sql = editing
                ? "UPDATE dbo.KhoaVien SET ten_khoa = :name WHERE ma_khoa = :code"
                : "INSERT INTO dbo.KhoaVien (ma_khoa, ten_khoa) VALUES (:code, :name)";
        write(sql, new String[]{"code", "name"}, new Object[]{code, name});
    }

    public void saveStudent(String code, String surname, String middleName, String name,
            Date birthDate, String classCode, int programCode, boolean editing) {
        String sql = editing
                ? "UPDATE dbo.SinhVien SET ho = :surname, dem = :middleName, ten = :name, "
                    + "ngay_sinh = :birth, ma_lop = :classCode, ma_ctdt = :program WHERE mssv = :code"
                : "INSERT INTO dbo.SinhVien (mssv, ho, dem, ten, ngay_sinh, ma_lop, ma_ctdt) "
                    + "SELECT :code, :surname, :middleName, :name, :birth, :classCode, :program "
                    + "WHERE EXISTS (SELECT 1 FROM dbo.Users WHERE user_name = :code AND permission = 's')";
        write(sql, new String[]{"code", "surname", "middleName", "name", "birth", "classCode", "program"},
                new Object[]{code, surname, middleName, name, birthDate, classCode, programCode});
    }

    private void write(String sql, String[] names, Object[] values) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Transaction transaction = session.beginTransaction();
            try {
                SQLQuery query = session.createSQLQuery(sql);
                for (int i = 0; i < names.length; i++) {
                    query.setParameter(names[i], values[i]);
                }
                if (query.executeUpdate() != 1) {
                    throw new IllegalStateException("Không tìm thấy bản ghi hoặc tài khoản sinh viên.");
                }
                transaction.commit();
            } catch (RuntimeException exception) {
                transaction.rollback();
                throw exception;
            }
        } finally {
            session.close();
        }
    }
}
