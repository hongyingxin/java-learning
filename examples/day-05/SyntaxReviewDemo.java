public class SyntaxReviewDemo {
    static class User {
        private final long id;
        private String nickname;

        public User(long id, String nickname) {
            this.id = id;
            this.nickname = nickname;
        }

        public String getNickname() {
            return this.nickname;
        }

        public void rename(String nickname) {
            this.nickname = nickname;
        }
    }

    public static void main(String[] args) {
        User user = new User(1001L, "hong");
        String nickname = user.getNickname();
        System.out.println(nickname);
        user.rename("小明");
        System.out.println(user.getNickname());
    }
}
