import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class StreamFilterDemo {
    public static void main(String[] args) {
        Predicate<String> isValid =
                nickname -> nickname != null && !nickname.isBlank();
        System.out.println("判断 hong：" + isValid.test("hong"));
        System.out.println("判断空白：" + isValid.test("   "));

        List<String> nicknames = Arrays.asList("hong", "", "小明", "   ", null);
        List<String> validNames = nicknames.stream()
                .filter(isValid)
                .toList();

        System.out.println("有效昵称：" + validNames);
        System.out.println("原列表数量：" + nicknames.size());
    }
}
