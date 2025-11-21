package com.example.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DatabaseWrapper {

    private static final String DB_PATH = "C:\\Users\\jeani\\Documents\\Development\\SoftwareEngineer\\oficinas\\simple-api-pix-for-qas\\db.sqlite";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;
    private static final String SQL_FILES_PATH = "sqls/";

    public static List<Map<String, Object>> query(String sql) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                results.add(row);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao executar query: " + sql, e);
        }
        
        return results;
    }

    public static Map<String, Object> queryFirst(String sql) {
        List<Map<String, Object>> results = query(sql);
        return results.isEmpty() ? null : results.get(0);
    }

    public static String readSqlFile(String fileName) {
        if (!fileName.endsWith(".sql")) {
            fileName = fileName + ".sql";
        }
        
        String filePath = SQL_FILES_PATH + fileName;
        
        try (InputStream inputStream = DatabaseWrapper.class.getClassLoader()
                .getResourceAsStream(filePath)) {
            
            if (inputStream == null) {
                throw new RuntimeException("Arquivo SQL não encontrado: " + filePath);
            }
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                
                return reader.lines()
                        .collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler arquivo SQL: " + filePath, e);
        }
    }

    public static List<Map<String, Object>> queryFromFile(String fileName) {
        String sql = readSqlFile(fileName);
        return query(sql);
    }

    public static Map<String, Object> queryFirstFromFile(String fileName) {
        String sql = readSqlFile(fileName);
        return queryFirst(sql);
    }
}
