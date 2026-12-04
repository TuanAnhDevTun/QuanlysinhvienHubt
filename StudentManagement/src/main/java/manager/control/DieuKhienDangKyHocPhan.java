package manager.control;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import manager.entity.DangKyHocPhan;
import manager.util.TienIchHibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.IntegerType;
import org.hibernate.type.StringType;

public class DieuKhienDangKyHocPhan {
    private static final String DIEM_DAT = "('A+','A','B+','B','C+','C','D+','D')";
    private static final String CHUA_HOC_TRUOC =
            "NOT EXISTS (SELECT 1 FROM dbo.BangdiemSV b WHERE b.mssv = :student AND b.ma_hp = r.ma_hpdk "
            + "AND b.hoc_ky < :semester AND (r.loai_dk <> 't' OR b.diem_chu IN " + DIEM_DAT + "))";

    public static final class GoiYHocPhan {
        public final DangKyHocPhan hocPhan;
        public final boolean daDat;
        private final List<String> dieuKien = new ArrayList<>();
        private final List<String> songHanh = new ArrayList<>();

        GoiYHocPhan(DangKyHocPhan hocPhan, boolean daDat) {
            this.hocPhan = hocPhan;
            this.daDat = daDat;
        }

        public String dieuKienConThieu(Collection<String> banNhap) {
            List<String> thieu = new ArrayList<>(dieuKien);
            for (String ma : songHanh) {
                if (!banNhap.contains(ma)) {
                    thieu.add("Song hành: " + ma);
                }
            }
            return String.join("; ", thieu);
        }

        public boolean coTheThem() {
            return dieuKien.isEmpty();
        }
    }

    public String getProgramLabel(String student) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return (String) session.createSQLQuery("SELECT CONCAT(p.ma_ctdt, N' — ', p.ten_ctdt) AS program "
                    + "FROM dbo.SinhVien s JOIN dbo.ChuongTrinhDT p ON p.ma_ctdt = s.ma_ctdt WHERE s.mssv = :student")
                    .addScalar("program", StringType.INSTANCE).setString("student", student).uniqueResult();
        } finally {
            session.close();
        }
    }

    public List<GoiYHocPhan> getSuggestions(String student, String semester) {
        List<DangKyHocPhan> modules = getAvailableModules(student);
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            List<String> passed = session.createSQLQuery(
                    "SELECT DISTINCT ma_hp FROM dbo.BangdiemSV WHERE mssv = :student "
                    + "AND hoc_ky < :semester AND diem_chu IN " + DIEM_DAT)
                    .addScalar("ma_hp", StringType.INSTANCE).setString("student", student)
                    .setString("semester", semester).list();
            Set<String> passedCodes = new LinkedHashSet<>(passed);
            Map<String, GoiYHocPhan> suggestions = new LinkedHashMap<>();
            for (DangKyHocPhan module : modules) {
                suggestions.put(module.getMaHp(), new GoiYHocPhan(module, passedCodes.contains(module.getMaHp())));
            }
            List<Object[]> requirements = session.createSQLQuery(
                    "SELECT r.ma_hp, r.ma_hpdk, r.loai_dk FROM dbo.SinhVien s "
                    + "JOIN dbo.HocPhanCTDT p ON p.ma_ctdt = s.ma_ctdt "
                    + "JOIN dbo.RangBuocHP r ON r.ma_hp = p.ma_hp "
                    + "WHERE s.mssv = :student AND r.loai_dk IN ('h','t','s') AND " + CHUA_HOC_TRUOC
                    + " ORDER BY r.ma_hp, r.ma_hpdk")
                    .addScalar("ma_hp", StringType.INSTANCE).addScalar("ma_hpdk", StringType.INSTANCE)
                    .addScalar("loai_dk", StringType.INSTANCE).setString("student", student)
                    .setString("semester", semester).list();
            for (Object[] row : requirements) {
                GoiYHocPhan suggestion = suggestions.get(row[0]);
                if (suggestion == null) {
                    continue;
                }
                String required = (String) row[1];
                if ("s".equals(row[2])) {
                    suggestion.songHanh.add(required);
                } else {
                    suggestion.dieuKien.add(("t".equals(row[2]) ? "Tiên quyết: " : "Học trước: ") + required);
                }
            }
            return new ArrayList<>(suggestions.values());
        } finally {
            session.close();
        }
    }

    public List<String> getSemesterList() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT hoc_ky FROM dbo.HocKyMoDK ORDER BY hoc_ky DESC")
                    .addScalar("hoc_ky", StringType.INSTANCE).list();
        } finally {
            session.close();
        }
    }

    public List<DangKyHocPhan> getRegisteredModule(String studentCode, String semester) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery(
                    "SELECT r.*, h.ten_hp, h.tinchi FROM dbo.DangKyHP r JOIN dbo.HocPhan h ON h.ma_hp = r.ma_hp "
                    + "WHERE r.mssv = :student AND r.hoc_ky = :semester ORDER BY h.ma_hp")
                    .addEntity(DangKyHocPhan.class).setString("student", studentCode)
                    .setString("semester", semester).list();
        } finally {
            session.close();
        }
    }

    public List<DangKyHocPhan> getAvailableModules(String studentCode) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            List<Object[]> rows = session.createSQLQuery(
                    "SELECT h.ma_hp, h.ten_hp, h.tinchi FROM dbo.SinhVien s "
                    + "JOIN dbo.HocPhanCTDT p ON p.ma_ctdt = s.ma_ctdt "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = p.ma_hp WHERE s.mssv = :student ORDER BY h.ma_hp")
                    .addScalar("ma_hp", StringType.INSTANCE).addScalar("ten_hp", StringType.INSTANCE)
                    .addScalar("tinchi", IntegerType.INSTANCE).setString("student", studentCode).list();
            List<DangKyHocPhan> modules = new ArrayList<>(rows.size());
            for (Object[] row : rows) {
                DangKyHocPhan module = new DangKyHocPhan();
                module.setMaHp((String) row[0]);
                module.setTenHp((String) row[1]);
                module.setTinChi((Integer) row[2]);
                modules.add(module);
            }
            return modules;
        } finally {
            session.close();
        }
    }

    public void saveRegistration(String student, String semester, Collection<String> original, Collection<String> requested) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            if (session.createSQLQuery("SELECT mssv FROM dbo.SinhVien WITH (UPDLOCK, HOLDLOCK) WHERE mssv = :student")
                    .addScalar("mssv", StringType.INSTANCE).setString("student", student).uniqueResult() == null) {
                throw new IllegalArgumentException("Tài khoản chưa có hồ sơ sinh viên.");
            }
            if (session.createSQLQuery("SELECT hoc_ky FROM dbo.HocKyMoDK WITH (HOLDLOCK) WHERE hoc_ky = :semester")
                    .addScalar("hoc_ky", StringType.INSTANCE).setString("semester", semester).uniqueResult() == null) {
                throw new IllegalArgumentException("Học kỳ đã đóng đăng ký.");
            }
            List<String> saved = session.createSQLQuery(
                    "SELECT ma_hp FROM dbo.DangKyHP WHERE mssv = :student AND hoc_ky = :semester")
                    .addScalar("ma_hp", StringType.INSTANCE).setString("student", student)
                    .setString("semester", semester).list();
            Set<String> before = new LinkedHashSet<>(saved);
            Set<String> after = new LinkedHashSet<>(requested);
            if (!before.equals(new LinkedHashSet<>(original))) {
                throw new IllegalArgumentException("Danh sách đã thay đổi. Tải lại trước khi lưu.");
            }
            for (String code : before) {
                if (!after.contains(code)) {
                    session.createSQLQuery("DELETE dbo.DangKyHP WHERE mssv = :student AND hoc_ky = :semester AND ma_hp = :code")
                            .setString("student", student).setString("semester", semester).setString("code", code)
                            .executeUpdate();
                }
            }
            for (String code : after) {
                if (!before.contains(code)) {
                    Object eligible = session.createSQLQuery(
                            "SELECT h.ma_hp FROM dbo.SinhVien s JOIN dbo.HocPhanCTDT h ON h.ma_ctdt = s.ma_ctdt "
                            + "WHERE s.mssv = :student AND h.ma_hp = :code")
                            .addScalar("ma_hp", StringType.INSTANCE).setString("student", student)
                            .setString("code", code).uniqueResult();
                    if (eligible == null) {
                        throw new IllegalArgumentException(code + " không thuộc chương trình đào tạo.");
                    }
                    session.createSQLQuery(
                            "INSERT dbo.DangKyHP (mssv, ma_hp, hoc_ky, ngay_dk) "
                            + "VALUES (:student, :code, :semester, CONVERT(date, GETDATE()))")
                            .setString("student", student).setString("semester", semester).setString("code", code)
                            .executeUpdate();
                }
            }

            String missing = (String) session.createSQLQuery(
                    "SELECT TOP (1) r.ma_hp + N': thiếu học phần ' "
                    + "+ CASE r.loai_dk WHEN 't' THEN N'tiên quyết ' WHEN 'h' THEN N'học trước ' ELSE N'song hành ' END "
                    + "+ r.ma_hpdk AS requirement "
                    + "FROM dbo.DangKyHP d JOIN dbo.RangBuocHP r ON r.ma_hp = d.ma_hp "
                    + "WHERE d.mssv = :student AND d.hoc_ky = :semester AND r.loai_dk IN ('h','t','s') "
                    + "AND " + CHUA_HOC_TRUOC + " "
                    + "AND NOT (r.loai_dk = 's' AND EXISTS (SELECT 1 FROM dbo.DangKyHP p WHERE p.mssv = d.mssv "
                    + "AND p.hoc_ky = d.hoc_ky AND p.ma_hp = r.ma_hpdk)) ORDER BY r.ma_hp, r.ma_hpdk")
                    .addScalar("requirement", StringType.INSTANCE).setString("student", student)
                    .setString("semester", semester).uniqueResult();
            if (missing != null) {
                throw new IllegalArgumentException(missing + ".");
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
}
