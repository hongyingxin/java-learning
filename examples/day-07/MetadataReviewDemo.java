import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

public class MetadataReviewDemo {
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
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        UserService service = new UserService();
        Method method = UserService.class.getMethod("rename");
        Action action = method.getAnnotation(Action.class);

        if (action != null) {
            System.out.println("读取到标签：" + action.value());
        }
        System.out.println("现在才调用业务方法");
        method.invoke(service);
    }
}
