import java.util.List;
import java.util.Objects;

public class WrapperTypesDemo {
    public static void main(String[] args) {
        Integer boxed = 42; // 自动装箱：Integer.valueOf(42)
        int value = boxed;  // 自动拆箱：boxed.intValue()
        System.out.println("拆箱后的数值：" + value);

        List<Integer> counts = List.of(10, 20);
        System.out.println("集合中的数值：" + counts);

        Integer onlineCount = null;
        if (onlineCount == null) {
            System.out.println("在线人数尚未统计");
        } else if (onlineCount == 0) {
            System.out.println("当前无人在线");
        }

        System.out.println("与 null 安全比较：" + Objects.equals(onlineCount, 0));
        System.out.println("字符串转 int：" + Integer.parseInt("123"));
        System.out.println("字符串转 Integer：" + Integer.valueOf("123"));

        Integer first = 127;
        Integer second = 127;
        System.out.println("缓存对象的引用比较：" + (first == second));
        System.out.println("数值比较：" + Objects.equals(first, second));
        System.out.println("与基本类型比较会拆箱：" + (first == 127));
    }
}
