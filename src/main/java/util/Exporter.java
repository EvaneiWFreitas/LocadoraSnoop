package util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import model.ReportResult;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class Exporter {
    private Exporter() {
    }

    public static Path destination(File selected, File currentDirectory, String defaultName, String extension) {
        Path file = selected.toPath();
        if (!file.isAbsolute()) {
            file = currentDirectory.toPath().resolve(file);
        }
        if (Files.isDirectory(file)) {
            file = file.resolve(defaultName);
        }
        String name = file.getFileName().toString();
        if (!name.toLowerCase().endsWith(extension.toLowerCase())) {
            file = file.resolveSibling(name + extension);
        }
        try {
            Files.createDirectories(file.getParent());
        } catch (IOException e) {
            throw new AppException("Não foi possível criar o diretório de destino: " + e.getMessage(), e);
        }
        return file;
    }

    public static void pdf(ReportResult report, Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, new FileOutputStream(file.toFile()));
            document.open();
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA, BaseFont.WINANSI, 16, Font.BOLD);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA, BaseFont.WINANSI, 9, Font.BOLD, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, BaseFont.WINANSI, 8, Font.NORMAL);
            Paragraph title = new Paragraph(report.titulo(), titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            title.setSpacingAfter(12);
            document.add(title);
            document.add(new Paragraph("LOCADORA SNOOP - Emitido em "
                    + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    cellFont));
            document.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(Math.max(1, report.colunas().size()));
            table.setWidthPercentage(100);
            for (String header : report.colunas()) {
                PdfPCell cell = new PdfPCell(new Paragraph(header, headerFont));
                cell.setBackgroundColor(new Color(21, 101, 192));
                cell.setPadding(5);
                table.addCell(cell);
            }
            for (var row : report.linhas()) {
                for (Object value : row) {
                    table.addCell(new PdfPCell(new Paragraph(value == null ? "" : String.valueOf(value), cellFont)));
                }
            }
            document.add(table);
            document.close();
        } catch (Exception e) {
            throw new AppException("Erro ao exportar PDF: " + e.getMessage(), e);
        }
    }

    public static void excel(ReportResult report, Path file) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Sheet sheet = workbook.createSheet(safeSheetName(report.titulo()));
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.BLUE.getIndex());
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            Row header = sheet.createRow(0);
            for (int i = 0; i < report.colunas().size(); i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(report.colunas().get(i));
                cell.setCellStyle(headerStyle);
            }
            int r = 1;
            for (var values : report.linhas()) {
                Row row = sheet.createRow(r++);
                for (int i = 0; i < values.size(); i++) {
                    Object value = values.get(i);
                    Cell cell = row.createCell(i);
                    if (value instanceof Number number) {
                        cell.setCellValue(number.doubleValue());
                    } else {
                        cell.setCellValue(value == null ? "" : String.valueOf(value));
                    }
                }
            }
            for (int i = 0; i < report.colunas().size(); i++) {
                sheet.autoSizeColumn(i);
            }
            try (FileOutputStream out = new FileOutputStream(file.toFile())) {
                workbook.write(out);
            }
        } catch (Exception e) {
            throw new AppException("Erro ao exportar Excel: " + e.getMessage(), e);
        }
    }

    private static String safeSheetName(String title) {
        String name = title == null ? "Relatorio" : title.replaceAll("[\\\\/*?:\\]\\[]", "_");
        return name.substring(0, Math.min(31, name.length()));
    }
}
