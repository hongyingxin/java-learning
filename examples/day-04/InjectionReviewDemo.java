public class InjectionReviewDemo {
    public interface NotificationService {
        void send(String message);
    }

    public static class PushService implements NotificationService {
        @Override
        public void send(String message) {
            System.out.println("推送：" + message);
        }
    }

    public static class SmsService implements NotificationService {
        @Override
        public void send(String message) {
            System.out.println("短信：" + message);
        }
    }

    public static class UserService {
        private final NotificationService notification;

        public UserService(NotificationService notification) {
            this.notification = notification;
        }

        public void register(String nickname) {
            notification.send("欢迎加入，" + nickname);
        }
    }

    public static void main(String[] args) {
        UserService pushUsers = new UserService(new PushService());
        pushUsers.register("hong");

        UserService smsUsers = new UserService(new SmsService());
        smsUsers.register("小明");
    }
}
