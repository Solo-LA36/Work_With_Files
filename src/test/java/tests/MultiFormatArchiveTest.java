package tests;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.opencsv.CSVReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Комплексная проверка архивов с CSV, PDF и XLSX файлами")
public class MultiFormatArchiveTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Проверка всех файлов в одном архиве")
    void testAllFormatsInOneArchive() throws Exception {

        Path archivePath = getResourcePath("archives/Files.zip");
        Path extractDir = tempDir.resolve("all_formats_extract");
        Files.createDirectories(extractDir);


        extractZipArchive(archivePath, extractDir);


        Map<String, List<Path>> filesByType = new HashMap<>();
        filesByType.put("csv", findFilesByExtension(extractDir, ".csv"));
        filesByType.put("pdf", findFilesByExtension(extractDir, ".pdf"));
        filesByType.put("xlsx", findFilesByExtension(extractDir, ".xlsx"));


        int totalFiles = filesByType.values().stream().mapToInt(List::size).sum();
        assertTrue(totalFiles > 0, "В архиве должен быть хотя бы один файл (CSV, PDF или XLSX)");


        for (Path csvFile : filesByType.get("csv")) {
            testCsvFile(csvFile);
        }

        for (Path pdfFile : filesByType.get("pdf")) {
            testPdfFile(pdfFile);
        }

        for (Path xlsxFile : filesByType.get("xlsx")) {
            testXlsxFile(xlsxFile);
        }


        System.out.println("=== ИТОГИ ПРОВЕРКИ АРХИВА ===");
        System.out.println("CSV файлов: " + filesByType.get("csv").size());
        System.out.println("PDF файлов: " + filesByType.get("pdf").size());
        System.out.println("XLSX файлов: " + filesByType.get("xlsx").size());
        System.out.println("Всего файлов: " + totalFiles);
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

    private void testPdfFile(Path pdfFile) throws Exception {
        assertTrue(Files.exists(pdfFile), "PDF файл должен существовать");
        assertTrue(Files.size(pdfFile) > 0, "PDF файл не должен быть пустым");

        try (PDDocument document = PDDocument.load(pdfFile.toFile())) {
            assertFalse(document.isEncrypted(), "PDF файл не должен быть зашифрован");

            int pageCount = document.getNumberOfPages();
            assertTrue(pageCount > 0, "PDF должен содержать хотя бы одну страницу");

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            assertNotNull(text, "Текст из PDF не должен быть null");

            System.out.println("✓ PDF файл " + pdfFile.getFileName() + ": " +
                    pageCount + " страниц, текстовая длина: " + text.length());
        }
    }

    private void testXlsxFile(Path xlsxFile) throws Exception {
        assertTrue(Files.exists(xlsxFile), "XLSX файл должен существовать");
        assertTrue(Files.size(xlsxFile) > 0, "XLSX файл не должен быть пустым");

        try (Workbook workbook = new XSSFWorkbook(Files.newInputStream(xlsxFile))) {
            int sheetCount = workbook.getNumberOfSheets();
            assertTrue(sheetCount > 0, "XLSX файл должен содержать хотя бы один лист");

            for (int i = 0; i < sheetCount; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                assertNotNull(sheet, "Лист " + i + " не должен быть null");

                String sheetName = sheet.getSheetName();
                assertNotNull(sheetName, "Имя листа не должно быть null");

                int rowCount = sheet.getPhysicalNumberOfRows();
                assertTrue(rowCount >= 0, "Количество строк должно быть неотрицательным");

                if (rowCount > 0) {
                    Row firstRow = sheet.getRow(0);
                    if (firstRow != null) {
                        int cellCount = firstRow.getPhysicalNumberOfCells();
                        assertTrue(cellCount >= 0, "Количество ячеек должно быть неотрицательным");
                    }
                }

                System.out.println("  Лист '" + sheetName + "': " + rowCount + " строк");
            }

            System.out.println("✓ XLSX файл " + xlsxFile.getFileName() + ": " +
                    sheetCount + " листов");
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