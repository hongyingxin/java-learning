import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

public class RuntimeAnnotationDemo {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Action {
        String value();
    }

    public static class UserService {
        @Action("修改昵称")
        public void rename() {
            System.out.println("业务方法执行了");
        }

        public void query() {
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        UserService service = new UserService();
        Method method = UserService.class.getMethod("rename");
        Action action = method.getAnnotation(Action.class);
        if (action != null) {
            System.out.println("发现操作标记：" + action.value());
        }
        System.out.println("读取标记后，显式调用业务方法：");
        method.invoke(service);

        Method query = UserService.class.getMethod("query");
        System.out.println("query 有标记：" + query.isAnnotationPresent(Action.class));
    }
}
