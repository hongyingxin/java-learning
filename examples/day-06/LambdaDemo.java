import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LambdaDemo {
    public static void main(String[] args) {
        List<Integer> scores = new ArrayList<>(List.of(30, 5, 100));
//        Comparator<Integer> ascending = (a, b) -> Integer.compare(a, b);

        scores.sort((a, b) -> Integer.compare(a, b));

//        scores.sort(ascending);
        System.out.println("升序：" + scores);

        scores.sort((a, b) -> Integer.compare(b, a));
        System.out.println("降序：" + scores);
    }
}
