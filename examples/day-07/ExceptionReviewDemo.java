public class ExceptionReviewDemo {
    public static void rename(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        System.out.println("修改昵称为：" + nickname);
    }

    public static void main(String[] args) {
        String nickname = args.length > 0 ? args[0] : "   ";
        try {
            System.out.println("开始修改");
            rename(nickname);
            System.out.println("修改成功");
        } catch (IllegalArgumentException exception) {
            System.out.println("修改失败：" + exception.getMessage());
        } finally {
            System.out.println("本次处理结束");
        }
        System.out.println("执行后续任务");
    }
}
