public class FinallyDemo {
    public static void process(boolean fail) {
        try {
            System.out.println("开始处理");
            if (fail) {
                throw new IllegalArgumentException("昵称不能为空");
            }
            System.out.println("处理成功");
        } catch (IllegalArgumentException exception) {
            System.out.println("处理失败：" + exception.getMessage());
        } finally {
            System.out.println("结束本次处理");
        }
        System.out.println("执行后续代码");
    }

    public static String getResult() {
        try {
            return "结果";
        } finally {
            System.out.println("方法返回前也会执行 finally");
        }
    }

    public static void main(String[] args) {
        System.out.println("--- 成功场景 ---");
        process(false);
        System.out.println("--- 失败场景 ---");
        process(true);
        System.out.println("--- return 场景 ---");
        System.out.println(getResult());
    }
}
