package com.youthconnect.youthconnect_id.system.service.impl;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.youthconnect.youthconnect_id.system.model.BackupOperationLog;
import com.youthconnect.youthconnect_id.system.repository.BackupOperationLogRepo;
import com.youthconnect.youthconnect_id.system.service.DatabaseBackupService;

@Service
public class DatabaseBackupServiceImpl implements DatabaseBackupService {

    private static final int ROWS_PER_INSERT = 100;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    @Autowired
    private BackupOperationLogRepo backupOperationLogRepo;

    @Override
    public byte[] generateBackup() throws Exception {
        String dbName = getDatabaseName();
        StringBuilder dump = new StringBuilder(1024 * 128);

        dump.append("-- YouthConnect SQL Backup\n");
        dump.append("-- Generated at: ").append(LocalDateTime.now()).append("\n");
        dump.append("-- Database: `").append(dbName).append("`\n\n");
        dump.append("SET SQL_MODE = \"NO_AUTO_VALUE_ON_ZERO\";\n");
        dump.append("SET time_zone = \"+00:00\";\n\n");
        dump.append("START TRANSACTION;\n");
        dump.append("SET FOREIGN_KEY_CHECKS=0;\n\n");

        try (Connection connection = openOwnConnection(); Statement statement = connection.createStatement()) {
            // The same time zone as in the file, so times stay the same after a restore
            statement.execute("SET time_zone = \"+00:00\"");

            List<String> tableNames = getTableNames(connection, dbName);

            for (String tableName : tableNames) {
                dump.append("-- --------------------------------------------------------\n");
                dump.append("-- Table structure for table `").append(tableName).append("`\n");
                dump.append("-- --------------------------------------------------------\n\n");

                String createTableSql = getCreateTableSql(statement, tableName);
                dump.append("DROP TABLE IF EXISTS `").append(tableName).append("`;\n");
                dump.append(createTableSql).append(";\n\n");

                appendTableDataDump(statement, tableName, dump);
                dump.append("\n");
            }
        }

        dump.append("SET FOREIGN_KEY_CHECKS=1;\n");
        dump.append("COMMIT;\n");

        return dump.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public synchronized void restoreBackup(byte[] sqlBackupData) throws Exception {
        BackupScript backup = BackupScript.parse(sqlBackupData);
        try (Connection connection = dataSource.getConnection()) {
            List<String> requiredTables = getTableNames(connection, getDatabaseName());
            // Backups from before Flyway do not have it
            requiredTables.remove(flyway.getConfiguration().getTable());
            backup.requireTables(requiredTables);
        }

        // Kept on disk as well, in case the app stops halfway
        byte[] currentData = generateBackup();
        Path safetyCopy = Files.createTempFile("youthconnectdb_before_restore_", ".sql");
        Files.write(safetyCopy, currentData);

        try {
            replaceDatabase(backup);
        } catch (Exception restoreError) {
            try {
                replaceDatabase(BackupScript.parse(currentData));
            } catch (Exception undoError) {
                undoError.addSuppressed(restoreError);
                throw new IllegalStateException("The restore failed and the old data could not be put back. "
                        + "A copy of it is on the server: " + safetyCopy, undoError);
            }
            Files.delete(safetyCopy);
            throw new IllegalStateException("Nothing was changed. " + restoreError.getMessage(), restoreError);
        }
        Files.delete(safetyCopy);
    }

    private void replaceDatabase(BackupScript backup) throws Exception {
        try (Connection connection = openOwnConnection()) {
            clearExistingTables(connection, getDatabaseName());
            try (Statement statement = connection.createStatement()) {
                for (String sql : backup.statements()) {
                    statement.execute(sql);
                }
            }
        }
        // An older backup brings back older tables
        flyway.migrate();
    }

    /** Not from the pool, because backups and restores change the settings of their connection. */
    private Connection openOwnConnection() throws SQLException {
        return DriverManager.getConnection(datasourceUrl, dbUsername, dbPassword);
    }

    private String getDatabaseName() {
        return datasourceUrl.substring(datasourceUrl.lastIndexOf("/") + 1).split("\\?")[0];
    }

    @Override
    public String generateFilename() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        return "youthconnectdb_backup_" + timestamp + ".sql";
    }

    @Override
    public void recordBackupCreated() {
        BackupOperationLog operationLog = new BackupOperationLog();
        operationLog.setAction("CREATE");
        operationLog.setExecutedAt(LocalDateTime.now());
        backupOperationLogRepo.save(operationLog);
    }

    @Override
    public LocalDateTime getLastBackupCreatedAt() {
        Optional<BackupOperationLog> latestBackupOperation =
                backupOperationLogRepo.findTopByActionOrderByExecutedAtDesc("CREATE");

        return latestBackupOperation.map(BackupOperationLog::getExecutedAt).orElse(null);
    }

    @Override
    public boolean isDatabaseConnected() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2);
        } catch (Exception ex) {
            return false;
        }
    }

    private List<String> getTableNames(Connection connection, String dbName) throws Exception {
        List<String> tableNames = new ArrayList<>();
        DatabaseMetaData metaData = connection.getMetaData();

        try (ResultSet resultSet = metaData.getTables(dbName, null, "%", new String[] { "TABLE" })) {
            while (resultSet.next()) {
                String tableName = resultSet.getString("TABLE_NAME");
                if (tableName != null && !tableName.isBlank()) {
                    tableNames.add(tableName);
                }
            }
        }

        tableNames.sort(String::compareTo);
        return tableNames;
    }

    private String getCreateTableSql(Statement statement, String tableName) throws Exception {
        try (ResultSet resultSet = statement.executeQuery("SHOW CREATE TABLE `" + tableName + "`")) {
            if (!resultSet.next()) {
                throw new RuntimeException("Unable to get table definition for " + tableName);
            }
            return resultSet.getString(2);
        }
    }

    private void appendTableDataDump(Statement statement, String tableName, StringBuilder dump) throws Exception {
        try (ResultSet resultSet = statement.executeQuery("SELECT * FROM `" + tableName + "`")) {
            ResultSetMetaData metadata = resultSet.getMetaData();
            int columnCount = metadata.getColumnCount();
            int rowCount = 0;

            while (resultSet.next()) {
                if (rowCount == 0) {
                    dump.append("-- Dumping data for table `").append(tableName).append("`\n");
                }
                // Short statements, because the database refuses very long ones
                if (rowCount % ROWS_PER_INSERT == 0) {
                    dump.append(rowCount == 0 ? "" : ";\n");
                    dump.append("INSERT INTO `").append(tableName).append("` VALUES\n");
                } else {
                    dump.append(",\n");
                }
                rowCount++;

                dump.append("(");
                for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
                    if (columnIndex > 1) {
                        dump.append(", ");
                    }
                    Object value = resultSet.getObject(columnIndex);
                    if (value instanceof Timestamp) {
                        // The text is what the database holds. The object is converted to another time zone
                        value = resultSet.getString(columnIndex);
                    }
                    dump.append(toSqlLiteral(value));
                }
                dump.append(")");
            }

            if (rowCount > 0) {
                dump.append(";\n");
            }
        }
    }

    private String toSqlLiteral(Object value) {
        if (value == null) {
            return "NULL";
        }

        if (value instanceof Number) {
            return value.toString();
        }

        if (value instanceof Boolean) {
            return ((Boolean) value) ? "1" : "0";
        }

        String text = value.toString()
                .replace("\\", "\\\\")
                .replace("'", "''")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
        return "'" + text + "'";
    }

    private void clearExistingTables(Connection connection, String dbName) throws Exception {
        List<String> existingTables = getTableNames(connection, dbName);

        try (Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS=0");
            for (String tableName : existingTables) {
                statement.execute("DROP TABLE IF EXISTS `" + tableName + "`");
            }
            statement.execute("SET FOREIGN_KEY_CHECKS=1");
        }
    }
}