package tests;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

@DisplayName("Проверка XLSX файлов в архиве")
public class XlsxArchiveTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Проверка XLSX файлов в архиве")
    void testXlsxFilesInArchive() throws Exception {
        Path archivePath = getResourcePath("archives/Files.zip");
        Path extractDir = tempDir.resolve("xlsx_extract");
        Files.createDirectories(extractDir);

        extractZipArchive(archivePath, extractDir);

        List<Path> xlsxFiles = findFilesByExtension(extractDir, ".xlsx");


        assertFalse(xlsxFiles.isEmpty(), "В архиве должен быть хотя бы один XLSX файл");

        System.out.println("Найдено XLSX файлов: " + xlsxFiles.size());

        for (Path xlsxFile : xlsxFiles) {
            testXlsxFile(xlsxFile);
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