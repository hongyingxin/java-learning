import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ExceptionPropagationDemo {
    public static String readConfig(Path path) throws IOException {
        return Files.readString(path);
    }

    public static String loadConfig(Path path) throws IOException {
        String content = readConfig(path);
        System.out.println("读取完成");
        return content;
    }

    public static void main(String[] args) {
        Path path = Path.of(args.length > 0 ? args[0] : "README.md");
        try {
            String config = loadConfig(path);
            System.out.println("开始使用配置，内容非空：" + !config.isEmpty());
        } catch (IOException exception) {
            System.out.println("无法启动：配置读取失败");
        }
    }
}
