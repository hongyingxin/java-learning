public class InterfaceReviewDemo {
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

    public static void main(String[] args) {
        NotificationService service = new PushService();
        service.send("欢迎加入");

        service = new SmsService();
        service.send("欢迎加入");
    }
}
