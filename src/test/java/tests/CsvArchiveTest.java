package tests;


import com.opencsv.CSVReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка CSV файлов в архиве")
public class CsvArchiveTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Проверка CSV файлов в архиве")
    void testCsvFilesInArchive() throws Exception {
        Path archivePath = getResourcePath("archives/Files.zip");
        Path extractDir = tempDir.resolve("csv_extract");
        Files.createDirectories(extractDir);

        extractZipArchive(archivePath, extractDir);

        List<Path> csvFiles = findFilesByExtension(extractDir, ".csv");


        assertFalse(csvFiles.isEmpty(), "В архиве должен быть хотя бы один CSV файл");

        System.out.println("Найдено CSV файлов: " + csvFiles.size());

        for (Path csvFile : csvFiles) {
            testCsvFile(csvFile);
        }
    }

    private void testCsvFile(Path csvFile) throws Exception {
        assertTrue(Files.exists(csvFile), "CSV файл должен существовать");
        assertTrue(Files.size(csvFile) > 0, "CSV файл не должен быть пустым");

        try (CSVReader reader = new CSVReader(new FileReader(csvFile.toFile()))) {
            List<String[]> allData = reader.readAll();

            assertFalse(allData.isEmpty(), "CSV файл должен содержать данные");

            String[] headers = allData.get(0);
            assertTrue(headers.length > 0, "CSV файл должен содержать заголовки");

            int expectedColumns = headers.length;
            for (int i = 1; i < allData.size(); i++) {
                assertEquals(expectedColumns, allData.get(i).length,
                        "Строка " + (i + 1) + " должна иметь " + expectedColumns + " колонок");
            }

            System.out.println("✓ CSV файл " + csvFile.getFileName() + ": " +
                    allData.size() + " строк, " + expectedColumns + " колонок");
        }
    }

    private Path getResourcePath(String fileName) {
        try {
            return Paths.get(getClass().getClassLoader().getResource(fileName).toURI());
        } catch (Exception e) {
            throw new RuntimeException("Файл не найден в ресурсах: " + fileName, e);
        }
    }

    private void extractZipArchive(Path archivePath, Path targetDir) throws Exception {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(archivePath))) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                Path filePath = targetDir.resolve(zipEntry.getName());

                if (zipEntry.isDirectory()) {
                    Files.createDirectories(filePath);
                } else {
                    Files.createDirectories(filePath.getParent());
                    try (OutputStream os = Files.newOutputStream(filePath)) {
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = zis.read(buffer)) > 0) {
                            os.write(buffer, 0, length);
                        }
                    }
                }
                zis.closeEntry();
            }
        }
    }

    private List<Path> findFilesByExtension(Path directory, String extension) throws IOException {
        List<Path> foundFiles = new ArrayList<>();
        Files.walk(directory)
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(extension.toLowerCase()))
                .forEach(foundFiles::add);
        return foundFiles;
    }
}
