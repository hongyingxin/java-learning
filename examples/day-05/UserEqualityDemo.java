import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class UserEqualityDemo {
    static final class User {
        private final long id;
        private String nickname;

        User(long id, String nickname) {
            this.id = id;
            this.nickname = nickname;
        }

        public void rename(String nickname) {
            this.nickname = nickname;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || getClass() != other.getClass()) return false;
            User user = (User) other;
            return id == user.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    // 反例：仅用于展示可变哈希字段带来的问题，业务代码不要照搬。
    static final class MutableKey {
        int id;
        MutableKey(int id) { this.id = id; }
        @Override
        public boolean equals(Object other) {
            return other instanceof MutableKey && id == ((MutableKey) other).id;
        }
        @Override
        public int hashCode() { return id; }
    }

    public static void main(String[] args) {
        User a = new User(1001L, "hong");
        User b = new User(1001L, "同一用户的新昵称");
        System.out.println("不同对象：" + (a != b)); // true
        System.out.println("按 ID 相等：" + a.equals(b)); // true
        System.out.println("List 查找：" + List.of(a).contains(b)); // true
        Set<User> users = new HashSet<>();
        users.add(a);
        users.add(b);
        System.out.println("Set 去重数量：" + users.size()); // 1
        Map<User, String> roles = new HashMap<>();
        roles.put(a, "管理员");
        System.out.println("另一个对象查键：" + roles.get(b)); // 管理员
        a.rename("小明");
        System.out.println("改昵称仍能查到：" + users.contains(a)); // true

        MutableKey key = new MutableKey(1);
        Set<MutableKey> broken = new HashSet<>();
        broken.add(key);
        key.id = 2;
        System.out.println("反例：修改 ID 后 contains：" + broken.contains(key));
        System.out.println("反例：元素仍存在，size：" + broken.size());
    }
}
