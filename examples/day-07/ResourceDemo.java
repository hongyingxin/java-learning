import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResourceDemo {
    public static void main(String[] args) {
        Path path = Path.of(args.length > 0 ? args[0] : "README.md");
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String firstLine = reader.readLine();
            System.out.println("第一行：" + firstLine);
        } catch (IOException exception) {
            System.out.println("读取失败：" + exception.getClass().getSimpleName());
        }
    }
}
