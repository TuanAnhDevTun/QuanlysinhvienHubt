/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.control;

import java.util.List;
import manager.entity.BangDiemHocPhan;
import manager.entity.KetQuaHocTap;
import manager.util.TienIchHibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.FloatType;
import org.hibernate.type.IntegerType;
import org.hibernate.type.StringType;

/**
 *
 * @author Dell
 */
public class DieuKhienBangDiem {

    public DieuKhienBangDiem() {
    }

    public List<BangDiemHocPhan> getTranscriptByStudentCode(String mssv) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT d.mssv, d.ma_lop_dk, d.hoc_ky, d.diem_qt, d.diem_ck, d.diem_chu, "
                    + "d.diem_chuyen_can, d.diem_kiem_tra, "
                    + "h.ten_hp, h.ma_hp, h.tinchi FROM dbo.DangKyLop d "
                    + "JOIN dbo.LopDK l ON l.ma_lop_dk = d.ma_lop_dk "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp "
                    + "WHERE d.mssv = :mssv ORDER BY d.hoc_ky, h.ma_hp")
                    .addEntity(BangDiemHocPhan.class)
                    .setString("mssv", mssv).list();
        } finally {
            session.close();
        }
    }

    public List<BangDiemHocPhan> getTranscriptForTeacherSc(String mssv, String teacher) {
        return getManagedTranscript("d.mssv", mssv, teacher, false);
    }

    public List<BangDiemHocPhan> getTranscriptForTeacherCc(int classCode, String teacher) {
        return getManagedTranscript("d.ma_lop_dk", classCode, teacher, false);
    }

    public List<BangDiemHocPhan> findManagedTranscript(int filter, String value, String user, boolean admin) {
        switch (filter) {
            case 0: return getManagedTranscript("d.mssv", value, user, admin);
            case 1: return getManagedTranscript("d.ma_lop_dk", Integer.parseInt(value), user, admin);
            case 2: return getManagedTranscript("h.ma_hp", value, user, admin);
            default: throw new IllegalArgumentException("Bộ lọc kết quả không hợp lệ.");
        }
    }

    private List<BangDiemHocPhan> getManagedTranscript(String column, Object value, String user, boolean admin) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT d.mssv, d.ma_lop_dk, d.hoc_ky, d.diem_qt, d.diem_ck, d.diem_chu, "
                    + "d.diem_chuyen_can, d.diem_kiem_tra, "
                    + "h.ten_hp, h.ma_hp, h.tinchi FROM dbo.DangKyLop d "
                    + "JOIN dbo.LopDK l ON l.ma_lop_dk = d.ma_lop_dk "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp "
                    + "WHERE " + accessCheck(admin) + " AND " + column + " = :value "
                    + "ORDER BY d.hoc_ky, d.mssv, d.ma_lop_dk")
                    .addEntity(BangDiemHocPhan.class)
                    .setString("user", user)
                    .setParameter("value", value)
                    .list();
        } finally {
            session.close();
        }
    }

    public List<KetQuaHocTap> getStudyResult(String mssv) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("EXEC dbo.getKetQuaHocTap :mssv")
                    .addEntity(KetQuaHocTap.class)
                    .setString("mssv", mssv).list();
        } finally {
            session.close();
        }
    }

    public List<Object[]> findResultStudents(String administrator) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT s.mssv, CONCAT(s.ho, N' ', COALESCE(NULLIF(s.dem, N'') + N' ', N''), s.ten) AS ho_ten, "
                    + "l.ten_lop, p.ten_ctdt FROM dbo.SinhVien s JOIN dbo.LopSV l ON l.ma_lop = s.ma_lop "
                    + "JOIN dbo.ChuongTrinhDT p ON p.ma_ctdt = s.ma_ctdt WHERE " + accessCheck(true)
                    + " ORDER BY s.ten, s.ho, s.mssv")
                    .addScalar("mssv", StringType.INSTANCE).addScalar("ho_ten", StringType.INSTANCE)
                    .addScalar("ten_lop", StringType.INSTANCE).addScalar("ten_ctdt", StringType.INSTANCE)
                    .setString("user", administrator).list();
        } finally {
            session.close();
        }
    }

    public List<Object[]> findResultClasses(String student, String term, String administrator) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT l.ma_lop_dk, h.ma_hp, h.ten_hp, known.hoc_ky, "
                    + "CASE WHEN EXISTS (SELECT 1 FROM dbo.DangKyHP r WHERE r.mssv = :student AND r.ma_hp = h.ma_hp "
                    + "AND (:term = '' OR r.hoc_ky = :term)) THEN 0 "
                    + "WHEN EXISTS (SELECT 1 FROM dbo.SinhVien s JOIN dbo.HocPhanCTDT p ON p.ma_ctdt = s.ma_ctdt "
                    + "WHERE s.mssv = :student AND p.ma_hp = h.ma_hp) THEN 1 ELSE 2 END AS muc_goi_y "
                    + "FROM dbo.LopDK l JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp "
                    + "OUTER APPLY (SELECT CASE WHEN MIN(d.hoc_ky) = MAX(d.hoc_ky) THEN MIN(d.hoc_ky) END AS hoc_ky "
                    + "FROM dbo.DangKyLop d WHERE d.ma_lop_dk = l.ma_lop_dk) known "
                    + "WHERE " + accessCheck(true) + " AND NOT EXISTS (SELECT 1 FROM dbo.DangKyLop d "
                    + "WHERE d.ma_lop_dk = l.ma_lop_dk AND d.mssv = :student) "
                    + "ORDER BY muc_goi_y, h.ma_hp, l.ma_lop_dk")
                    .addScalar("ma_lop_dk", IntegerType.INSTANCE).addScalar("ma_hp", StringType.INSTANCE)
                    .addScalar("ten_hp", StringType.INSTANCE).addScalar("hoc_ky", StringType.INSTANCE)
                    .addScalar("muc_goi_y", IntegerType.INSTANCE).setString("student", student)
                    .setString("term", term).setString("user", administrator).list();
        } finally {
            session.close();
        }
    }

    public void updateTranscript(List<BangDiemHocPhan> rows, String teacher) {
        updateTranscript(rows, teacher, false);
    }

    public void createTranscript(String student, int classCode, String term, String administrator) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            if (session.createSQLQuery("SELECT mssv FROM dbo.SinhVien WHERE mssv = :student")
                    .addScalar("mssv", StringType.INSTANCE).setString("student", student).uniqueResult() == null) {
                throw new IllegalArgumentException("student");
            }
            if (session.createSQLQuery("SELECT ma_lop_dk FROM dbo.LopDK WHERE ma_lop_dk = :classCode")
                    .setInteger("classCode", classCode).uniqueResult() == null) {
                throw new IllegalArgumentException("class");
            }
            if (session.createSQLQuery("SELECT mssv FROM dbo.DangKyLop WITH (UPDLOCK, HOLDLOCK) "
                    + "WHERE mssv = :student AND ma_lop_dk = :classCode")
                    .addScalar("mssv", StringType.INSTANCE).setString("student", student).setInteger("classCode", classCode)
                    .uniqueResult() != null) {
                throw new IllegalArgumentException("duplicate");
            }
            int inserted = session.createSQLQuery("INSERT dbo.DangKyLop (mssv, ma_lop_dk, hoc_ky) "
                    + "SELECT :student, :classCode, :term WHERE " + accessCheck(true))
                    .setString("student", student).setInteger("classCode", classCode)
                    .setString("term", term).setString("user", administrator).executeUpdate();
            if (inserted != 1) {
                throw new IllegalStateException("Tài khoản không có quyền tạo kết quả.");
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

    public void updateTranscript(List<BangDiemHocPhan> rows, String user, boolean admin) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            for (BangDiemHocPhan row : rows) {
                int updated = session.createSQLQuery(
                        "UPDATE d SET diem_qt = :diemQt, diem_ck = :diemCk, diem_chu = :grade, "
                        + "diem_chuyen_can = :attendance, diem_kiem_tra = :test "
                        + "FROM dbo.DangKyLop d WHERE d.mssv = :mssv AND d.ma_lop_dk = :classCode "
                        + "AND " + accessCheck(admin))
                        .setString("mssv", row.getMssv())
                        .setInteger("classCode", Integer.parseInt(row.getMaLopDK()))
                        .setParameter("diemQt", row.getDiemQt(), FloatType.INSTANCE)
                        .setParameter("diemCk", row.getDiemCk(), FloatType.INSTANCE)
                        .setParameter("grade", row.getDiemChu(), StringType.INSTANCE)
                        .setParameter("attendance", row.getDiemChuyenCan(), FloatType.INSTANCE)
                        .setParameter("test", row.getDiemKiemTra(), FloatType.INSTANCE)
                        .setString("user", user)
                        .executeUpdate();
                if (updated != 1) {
                    throw new IllegalStateException("Lớp học phần không còn thuộc phân công của giảng viên.");
                }
            }
            tx.commit();
        } catch (RuntimeException exception) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw exception;
        } finally {
            session.close();
        }
    }

    private static String accessCheck(boolean admin) {
        return admin
                ? "EXISTS (SELECT 1 FROM dbo.Users u WHERE u.user_name = :user AND u.permission = 'a')"
                : "EXISTS (SELECT 1 FROM dbo.PhanQuyenLopDK p JOIN dbo.Users u ON u.user_name = p.ma_giaovien "
                    + "WHERE p.ma_lop_dk = d.ma_lop_dk AND p.ma_giaovien = :user AND u.permission = 'g')";
    }
}
