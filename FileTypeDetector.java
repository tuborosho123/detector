import java.io.FileInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class FileTypeDetector {

    // Сигнатуры: первые байты, по которым узнаётся формат
    private static final Map<String, byte[]> TYPES = new LinkedHashMap<>();

    static {
        TYPES.put("png", bytes(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A));
        TYPES.put("jpg", bytes(0xFF, 0xD8, 0xFF));
        TYPES.put("gif", bytes(0x47, 0x49, 0x46, 0x38));
        TYPES.put("pdf", bytes(0x25, 0x50, 0x44, 0x46));
        TYPES.put("zip (или docx, xlsx, jar)", bytes(0x50, 0x4B, 0x03, 0x04));
        TYPES.put("mp3", bytes(0x49, 0x44, 0x33));
    }

    private static byte[] bytes(int... values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = (byte) values[i];
        }
        return result;
    }

    public static String detectFileType(String filePath) {
        try (FileInputStream in = new FileInputStream(filePath)) {
            byte[] header = in.readNBytes(8);

            for (Map.Entry<String, byte[]> entry : TYPES.entrySet()) {
                byte[] sig = entry.getValue();
                if (header.length >= sig.length
                        && Arrays.equals(Arrays.copyOf(header, sig.length), sig)) {
                    return entry.getKey();
                }
            }
        } catch (IOException e) {
            return "Ошибка чтения: " + e.getMessage();
        }
        return "Неизвестно";
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Введите путь к файлу или 'стоп' для выхода:");
            if (!scanner.hasNextLine()) {
                break;
            }
            // Windows при «Копировать как путь» добавляет кавычки, убираем их
            String path = scanner.nextLine().replace("\"", "").trim();
            if (path.equalsIgnoreCase("стоп")) {
                break;
            }
            System.out.println("Тип файла: " + detectFileType(path));
        }
    }
}