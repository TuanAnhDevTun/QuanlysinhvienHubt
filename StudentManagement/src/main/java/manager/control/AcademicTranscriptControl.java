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
import org.hibernate.HibernateException;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.FloatType;

/**
 *
 * @author Dell
 */
public class AcademicTranscriptControl {

    public AcademicTranscriptControl() {
    }

    public List<AcademicTranscriptEntity> getTranscriptByStudentCode(String mssv) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("SELECT * FROM BangdiemSV WHERE mssv=:mssv ORDER BY hoc_ky ASC")
                    .addEntity(AcademicTranscriptEntity.class)
                    .setString("mssv", mssv);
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

    public List<AcademicTranscriptEntity> getTranscriptForTeacherSc(String mssv, String teacher) {
        return getAssignedTranscript("d.mssv", mssv, teacher);
    }

    public List<AcademicTranscriptEntity> getTranscriptForTeacherCc(int classCode, String teacher) {
        return getAssignedTranscript("d.ma_lop_dk", classCode, teacher);
    }

    private List<AcademicTranscriptEntity> getAssignedTranscript(String column, Object value, String teacher) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT d.mssv, d.ma_lop_dk, d.hoc_ky, d.diem_qt, d.diem_ck, d.diem_chu, "
                    + "h.ten_hp, h.ma_hp, h.tinchi FROM dbo.DangKyLop d "
                    + "JOIN dbo.LopDK l ON l.ma_lop_dk = d.ma_lop_dk "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = l.ma_hp "
                    + "JOIN dbo.PhanQuyenLopDK p ON p.ma_lop_dk = d.ma_lop_dk "
                    + "WHERE p.ma_giaovien = :teacher AND " + column + " = :value "
                    + "ORDER BY d.hoc_ky, d.mssv, d.ma_lop_dk")
                    .addEntity(AcademicTranscriptEntity.class)
                    .setString("teacher", teacher)
                    .setParameter("value", value)
                    .list();
        } finally {
            session.close();
        }
    }

    public List<StudyResultEntity> getStudyResult(String mssv) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SQLQuery query;
            query = (SQLQuery) session.createSQLQuery("EXEC dbo.getKetQuaHocTap :mssv")
                    .addEntity(StudyResultEntity.class)
                    .setString("mssv", mssv);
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

    public void updateTranscript(List<AcademicTranscriptEntity> rows, String teacher) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            for (AcademicTranscriptEntity row : rows) {
                int updated = session.createSQLQuery(
                        "UPDATE d SET diem_qt = :diemQt, diem_ck = :diemCk "
                        + "FROM dbo.DangKyLop d WHERE d.mssv = :mssv AND d.ma_lop_dk = :classCode "
                        + "AND EXISTS (SELECT 1 FROM dbo.PhanQuyenLopDK p "
                        + "WHERE p.ma_lop_dk = d.ma_lop_dk AND p.ma_giaovien = :teacher)")
                        .setString("mssv", row.getMssv())
                        .setInteger("classCode", Integer.parseInt(row.getMaLopDK()))
                        .setParameter("diemQt", row.getDiemQt(), FloatType.INSTANCE)
                        .setParameter("diemCk", row.getDiemCk(), FloatType.INSTANCE)
                        .setString("teacher", teacher)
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
}
