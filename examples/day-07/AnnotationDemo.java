public class AnnotationDemo {
    public static class User {
        public String getRole() {
            return "普通用户";
        }
    }

    public static class Admin extends User {
        @Override
        public String getRole() {
            return "管理员";
        }
    }

    public static void main(String[] args) {
        User user = new Admin();
        System.out.println(user.getRole());
    }
}
