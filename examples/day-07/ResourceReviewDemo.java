import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResourceReviewDemo {
    public static String readFirstLine(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return reader.readLine();
        }
    }

    public static void main(String[] args) {
        Path path = Path.of(args.length > 0 ? args[0] : "README.md");
        try {
            String line = readFirstLine(path);
            System.out.println("第一行：" + line);
        } catch (IOException exception) {
            System.out.println("读取失败：" + exception.getClass().getSimpleName());
        }
    }
}
