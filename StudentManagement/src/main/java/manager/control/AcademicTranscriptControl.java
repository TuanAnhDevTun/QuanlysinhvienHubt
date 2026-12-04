/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package manager.control;

import java.util.List;
import manager.entity.AcademicTranscriptEntity;
import manager.entity.StudyResultEntity;
import manager.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.FloatType;
import org.hibernate.type.StringType;

/**
 *
 * @author Dell
 */
public class AcademicTranscriptControl {

    public AcademicTranscriptControl() {
    }

    public List<AcademicTranscriptEntity> getTranscriptByStudentCode(String mssv) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT d.mssv, d.ma_lop_dk, d.hoc_ky, d.diem_qt, d.diem_ck, d.diem_chu, "
                    + "d.diem_chuyen_can, d.diem_kiem_tra, "
                    + "h.ten_hp, h.ma_hp, h.tinchi FROM dbo.DangKyLop d "
                    + "JOIN dbo.LopDK l ON l.ma_lop_dk = d.ma_lop_dk "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp "
                    + "WHERE d.mssv = :mssv ORDER BY d.hoc_ky, h.ma_hp")
                    .addEntity(AcademicTranscriptEntity.class)
                    .setString("mssv", mssv).list();
        } finally {
            session.close();
        }
    }

    public List<AcademicTranscriptEntity> getTranscriptForTeacherSc(String mssv, String teacher) {
        return getManagedTranscript("d.mssv", mssv, teacher, false);
    }

    public List<AcademicTranscriptEntity> getTranscriptForTeacherCc(int classCode, String teacher) {
        return getManagedTranscript("d.ma_lop_dk", classCode, teacher, false);
    }

    public List<AcademicTranscriptEntity> findManagedTranscript(int filter, String value, String user, boolean admin) {
        switch (filter) {
            case 0: return getManagedTranscript("d.mssv", value, user, admin);
            case 1: return getManagedTranscript("d.ma_lop_dk", Integer.parseInt(value), user, admin);
            case 2: return getManagedTranscript("h.ma_hp", value, user, admin);
            default: throw new IllegalArgumentException("Bộ lọc kết quả không hợp lệ.");
        }
    }

    private List<AcademicTranscriptEntity> getManagedTranscript(String column, Object value, String user, boolean admin) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT d.mssv, d.ma_lop_dk, d.hoc_ky, d.diem_qt, d.diem_ck, d.diem_chu, "
                    + "d.diem_chuyen_can, d.diem_kiem_tra, "
                    + "h.ten_hp, h.ma_hp, h.tinchi FROM dbo.DangKyLop d "
                    + "JOIN dbo.LopDK l ON l.ma_lop_dk = d.ma_lop_dk "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp "
                    + "WHERE " + accessCheck(admin) + " AND " + column + " = :value "
                    + "ORDER BY d.hoc_ky, d.mssv, d.ma_lop_dk")
                    .addEntity(AcademicTranscriptEntity.class)
                    .setString("user", user)
                    .setParameter("value", value)
                    .list();
        } finally {
            session.close();
        }
    }

    public List<StudyResultEntity> getStudyResult(String mssv) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("EXEC dbo.getKetQuaHocTap :mssv")
                    .addEntity(StudyResultEntity.class)
                    .setString("mssv", mssv).list();
        } finally {
            session.close();
        }
    }

    public void updateTranscript(List<AcademicTranscriptEntity> rows, String teacher) {
        updateTranscript(rows, teacher, false);
    }

    public void createTranscript(String student, int classCode, String term, String administrator) {
        Session session = HibernateUtil.getSessionFactory().openSession();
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

    public void updateTranscript(List<AcademicTranscriptEntity> rows, String user, boolean admin) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            for (AcademicTranscriptEntity row : rows) {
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
