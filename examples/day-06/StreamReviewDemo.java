import java.util.List;
import java.util.function.Predicate;

public class StreamReviewDemo {
    public static void main(String[] args) {
        List<String> names = List.of("hong", "", "小明", "   ");

        Predicate<String> isValid = name -> !name.isBlank();

        List<String> labels = names.stream()
                .filter(isValid)
                .map(name -> "用户：" + name)
                .toList();

        System.out.println(labels);
        System.out.println("原列表数量：" + names.size());
    }
}
