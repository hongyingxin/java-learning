import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ReflectionDemo {
    public static class User {
        public String getNickname() {
            return "hong";
        }
    }

    public static void main(String[] args)
            throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        User user = new User();
        Class<?> type = user.getClass();
        Method method = type.getMethod("getNickname");
        Object result = method.invoke(user);

        System.out.println("类名：" + type.getSimpleName());
        System.out.println("方法名：" + method.getName());
        System.out.println("返回值：" + result);
        System.out.println("直接调用：" + user.getNickname());
    }
}
