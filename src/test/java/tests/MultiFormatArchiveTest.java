package tests;

import com.github.junrar.Archive;
import com.github.junrar.rarfile.FileHeader;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Расширенная проверка архивов с CSV, PDF и XLSX файлами")
public class MultiFormatArchiveTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Проверка CSV файлов в архиве Test_csv.rar")
    void testCsvArchiveContents() throws Exception {

        Path archivePath = getResourcePath("archives/Test_csv.rar");
        Path extractDir = tempDir.resolve("csv_extract");
        Files.createDirectories(extractDir);

        extractRarArchive(archivePath, extractDir);

        List<Path> csvFiles = findFilesByExtension(extractDir, ".csv");
        assertFalse(csvFiles.isEmpty(), "В архиве должен быть хотя бы один CSV файл");

        for (Path csvFile : csvFiles) {
            testCsvFile(csvFile);
        }
    }

    @Test
    @DisplayName("Проверка PDF файлов в архиве Test_pdf.rar")
    void testPdfArchiveContents() throws Exception {
        Path archivePath = getResourcePath("archives/Test_pdf.rar");
        Path extractDir = tempDir.resolve("pdf_extract");
        Files.createDirectories(extractDir);

        extractRarArchive(archivePath, extractDir);

        List<Path> pdfFiles = findFilesByExtension(extractDir, ".pdf");
        assertFalse(pdfFiles.isEmpty(), "В архиве должен быть хотя бы один PDF файл");

        for (Path pdfFile : pdfFiles) {
            testPdfFile(pdfFile);
        }
    }

    @Test
    @DisplayName("Проверка XLSX файлов в архиве Test_xlsx.rar")
    void testXlsxArchiveContents() throws Exception {
        Path archivePath = getResourcePath("archives/Test_xlsx.rar");
        Path extractDir = tempDir.resolve("xlsx_extract");
        Files.createDirectories(extractDir);

        extractRarArchive(archivePath, extractDir);

        List<Path> xlsxFiles = findFilesByExtension(extractDir, ".xlsx");
        assertFalse(xlsxFiles.isEmpty(), "В архиве должен быть хотя бы один XLSX файл");

        for (Path xlsxFile : xlsxFiles) {
            testXlsxFile(xlsxFile);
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

            System.out.println("CSV файл " + csvFile.getFileName() + ": " +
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

            System.out.println("PDF файл " + pdfFile.getFileName() + ": " +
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

                System.out.println("Лист '" + sheetName + "': " + rowCount + " строк");
            }

            System.out.println("XLSX файл " + xlsxFile.getFileName() + ": " +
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

    private void extractRarArchive(Path archivePath, Path targetDir) throws Exception {
        try (Archive archive = new Archive(archivePath.toFile())) {
            FileHeader fileHeader;
            while ((fileHeader = archive.nextFileHeader()) != null) {
                if (fileHeader.isDirectory()) {
                    Files.createDirectories(targetDir.resolve(fileHeader.getFileNameString()));
                } else {
                    Path filePath = targetDir.resolve(fileHeader.getFileNameString());
                    Files.createDirectories(filePath.getParent());
                    try (OutputStream os = Files.newOutputStream(filePath)) {
                        archive.extractFile(fileHeader, os);
                    }
                }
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