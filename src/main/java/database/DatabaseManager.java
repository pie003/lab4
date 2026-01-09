/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;

/**
 *
 * @author Ирина
 */


import java.io.InputStream;
import java.sql.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class DatabaseManager {
    private final String URL = "jdbc:postgresql://192.168.0.178:5432/postgres";
    private final String USER = "add_user";
    private final String PASSWORD = "adduserpass";

    private Connection connection;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void connect() throws SQLException {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Connected to PostgreSQL!");
    }

    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }


    public void executeSqlFile(String resourcePath) throws Exception {
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new Exception("SQL файл не найден в ресурсах: " + resourcePath);
        }

        String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        is.close();

        String[] statements = sql.split(";"); // разделяем команды по ;
        try (Statement stmt = connection.createStatement()) {
            for (String s : statements) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    public Connection getConnection() {
        return connection;
    }
    
    public void executePreparedStatement(String sql, Object... params) throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new SQLException("Нет подключения к БД");
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            stmt.executeUpdate();
        }
    }

    
    public void importFromExcel(String excelResourcePath, String tableName) throws Exception {

        ExcelReader reader = new ExcelReader();
        List<List<String>> rows = reader.readSheet(excelResourcePath, tableName);

        if (rows.isEmpty()) {
            throw new Exception("Excel лист пуст: " + tableName);
        }

        // первая строка — заголовки
        int columnCount = rows.get(0).size();

        String placeholders = buildPlaceholders(columnCount);

        String sql = "INSERT INTO public." + tableName +
                     " VALUES (" + placeholders + ")";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            for (int i = 1; i < rows.size(); i++) { // пропускаем заголовки
                List<String> row = rows.get(i);

                for (int col = 0; col < columnCount; col++) {
                    ps.setObject(col + 1, normalizeValue(row, col));
                }

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    public DefaultTableModel executeQueryAndReturnTableModel(String sqlResourcePath) throws Exception {
    if (connection == null || connection.isClosed()) {
        throw new SQLException("Нет подключения к БД");
    }

    InputStream is = getClass().getClassLoader().getResourceAsStream(sqlResourcePath);
    if (is == null) throw new Exception("SQL файл не найден: " + sqlResourcePath);
    String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
    is.close();

    try (Statement stmt = connection.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

        ResultSetMetaData meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        String[] columnNames = new String[columnCount];
        for (int i = 0; i < columnCount; i++) {
            columnNames[i] = meta.getColumnLabel(i + 1);
        }

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        while (rs.next()) {
            Object[] row = new Object[columnCount];
            for (int i = 0; i < columnCount; i++) {
                row[i] = rs.getObject(i + 1);
            }
            tableModel.addRow(row);
        }

        return tableModel;
        }
    }


    private String buildPlaceholders(int count) {
        return "?,".repeat(count - 1) + "?";
    }

    private Object normalizeValue(List<String> row, int index) {
        if (index >= row.size()) return null;

        String value = row.get(index);
        if (value == null || value.isBlank()) return null;

        // попытка привести тип автоматически
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException ignored) {}

        try {
            return Double.valueOf(value);
        } catch (NumberFormatException ignored) {}

        try {
            LocalDate localDate = LocalDate.parse(value, DATE_FORMATTER);
            return Date.valueOf(localDate);
        } catch (DateTimeParseException ignored) {}
        
        return value;
    }
}





