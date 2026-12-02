import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CollectionsDemo {
    public static void main(String[] args) {
        List<Integer> ids = new ArrayList<>(List.of(1001, 1002, 1003));
        ids.remove(1); // 下标：删除 1002
        ids.remove(Integer.valueOf(1001)); // 按值删除
        System.out.println("List：" + ids); // [1003]

        Map<Long, String> names = new HashMap<>();
        names.put(1001L, "hong");
        System.out.println("Long 键：" + names.get(1001L)); // hong
        System.out.println("Integer 键：" + names.get(1001)); // null
        System.out.println("缺失键：" + names.getOrDefault(9999L, "未知用户"));

        Set<Long> users = new HashSet<>();
        users.add(1001L);
        users.add(1001L);
        System.out.println("去重后人数：" + users.size()); // 1
    }
}
