import java.util.ArrayList;
import java.util.List;

public class WildcardDemo {
    public static class User {
        private final String nickname;

        public User(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }
    }

    public static class Admin extends User {
        public Admin(String nickname) {
            super(nickname);
        }
    }

    public static void printUsers(List<? extends User> users) {
        for (User user : users) {
            System.out.println(user.getNickname());
        }
        // users.add(new Admin("新管理员")); // 不允许：实际元素类型未知
    }

    public static void addAdmin(List<? super Admin> users) {
        users.add(new Admin("新管理员"));
        // users.add(new User("普通用户")); // 不允许：实际列表可能是 List<Admin>
        Object first = users.get(0); // 读取时只保证是 Object
        System.out.println("可按 Object 读取：" + (first != null));
    }

    public static void main(String[] args) {
        List<Admin> admins = new ArrayList<>();
        admins.add(new Admin("hong"));
        printUsers(admins);

        List<User> users = new ArrayList<>();
        users.add(new User("小明"));
        addAdmin(users);
        addAdmin(admins);
        System.out.println("用户列表：");
        printUsers(users);
        System.out.println("管理员列表：");
        printUsers(admins);
    }
}
