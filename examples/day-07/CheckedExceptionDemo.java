import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CheckedExceptionDemo {
    public static String readConfig(Path path) throws IOException {
        return Files.readString(path);
    }

    public static void main(String[] args) {
        Path path = Path.of(args.length > 0 ? args[0] : "README.md");
        try {
            String content = readConfig(path);
            System.out.println("读取成功，内容非空：" + !content.isEmpty());
        } catch (IOException exception) {
            System.out.println("读取失败：" + exception.getClass().getSimpleName());
        }
    }
}
