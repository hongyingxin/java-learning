public class UserBasicsDemo {
    static class User {
        public static final int MAX_NICKNAME_LENGTH = 20;
        private final long id;
        private String nickname;

        User(long id) {
            this(id, "游客");
        }

        User(long id, String nickname) {
            this.id = id;
            rename(nickname);
        }

        public void rename(String nickname) {
            if (nickname == null || nickname.isBlank()
                    || nickname.length() > MAX_NICKNAME_LENGTH) {
                throw new IllegalArgumentException("昵称为空或超过长度限制");
            }
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }
    }

    static void replace(User user) {
        user = new User(9999L, "替换对象");
    }

    public static void main(String[] args) {
        final User user = new User(1001L, "hong");
        user.rename("小明");
        replace(user);
        System.out.println(user.getNickname()); // 小明
        System.out.println(new User(1002L).getNickname()); // 游客
        System.out.println(User.MAX_NICKNAME_LENGTH); // 20
    }
}
