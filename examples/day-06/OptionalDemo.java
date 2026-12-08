import java.util.Map;
import java.util.Locale;
import java.util.Optional;

public class OptionalDemo {
    private static final Map<Long, String> NICKNAMES = Map.of(1001L, "hong");

    public static Optional<String> findNickname(long userId) {
        return Optional.ofNullable(NICKNAMES.get(userId));
    }

    public static String createDefaultName() {
        System.out.println("执行了默认昵称生成方法");
        return "未知用户";
    }

    public static void main(String[] args) {
        Optional<String> found = findNickname(1001L);
        Optional<String> missing = findNickname(9999L);
        System.out.println("找到用户：" + found.orElse("未知用户"));
        System.out.println("未找到：" + missing.orElse("未知用户"));
        String upperName = found.map(name -> name.toUpperCase(Locale.ROOT))
                .orElse("未知用户");
        String missingName = missing.map(name -> name.toUpperCase(Locale.ROOT))
                .orElse("未知用户");
        System.out.println("转换找到的昵称：" + upperName);
        System.out.println("转换缺失的昵称：" + missingName);
        System.out.println("--- 有值时使用 orElse ---");
        System.out.println(found.orElse(createDefaultName()));
        System.out.println("--- 有值时使用 orElseGet ---");
        System.out.println(found.orElseGet(() -> createDefaultName()));
        System.out.println("--- 无值时使用 orElseGet ---");
        System.out.println(missing.orElseGet(() -> createDefaultName()));
        System.out.println("--- 有值时使用 orElseThrow ---");
        String requiredName = found.orElseThrow(
                () -> new IllegalArgumentException("用户不存在"));
        System.out.println(requiredName);
        System.out.println("--- 无值时使用 orElseThrow ---");
        try {
            missing.orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            throw new AssertionError("空结果应当抛出异常");
        } catch (IllegalArgumentException exception) {
            System.out.println("捕获演示异常：" + exception.getMessage());
        }
        // of 不允许 null，ofNullable 可将 null 转为 Optional.empty()。
        // 不直接 get()：为空时会抛 NoSuchElementException。
    }
}
