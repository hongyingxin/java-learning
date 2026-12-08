public class ExceptionDemo {
    public static void rename(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        System.out.println("修改昵称为：" + nickname);
    }

    public static void main(String[] args) {
        try {
            rename("   ");
            System.out.println("修改成功");
        } catch (IllegalArgumentException exception) {
            System.out.println("修改失败：" + exception.getMessage());
        }
        System.out.println("继续处理后续任务");
    }
}
