import java.util.List;

public class GenericResponseDemo {
    static class ApiResponse<T> {
        private final int code;
        private final T data;

        ApiResponse(int code, T data) {
            this.code = code;
            this.data = data;
        }

        // R 属于此方法，与类声明中的 T 独立。
        public static <R> ApiResponse<R> success(R data) {
            return new ApiResponse<>(0, data);
        }

        public int getCode() {
            return code;
        }

        public T getData() {
            return data;
        }
    }

    public static void main(String[] args) {
        ApiResponse<String> nicknameResponse = new ApiResponse<>(0, "hong");
        String nickname = nicknameResponse.getData();
        System.out.println("昵称：" + nickname);
        System.out.println("状态码：" + nicknameResponse.getCode());

        ApiResponse<List<String>> membersResponse =
                new ApiResponse<>(0, List.of("hong", "小明"));
        List<String> members = membersResponse.getData();
        System.out.println("成员数：" + members.size());

        ApiResponse<String> greeting = ApiResponse.success("欢迎加入");
        System.out.println("工厂方法：" + greeting.getData());

        // 无法编译：String 不能赋给 Integer，泛型让错误提前被发现。
        // Integer invalid = nicknameResponse.getData();
    }
}
