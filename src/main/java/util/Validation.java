package util;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class Validation {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validation() {
    }

    public static String text(String value, String field, int max) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException("Informe " + field + ".");
        }
        String v = value.trim();
        if (v.length() > max) {
            throw new AppException(field + " não pode ultrapassar " + max + " caracteres.");
        }
        return v;
    }

    public static String optional(String value, int max) {
        if (value == null) {
            return null;
        }
        String v = value.trim();
        return v.isEmpty() ? null : (v.length() > max ? v.substring(0, max) : v);
    }

    public static int integer(String value, String field, int min, int max) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException("Informe " + field + ".");
        }
        try {
            int n = Integer.parseInt(value.trim());
            if (n < min || n > max) {
                throw new AppException(field + " deve estar entre " + min + " e " + max + ".");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new AppException(field + " deve ser um número inteiro.");
        }
    }

    public static double decimal(String value, String field, double min) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException("Informe " + field + ".");
        }
        try {
            String normalized = value.trim().replace("R$", "").replace(" ", "").replace(",", ".");
            double n = Double.parseDouble(normalized);
            if (n < min) {
                throw new AppException(field + " não pode ser menor que " + min + ".");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new AppException(field + " deve ser um valor numérico.");
        }
    }

    public static String cpf(String value) {
        String cpf = digits(value);
        if (cpf.length() != 11) {
            throw new AppException("CPF deve conter 11 dígitos.");
        }
        if (cpf.matches("(\\d)\\1{10}")) {
            throw new AppException("CPF inválido.");
        }
        int[] weights1 = {10, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] weights2 = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
        int d1 = checkDigit(cpf, weights1);
        int d2 = checkDigit(cpf, weights2);
        if (d1 != Character.getNumericValue(cpf.charAt(9)) || d2 != Character.getNumericValue(cpf.charAt(10))) {
            throw new AppException("CPF inválido.");
        }
        return formatCpf(cpf);
    }

    private static int checkDigit(String cpf, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * weights[i];
        }
        int rest = sum % 11;
        return rest < 2 ? 0 : 11 - rest;
    }

    public static String digits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    public static String formatCpf(String value) {
        String d = digits(value);
        if (d.length() != 11) {
            return value;
        }
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public static String email(String value) {
        String v = optional(value, 180);
        if (v != null && !EMAIL.matcher(v).matches()) {
            throw new AppException("E-mail inválido.");
        }
        return v;
    }

    public static LocalDate date(LocalDate value, String field) {
        if (value == null) {
            throw new AppException("Informe " + field + ".");
        }
        return value;
    }

    public static void futureOrToday(LocalDate value, String field) {
        if (value.isBefore(LocalDate.now())) {
            throw new AppException(field + " não pode ser anterior à data atual.");
        }
    }

    public static void positive(int value, String field) {
        if (value <= 0) {
            throw new AppException(field + " deve ser maior que zero.");
        }
    }
}
