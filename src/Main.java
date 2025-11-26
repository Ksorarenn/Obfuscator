import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Java Code Processor ===");
        System.out.println("Текущая рабочая директория: " + System.getProperty("user.dir"));

        // Находим все .java файлы в текущем проекте
        List<Path> javaFiles = findJavaFilesInCurrentProject();

        if (javaFiles.isEmpty()) {
            System.out.println("В текущем проекте не найдено .java файлов");
            scanner.close();
            return;
        }

        System.out.println("\nНайдены следующие .java файлы:");
        for (int i = 0; i < javaFiles.size(); i++) {
            System.out.println((i + 1) + ". " + javaFiles.get(i));
        }

        System.out.print("\nВыберите файл для обработки (введите номер или имя файла): ");
        String input = scanner.nextLine().trim();

        Path selectedFile = selectFile(input, javaFiles);

        if (selectedFile == null) {
            System.out.println("Ошибка: файл не найден или неверный ввод");
            scanner.close();
            return;
        }

        System.out.println("Выбран файл: " + selectedFile);

        JavaCodeProcessor processor = new JavaCodeProcessor();
        processor.processSingleFile(selectedFile);

        scanner.close();
    }

    private static List<Path> findJavaFilesInCurrentProject() {
        List<Path> javaFiles = new ArrayList<>();
        Path currentDir = Paths.get(System.getProperty("user.dir"));

        try {
            Files.walk(currentDir)
                    .filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> !path.toString().contains(File.separator + "."))
                    .forEach(javaFiles::add);
        } catch (IOException e) {
            System.err.println("Ошибка при поиске файлов: " + e.getMessage());
        }

        return javaFiles;
    }

    private static Path selectFile(String input, List<Path> javaFiles) {
        try {
            // Если ввели номер
            int fileNumber = Integer.parseInt(input);
            if (fileNumber >= 1 && fileNumber <= javaFiles.size()) {
                return javaFiles.get(fileNumber - 1);
            }
        } catch (NumberFormatException e) {
            // Если ввели имя файла
            for (Path file : javaFiles) {
                if (file.getFileName().toString().equals(input) ||
                        file.toString().endsWith(input)) {
                    return file;
                }
            }
        }

        return null;
    }
}