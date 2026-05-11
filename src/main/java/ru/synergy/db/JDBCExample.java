package ru.synergy.db;

import java.sql.*;

public class JDBCExample {
    static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/Organizations";
        String user = "admin";
        String password = "admin_password";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            if (conn != null) {
                System.out.println("Подключение к базе данных установлено.");
                System.out.println("=".repeat(80));

                // 1. Запрос: Общее количество контрагентов
                System.out.println("1. Общее количество контрагентов:");
                getTotalContractorsCount(conn);
                System.out.println("-".repeat(80));

                // 2. Запрос: Сводная таблица по типам юрлиц
                System.out.println("\n2. Сводная таблица по типам юридических лиц:");
                getGroupedByTypeReport(conn);
                System.out.println("-".repeat(80));

                // 3. Запрос: Таблица всех контрагентов
                System.out.println("\n3. Таблица всех контрагентов:");
                getAllContractorsTable(conn);
            }

        } catch (SQLException e) {
            System.err.println(" Ошибка при работе с базой данных: " + e.getMessage());
        }
    }

     // 1. Выводит общее количество записей в таблице organizations.

    private static void getTotalContractorsCount(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM organization";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("Всего контрагентов: " + count);
            }
        }
    }


      //2. Выводит таблицу, сгруппированную по типу контрагента.
      //Колонки: Тип, Количество, Сумма гонораров.

    private static void getGroupedByTypeReport(Connection conn) throws SQLException {

        String sql = """
            SELECT 
                o.name AS type, 
                COUNT(DISTINCT o.organization_id) AS count, 
                COALESCE(SUM(c.amount), 0) AS total_fee
            FROM organization o
            LEFT JOIN contract c ON o.organization_id = c.organization_id
            GROUP BY o.name;
            """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Заголовок таблицы
            System.out.printf("%-30s | %12s | %18s%n", "Тип юрлица", "Количество", "Сумма гонораров");
            System.out.println("-".repeat(65));

            // Вывод строк результата
            while (rs.next()) {
                String type = rs.getString("type");
                int count = rs.getInt("count");
                double totalFee = rs.getDouble("total_fee");

                System.out.printf("%-30s | %12d | %18.2f руб.%n", type, count, totalFee);
            }
        }
    }


     // 3. Выводит таблицу всех контрагентов с основными данными.

    private static void getAllContractorsTable(Connection conn) throws SQLException {
        String sql = """
            SELECT 
                name AS "Наименование", 
                inn AS "ИНН (Налоговый №)", 
                address AS "Адрес",
                phone AS "Телефон", 
                email AS "Email"
            FROM organization;
            """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {


            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            //  строка заголовка
            StringBuilder headerLine = new StringBuilder();
            for (int i = 1; i <= columnCount; i++) {
                String colName = metaData.getColumnLabel(i);
                int colWidth = Math.max(colName.length(), 25); // Минимальная ширина столбца

                headerLine.append(String.format("%-" + colWidth + "s | ", colName));

                //  разделитель строк нужной длины
                for (int j = 0; j < colWidth; j++) headerLine.append("-");
                headerLine.append("-+-");
            }

            System.out.println(headerLine.toString().replaceAll("\\| -\\+- $", "")); // Убираем лишнее в конце

            // Вывод данных из ResultSet
            while (rs.next()) {
                StringBuilder rowLine = new StringBuilder();

                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    if (value == null) value = ""; // Заменяем NULL на пустую строку

                    int colWidth = Math.max(metaData.getColumnLabel(i).length(), 25);
                    rowLine.append(String.format("%-" + colWidth + "s | ", value));

                    for (int j = 0; j < colWidth; j++) rowLine.append("-");
                    rowLine.append("-+-");
                }

                System.out.println(rowLine.toString().replaceAll("\\| -\\+- $", ""));
            }
        }
    }
}