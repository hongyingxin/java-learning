import java.util.Map;
import java.util.Optional;

public class OptionalReviewDemo {
    private static final Map<Long, String> NICKNAMES =
            Map.of(1001L, "hong", 1002L, "小明");

    public static Optional<String> findNickname(long userId) {
        String nickname = NICKNAMES.get(userId);
        return Optional.ofNullable(nickname);
    }

    public static void main(String[] args) {
        String found = findNickname(1001L).orElse("未知用户");
        String missing = findNickname(9999L).orElse("未知用户");
        System.out.println("找到：" + found);
        System.out.println("找不到：" + missing);

        try {
            String required = findNickname(9999L)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            System.out.println("继续操作：" + required);
        } catch (IllegalArgumentException exception) {
            System.out.println("操作失败：" + exception.getMessage());
        }
    }
}
