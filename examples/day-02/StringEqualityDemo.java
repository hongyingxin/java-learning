import java.util.Objects;

public class StringEqualityDemo {
    public static void main(String[] args) {
        String first = "hong";
        String second = new String("hong");
        String missing = null;

        System.out.println(first == second);
        System.out.println(first.equals(second));
        System.out.println(Objects.equals(missing, first));
        System.out.println(Objects.equals(missing, null));
    }
}
