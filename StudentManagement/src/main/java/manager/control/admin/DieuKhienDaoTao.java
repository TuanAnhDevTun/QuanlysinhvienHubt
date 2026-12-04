package manager.control.admin;

import java.sql.Date;
import java.util.List;
import manager.util.TienIchHibernate;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.type.IntegerType;
import org.hibernate.type.DoubleType;
import org.hibernate.type.StringType;

public class DieuKhienDaoTao {
    public List<?> findFaculties() {
        Session session = TienIchHibernate.getSessionFactory().openSession();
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
        Session session = TienIchHibernate.getSessionFactory().openSession();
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
        Session session = TienIchHibernate.getSessionFactory().openSession();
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

    public List<?> facultyDetails(String keyword) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT k.ma_khoa, k.ten_khoa, "
                    + "(SELECT COUNT(*) FROM dbo.LopSV l WHERE l.ma_khoa = k.ma_khoa) AS class_count, "
                    + "(SELECT COUNT(*) FROM dbo.SinhVien s JOIN dbo.LopSV l ON l.ma_lop = s.ma_lop "
                    + "WHERE l.ma_khoa = k.ma_khoa) AS student_count, "
                    + "(SELECT COUNT(*) FROM dbo.HocPhan h WHERE h.ma_khoa = k.ma_khoa) AS course_count "
                    + "FROM dbo.KhoaVien k WHERE :keyword = '' OR CHARINDEX(:keyword, k.ma_khoa) > 0 "
                    + "OR CHARINDEX(:keyword, k.ten_khoa) > 0 ORDER BY k.ten_khoa, k.ma_khoa")
                    .addScalar("ma_khoa", StringType.INSTANCE).addScalar("ten_khoa", StringType.INSTANCE)
                    .addScalar("class_count", IntegerType.INSTANCE).addScalar("student_count", IntegerType.INSTANCE)
                    .addScalar("course_count", IntegerType.INSTANCE).setString("keyword", keyword).list();
        } finally {
            session.close();
        }
    }

    public List<?> courseDetails(String keyword, String faculty) {
        return courseDetails(keyword, faculty, null);
    }

    public List<?> courseDetails(String keyword, String faculty, Integer program) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT h.ma_hp, h.ten_hp, k.ten_khoa, h.thoi_luong, h.tinchi, "
                    + "h.tinchi_hocphi, h.trong_so, h.ma_khoa FROM dbo.HocPhan h "
                    + "LEFT JOIN dbo.KhoaVien k ON k.ma_khoa = h.ma_khoa "
                    + "WHERE (:faculty = '' OR h.ma_khoa = :faculty) "
                    + "AND (:program IS NULL OR EXISTS (SELECT 1 FROM dbo.HocPhanCTDT p "
                    + "WHERE p.ma_hp = h.ma_hp AND p.ma_ctdt = :program)) AND "
                    + "(:keyword = '' OR CHARINDEX(:keyword, h.ma_hp) > 0 OR CHARINDEX(:keyword, h.ten_hp) > 0) "
                    + "ORDER BY h.ma_hp")
                    .addScalar("ma_hp", StringType.INSTANCE).addScalar("ten_hp", StringType.INSTANCE)
                    .addScalar("ten_khoa", StringType.INSTANCE).addScalar("thoi_luong", StringType.INSTANCE)
                    .addScalar("tinchi", IntegerType.INSTANCE).addScalar("tinchi_hocphi", DoubleType.INSTANCE)
                    .addScalar("trong_so", DoubleType.INSTANCE).addScalar("ma_khoa", StringType.INSTANCE)
                    .setString("keyword", keyword).setString("faculty", faculty)
                    .setParameter("program", program, IntegerType.INSTANCE).list();
        } finally {
            session.close();
        }
    }

    public void saveCourse(String code, String name, String faculty, String duration, int credits,
            double tuitionCredits, double examWeight, boolean editing) {
        String sql = editing
                ? "UPDATE dbo.HocPhan SET ten_hp = :name, ma_khoa = :faculty, thoi_luong = :duration, "
                    + "tinchi = :credits, tinchi_hocphi = :tuition, trong_so = :weight WHERE ma_hp = :code"
                : "INSERT dbo.HocPhan (ma_hp, ten_hp, ma_khoa, thoi_luong, tinchi, tinchi_hocphi, trong_so) "
                    + "VALUES (:code, :name, :faculty, :duration, :credits, :tuition, :weight)";
        write(sql, new String[]{"code", "name", "faculty", "duration", "credits", "tuition", "weight"},
                new Object[]{code, name, faculty, duration, credits, tuitionCredits, examWeight});
    }

    public void deleteFaculty(String code) {
        write("DELETE FROM dbo.KhoaVien WHERE ma_khoa = :code", new String[]{"code"}, new Object[]{code});
    }

    public void deleteCourse(String code) {
        write("DELETE FROM dbo.HocPhan WHERE ma_hp = :code", new String[]{"code"}, new Object[]{code});
    }

    public List<?> programsForCourse(String course) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT p.ma_ctdt, p.ten_ctdt, "
                    + "CASE WHEN h.ma_hp IS NULL THEN 0 ELSE 1 END AS assigned "
                    + "FROM dbo.ChuongTrinhDT p LEFT JOIN dbo.HocPhanCTDT h ON h.ma_ctdt = p.ma_ctdt AND h.ma_hp = :course "
                    + "ORDER BY p.ten_ctdt, p.ma_ctdt")
                    .addScalar("ma_ctdt", IntegerType.INSTANCE).addScalar("ten_ctdt", StringType.INSTANCE)
                    .addScalar("assigned", IntegerType.INSTANCE).setString("course", course).list();
        } finally {
            session.close();
        }
    }

    public void changeCourseProgram(String course, int program, boolean add) {
        write(add ? "INSERT dbo.HocPhanCTDT (ma_hp, ma_ctdt) VALUES (:course, :program)"
                : "DELETE FROM dbo.HocPhanCTDT WHERE ma_hp = :course AND ma_ctdt = :program",
                new String[]{"course", "program"}, new Object[]{course, program});
    }

    public List<?> courseRequirements(String course) {
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            return session.createSQLQuery("SELECT r.ma_hpdk, h.ten_hp, r.loai_dk FROM dbo.RangBuocHP r "
                    + "JOIN dbo.HocPhan h ON h.ma_hp = r.ma_hpdk WHERE r.ma_hp = :course ORDER BY r.ma_hpdk")
                    .addScalar("ma_hpdk", StringType.INSTANCE).addScalar("ten_hp", StringType.INSTANCE)
                    .addScalar("loai_dk", StringType.INSTANCE).setString("course", course).list();
        } finally {
            session.close();
        }
    }

    public void addCourseRequirement(String course, String required, String type) {
        if (course.equalsIgnoreCase(required)) {
            throw new IllegalArgumentException("Chọn một học phần khác.");
        }
        write("INSERT dbo.RangBuocHP (ma_hp, ma_hpdk, loai_dk) VALUES (:course, :required, :type)",
                new String[]{"course", "required", "type"}, new Object[]{course, required, type});
    }

    public void deleteCourseRequirement(String course, String required) {
        write("DELETE FROM dbo.RangBuocHP WHERE ma_hp = :course AND ma_hpdk = :required",
                new String[]{"course", "required"}, new Object[]{course, required});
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
        Session session = TienIchHibernate.getSessionFactory().openSession();
        try {
            Transaction transaction = session.beginTransaction();
            try {
                SQLQuery query = session.createSQLQuery(sql);
                for (int i = 0; i < names.length; i++) {
                    query.setParameter(names[i], values[i]);
                }
                if (query.executeUpdate() != 1) {
                    throw new IllegalStateException("Không tìm thấy bản ghi hoặc dữ liệu liên kết.");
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
