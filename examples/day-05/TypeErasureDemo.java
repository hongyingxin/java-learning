import java.util.ArrayList;
import java.util.List;

public class TypeErasureDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        names.add("hong");
        counts.add(10);

        System.out.println(names.getClass() == counts.getClass()); // true
        Object value = names;
        if (value instanceof List<?>) {
            List<?> items = (List<?>) value;
            Object first = items.get(0);
            System.out.println(first instanceof String); // true：检查具体元素
        }

        // 不可编译：不能据此检查集合中每个元素的类型。
        // boolean invalid = value instanceof List<String>;
    }
}
