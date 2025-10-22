package tests;

import com.opencsv.CSVReader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка наличия файлов в ZIP архиве")
public class ZipArchiveTests {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Проверка наличия PDF файлов в архиве")
    void shouldContainPdfFiles() throws Exception {

        Path extractDir = extractArchive();


        List<Path> pdfFiles = findFilesByExtension(extractDir, ".pdf");


        assertFalse(pdfFiles.isEmpty(), "В архиве должен быть хотя бы один PDF файл");

        System.out.println("Найдено PDF файлов: " + pdfFiles.size());


        for (Path pdfFile : pdfFiles) {
            assertTrue(Files.exists(pdfFile), "PDF файл должен существовать");
            assertTrue(Files.size(pdfFile) > 0, "PDF файл не должен быть пустым");


            try (PDDocument document = PDDocument.load(pdfFile.toFile())) {
                assertFalse(document.isEncrypted(), "PDF файл не должен быть зашифрован");
                assertTrue(document.getNumberOfPages() > 0, "PDF должен содержать хотя бы одну страницу");
            }

            System.out.println("✓ PDF файл: " + pdfFile.getFileName());
        }
    }

    @Test
    @DisplayName("Проверка наличия CSV файлов в архиве")
    void shouldContainCsvFiles() throws Exception {

        Path extractDir = extractArchive();


        List<Path> csvFiles = findFilesByExtension(extractDir, ".csv");


        assertFalse(csvFiles.isEmpty(), "В архиве должен быть хотя бы один CSV файл");

        System.out.println("Найдено CSV файлов: " + csvFiles.size());


        for (Path csvFile : csvFiles) {
            assertTrue(Files.exists(csvFile), "CSV файл должен существовать");
            assertTrue(Files.size(csvFile) > 0, "CSV файл не должен быть пустым");


            try (CSVReader reader = new CSVReader(new FileReader(csvFile.toFile()))) {
                List<String[]> allData = reader.readAll();
                assertFalse(allData.isEmpty(), "CSV файл должен содержать данные");
            }

            System.out.println("✓ CSV файл: " + csvFile.getFileName());
        }
    }

    @Test
    @DisplayName("Проверка наличия XLSX файлов в архиве")
    void shouldContainXlsxFiles() throws Exception {

        Path extractDir = extractArchive();


        List<Path> xlsxFiles = findFilesByExtension(extractDir, ".xlsx");


        assertFalse(xlsxFiles.isEmpty(), "В архиве должен быть хотя бы один XLSX файл");

        System.out.println("Найдено XLSX файлов: " + xlsxFiles.size());


        for (Path xlsxFile : xlsxFiles) {
            assertTrue(Files.exists(xlsxFile), "XLSX файл должен существовать");
            assertTrue(Files.size(xlsxFile) > 0, "XLSX файл не должен быть пустым");


            try (Workbook workbook = new XSSFWorkbook(Files.newInputStream(xlsxFile))) {
                assertTrue(workbook.getNumberOfSheets() > 0, "XLSX файл должен содержать хотя бы один лист");
            }

            System.out.println("✓ XLSX файл: " + xlsxFile.getFileName());
        }
    }

        private Path extractArchive() throws Exception {
        Path archivePath = getResourcePath("archives/Files.zip");
        Path extractDir = tempDir.resolve("extracted");
        Files.createDirectories(extractDir);

        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(archivePath))) {
            ZipEntry zipEntry;
            while ((zipEntry = zis.getNextEntry()) != null) {
                Path filePath = extractDir.resolve(zipEntry.getName());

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

        return extractDir;
    }

        private List<Path> findFilesByExtension(Path directory, String extension) throws IOException {
        List<Path> foundFiles = new ArrayList<>();
        Files.walk(directory)
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().toLowerCase().endsWith(extension.toLowerCase()))
                .forEach(foundFiles::add);
        return foundFiles;
    }

        private Path getResourcePath(String fileName) {
        try {
            return Paths.get(getClass().getClassLoader().getResource(fileName).toURI());
        } catch (Exception e) {
            throw new RuntimeException("Файл не найден в ресурсах: " + fileName, e);
        }
    }
}