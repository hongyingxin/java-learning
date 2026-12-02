public class NotificationDemo {
    interface NotificationService {
        void send(String userId, String message);
    }

    abstract static class BaseNotification implements NotificationService {
        @Override
        public void send(String userId, String message) {
            if (message == null || message.isBlank()) {
                throw new IllegalArgumentException("消息不能为空");
            }
            deliver(userId, message);
        }

        protected abstract void deliver(String userId, String message);
    }

    static class PushNotification extends BaseNotification {
        @Override
        protected void deliver(String userId, String message) {
            System.out.println("推送：" + userId + "，" + message);
        }
    }

    static class ConsoleNotification implements NotificationService {
        @Override
        public void send(String userId, String message) {
            System.out.println("模拟：" + userId + "，" + message);
        }
    }

    static class UserService {
        private final NotificationService notificationService;

        UserService(NotificationService notificationService) {
            this.notificationService = notificationService;
        }

        public void register(String userId) {
            notificationService.send(userId, "欢迎加入");
        }
    }

    public static void main(String[] args) {
        new UserService(new PushNotification()).register("1001");
        new UserService(new ConsoleNotification()).register("1002");
    }
}
