package tests;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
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

@DisplayName("Проверка PDF файлов в архиве")
public class PdfArchiveTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Проверка PDF файлов в архиве")
    void testPdfFilesInArchive() throws Exception {
        Path archivePath = getResourcePath("archives/Files.zip");
        Path extractDir = tempDir.resolve("pdf_extract");
        Files.createDirectories(extractDir);

        extractZipArchive(archivePath, extractDir);

        List<Path> pdfFiles = findFilesByExtension(extractDir, ".pdf");


        assertFalse(pdfFiles.isEmpty(), "В архиве должен быть хотя бы один PDF файл");

        System.out.println("Найдено PDF файлов: " + pdfFiles.size());

        for (Path pdfFile : pdfFiles) {
            testPdfFile(pdfFile);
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