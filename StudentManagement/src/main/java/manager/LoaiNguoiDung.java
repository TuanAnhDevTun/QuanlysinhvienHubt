package manager;

public enum LoaiNguoiDung {
    ADMIN,
    TEACHER,
    STUDENT;
    public static LoaiNguoiDung getType(int x) {
        switch (x){
            case 0: return ADMIN;
            case 1: return TEACHER;
            case 2: return STUDENT;
        }
        return null;
    }
}