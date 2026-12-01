public class NullableUserIdDemo {
    public static void main(String[] args) {
        int visitorCount = 0;
        Integer userId = null;
        System.out.println("访客数：" + visitorCount);
        System.out.println("用户 ID：" + userId);

        try {
            int requiredUserId = userId;
            System.out.println(requiredUserId);
        } catch (NullPointerException exception) {
            System.out.println("自动拆箱失败：null 不能转换为 int");
        }

        if (userId == null) {
            System.out.println("未登录：应先处理缺失的用户 ID");
        } else {
            int requiredUserId = userId;
            System.out.println("已登录用户：" + requiredUserId);
        }
    }
}
