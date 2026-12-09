import java.util.List;
import java.util.function.Predicate;

public class PredicateComparisonDemo {
    // 不使用 Lambda：显式声明实现类。
    public static class NicknameValidator implements Predicate<String> {
        @Override
        public boolean test(String name) {
            return !name.isBlank();
        }
    }

    public static void main(String[] args) {
        List<String> names = List.of("hong", "", "小明", "   ");

        Predicate<String> classRule = new NicknameValidator();
        List<String> classResult = names.stream()
                .filter(classRule)
                .toList();

        Predicate<String> lambdaRule = name -> !name.isBlank();
        List<String> lambdaResult = names.stream()
                .filter(lambdaRule)
                .toList();

        System.out.println("实现类判断 hong：" + classRule.test("hong"));
        System.out.println("Lambda 判断 hong：" + lambdaRule.test("hong"));
        System.out.println("实现类筛选：" + classResult);
        System.out.println("Lambda 筛选：" + lambdaResult);
    }
}
