package model;

import java.util.List;

public record ReportResult(String titulo, List<String> colunas, List<List<Object>> linhas) {
}
