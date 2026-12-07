import java.util.List;

public class StreamMapDemo {
    public static void main(String[] args) {
        List<String> names = List.of("hong", "", "小明", "   ");
        List<Integer> lengths = names.stream()
                .filter(name -> !name.isBlank())
                .map(name -> name.length())
                .toList();

        System.out.println("有效昵称长度：" + lengths);
        System.out.println("原列表：" + names);
    }
}
