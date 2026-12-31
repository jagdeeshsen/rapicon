package com.example.rapicon.MaterialSupply.Entity;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.xssf.usermodel.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class SheetReader {
    static final int MAX_ROWS = 1000;
    private static final Set<String> NUMERIC = Set.of("price", "gstrate", "stockqty", "minorderqty", "qtystep");

    public record Row(int number, Map<String, String> values, byte[] image) {
        public String get(String column) { return values.getOrDefault(column.toLowerCase(Locale.ROOT), ""); }
    }
    public record Table(Set<String> headers, List<Row> rows) {}

    public static Table read(MultipartFile file) throws IOException {
        String name = Objects.toString(file.getOriginalFilename(), "").toLowerCase(Locale.ROOT);
        if (name.endsWith(".csv")) return csv(file.getInputStream());
        if (name.endsWith(".xlsx")) return xlsx(file.getInputStream());
        throw new IllegalArgumentException("Upload a .csv or .xlsx file.");
    }

    private static Table csv(InputStream in) throws IOException {
        List<String> headers = new ArrayList<>();
        List<Row> rows = new ArrayList<>();
        try (var parser = CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).get()
                .parse(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (CSVRecord record : parser) {
                if (record.getRecordNumber() == 1) {
                    record.forEach(h -> headers.add(header(h)));
                    continue;
                }
                Map<String, String> values = new HashMap<>();
                for (int i = 0; i < Math.min(headers.size(), record.size()); i++) values.put(headers.get(i), record.get(i).trim());
                // add(rows, (int) record.getRecordNumber(), values);
                add(rows, (int) record.getRecordNumber(), values, null);   // in csv()
            }
        }
        return new Table(new HashSet<>(headers), rows);
    }

    private static Table xlsx(InputStream in) throws IOException {
        try (Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = book.getSheetAt(0);
            DataFormatter formatter = new DataFormatter(Locale.US);
            var head = sheet.getRow(0);
            if (head == null) return new Table(Set.of(), List.of());
            Map<Integer, String> headers = new HashMap<>();
            head.forEach(c -> headers.put(c.getColumnIndex(), header(formatter.formatCellValue(c))));
            List<Row> rows = new ArrayList<>();

            Map<Integer, byte[]> pictures = new HashMap<>();
            if (sheet instanceof XSSFSheet xs && xs.getDrawingPatriarch() != null) {
                for (XSSFShape shape : xs.getDrawingPatriarch().getShapes()) {
                    if (shape instanceof XSSFPicture picture && picture.getClientAnchor() != null
                            && "image".equals(headers.get((int) picture.getClientAnchor().getCol1())))
                        pictures.put(picture.getClientAnchor().getRow1(), picture.getPictureData().getData());
                }
            }


            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                var row = sheet.getRow(i);
                if (row == null) continue;
                Map<String, String> values = new HashMap<>();
                for (var entry : headers.entrySet()) {
                    Cell cell = row.getCell(entry.getKey());
                    if (cell == null) continue;
                    values.put(entry.getValue(), text(cell, entry.getValue(), formatter).trim());
                }
                // add(rows, i + 1, values);
                add(rows, i + 1, values, pictures.get(i));
            }
            return new Table(new HashSet<>(headers.values()), rows);
        }
    }

    private static String text(Cell cell, String column, DataFormatter formatter) {
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        if (type == CellType.NUMERIC && (NUMERIC.contains(column) || cell.getCellType() == CellType.FORMULA))
            return BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
        if (type == CellType.STRING) return cell.getStringCellValue();
        return formatter.formatCellValue(cell);
    }

    private static String header(String value) {
        return value.replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT);
    }

    private static void add(List<Row> rows, int number, Map<String, String> values, byte[] image) {
        if (image == null && values.values().stream().allMatch(String::isBlank)) return;
        if (rows.size() == MAX_ROWS) throw new IllegalArgumentException("A file can have at most " + MAX_ROWS + " products.");
        rows.add(new Row(number, values, image));
    }
}
