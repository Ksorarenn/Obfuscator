import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class JavaCodeProcessor {
    private static final Pattern SINGLE_LINE_COMMENT = Pattern.compile("//.*");
    private static final Pattern MULTI_LINE_COMMENT = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);
    private static final Pattern STRING_LITERAL = Pattern.compile("\"([^\"\\\\]|\\\\.)*\"");
    private static final Pattern CHAR_LITERAL = Pattern.compile("'([^'\\\\]|\\\\.)*'");

    public void processSingleFile(Path filePath) {
        try {
            if (!Files.exists(filePath)) {
                System.out.println("Ошибка: Файл не существует - " + filePath);
                return;
            }

            if (!filePath.toString().endsWith(".java")) {
                System.out.println("Ошибка: Файл должен иметь расширение .java");
                return;
            }

            System.out.println("\n--- Обработка файла: " + filePath.getFileName() + " ---");

            String content = Files.readString(filePath);
            String originalContent = content;

            // Шаг 1: Удаление комментариев
            content = removeComments(content);
            System.out.println("Комментарии удалены");

            // Шаг 2: Сжатие кода
            content = compressCode(content);
            System.out.println("Код сжат");

            // Шаг 3: Извлечение и замена идентификаторов
            content = replaceIdentifiers(content);
            System.out.println("Идентификаторы заменены");

            // Шаг 4: Замена имени класса, конструкторов
            String newClassName = generateNewClassName();
            content = replaceClassNameAndConstructors(content, newClassName);
            System.out.println("Имя класса и конструкторов заменено");

            // Сохранение обработанного файла
            String newFileName = newClassName + ".java";
            Path newFilePath = filePath.resolveSibling(newFileName);
            Files.write(newFilePath, content.getBytes());

            // Создаем отчет о изменениях
            createProcessingReport(filePath, newFilePath, originalContent, content);

            System.out.println("Файл сохранен как: " + newFileName);
            System.out.println("Обработка завершена успешно!");

        } catch (IOException e) {
            System.err.println("Ошибка при обработке файла " + filePath + ": " + e.getMessage());
        }
    }

    public void processDirectory(String directoryPath) {
        try {
            Path dir = Paths.get(directoryPath);
            if (!Files.exists(dir) || !Files.isDirectory(dir)) {
                System.out.println("Ошибка: Указанная директория не существует или не является директорией");
                return;
            }

            List<Path> javaFiles = findJavaFiles(dir);

            if (javaFiles.isEmpty()) {
                System.out.println("В указанной директории не найдено .java файлов");
                return;
            }

            System.out.println("Найдено .java файлов: " + javaFiles.size());

            for (Path filePath : javaFiles) {
                processSingleFile(filePath);
            }

            System.out.println("Обработка завершена!");

        } catch (IOException e) {
            System.err.println("Ошибка при обработке директории: " + e.getMessage());
        }
    }

    private List<Path> findJavaFiles(Path directory) throws IOException {
        List<Path> javaFiles = new ArrayList<>();
        Files.walk(directory)
                .filter(path -> path.toString().endsWith(".java"))
                .forEach(javaFiles::add);
        return javaFiles;
    }

    private String removeComments(String content) {
        // Сохраняем строковые литералы перед удалением комментариев
        Map<String, String> stringLiterals = new HashMap<>();
        Matcher stringMatcher = STRING_LITERAL.matcher(content);
        int stringIndex = 0;

        StringBuffer sb = new StringBuffer();
        while (stringMatcher.find()) {
            String placeholder = "___STRING_" + stringIndex + "___";
            stringLiterals.put(placeholder, stringMatcher.group());
            stringMatcher.appendReplacement(sb, placeholder);
            stringIndex++;
        }
        stringMatcher.appendTail(sb);
        content = sb.toString();

        // Удаляем многострочные комментарии
        content = MULTI_LINE_COMMENT.matcher(content).replaceAll("");

        // Удаляем однострочные комментарии
        content = SINGLE_LINE_COMMENT.matcher(content).replaceAll("");

        // Восстанавливаем строковые литералы
        for (Map.Entry<String, String> entry : stringLiterals.entrySet()) {
            content = content.replace(entry.getKey(), entry.getValue());
        }

        return content;
    }

    private String compressCode(String content) {
        // Сохраняем строковые и символьные литералы перед сжатием
        Map<String, String> literals = new HashMap<>();

        // Обрабатываем строковые литералы
        Matcher stringMatcher = STRING_LITERAL.matcher(content);
        StringBuffer sb = new StringBuffer();
        int literalIndex = 0;

        while (stringMatcher.find()) {
            String placeholder = "___LITERAL_" + literalIndex + "___";
            literals.put(placeholder, stringMatcher.group());
            stringMatcher.appendReplacement(sb, placeholder);
            literalIndex++;
        }
        stringMatcher.appendTail(sb);
        content = sb.toString();

        // Обрабатываем символьные литералы
        sb = new StringBuffer();
        Matcher charMatcher = CHAR_LITERAL.matcher(content);
        while (charMatcher.find()) {
            String placeholder = "___LITERAL_" + literalIndex + "___";
            literals.put(placeholder, charMatcher.group());
            charMatcher.appendReplacement(sb, placeholder);
            literalIndex++;
        }
        charMatcher.appendTail(sb);
        content = sb.toString();

        // Удаляем лишние пробелы и переносы строк
        content = content.replaceAll("\\s+", " ");
        content = content.replaceAll("\\s*([{}();.,=+\\-*/%!&|<>])\\s*", "$1");
        content = content.trim();

        // Восстанавливаем литералы
        for (Map.Entry<String, String> entry : literals.entrySet()) {
            content = content.replace(entry.getKey(), entry.getValue());
        }

        return content;
    }

    private String replaceIdentifiers(String content) {
        Set<String> identifiers = extractIdentifiers(content);

        if (identifiers.isEmpty()) {
            return content;
        }

        // Генерируем новые имена для идентификаторов
        List<String> newNames = generateNewNames(identifiers.size());
        Map<String, String> replacementMap = new HashMap<>();

        int index = 0;
        for (String identifier : identifiers) {
            replacementMap.put(identifier, newNames.get(index++));
        }

        // Заменяем идентификаторы в содержимом
        for (Map.Entry<String, String> entry : replacementMap.entrySet()) {
            content = content.replaceAll("\\b" + Pattern.quote(entry.getKey()) + "\\b", entry.getValue());
        }

        return content;
    }

    private Set<String> extractIdentifiers(String content) {
        Set<String> identifiers = new LinkedHashSet<>();
        Pattern identifierPattern = Pattern.compile("\\b([a-zA-Z_$][a-zA-Z0-9_$]*)\\b");
        Matcher matcher = identifierPattern.matcher(content);

        Set<String> keywords = getJavaKeywords();

        while (matcher.find()) {
            String identifier = matcher.group(1);
            if (!keywords.contains(identifier) &&
                    !identifier.matches("^[A-Z][A-Z0-9_]*$") &&
                    identifier.length() > 1 &&
                    !identifier.matches("^[a-z]$")) {
                identifiers.add(identifier);
            }
        }

        return identifiers;
    }

    private Set<String> getJavaKeywords() {
        return Set.of(
                "abstract", "assert", "boolean", "break", "byte", "case", "catch",
                "char", "class", "const", "continue", "default", "do", "double",
                "else", "enum", "extends", "final", "finally", "float", "for",
                "goto", "if", "implements", "import", "instanceof", "int",
                "interface", "long", "native", "new", "package", "private",
                "protected", "public", "return", "short", "static", "strictfp",
                "super", "switch", "synchronized", "this", "throw", "throws",
                "transient", "try", "void", "volatile", "while", "true", "false", "null"
        );
    }

    private List<String> generateNewNames(int count) {
        List<String> newNames = new ArrayList<>();
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

        if (count <= 52) {
            for (int i = 0; i < count && i < chars.length(); i++) {
                newNames.add(String.valueOf(chars.charAt(i)));
            }
        } else {
            for (int i = 0; i < count; i++) {
                String name = String.valueOf(chars.charAt(i / 52)) +
                        chars.charAt(i % 52);
                newNames.add(name);
            }
        }

        return newNames;
    }

    private String replaceClassNameAndConstructors(String content, String newClassName) {
        Pattern classPattern = Pattern.compile("\\bclass\\s+([a-zA-Z_$][a-zA-Z0-9_$]*)");
        Matcher classMatcher = classPattern.matcher(content);

        if (classMatcher.find()) {
            String oldClassName = classMatcher.group(1);

            content = content.replaceFirst("\\bclass\\s+" + Pattern.quote(oldClassName),
                    "class " + newClassName);

            content = content.replaceAll("\\b" + Pattern.quote(oldClassName) + "\\s*\\(",
                    newClassName + "(");
        }

        return content;
    }

    private String generateNewClassName() {
        return "Class" + (System.currentTimeMillis() % 10000);
    }

    private void createProcessingReport(Path originalFile, Path newFile,
                                        String originalContent, String processedContent) {
        try {
            Path reportPath = newFile.resolveSibling("processing_report_" +
                    newFile.getFileName().toString().replace(".java", "") + ".txt");

            List<String> reportLines = new ArrayList<>();
            reportLines.add("=== Отчет об обработке файла ===");
            reportLines.add("Исходный файл: " + originalFile.getFileName());
            reportLines.add("Обработанный файл: " + newFile.getFileName());
            reportLines.add("Размер исходного файла: " + originalContent.length() + " символов");
            reportLines.add("Размер обработанного файла: " + processedContent.length() + " символов");
            reportLines.add("Степень сжатия: " +
                    String.format("%.2f", (1 - (double)processedContent.length() / originalContent.length()) * 100) + "%");
            reportLines.add("Время обработки: " + new Date());

            Files.write(reportPath, reportLines);

        } catch (IOException e) {
            System.err.println("Не удалось создать отчет: " + e.getMessage());
        }
    }
}