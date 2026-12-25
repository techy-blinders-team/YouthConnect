package com.youthconnect.youthconnect_id.system.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The statements of a backup file. Accepts only what {@link DatabaseBackupServiceImpl#generateBackup()}
 * writes, so an uploaded file cannot run any other SQL.
 */
record BackupScript(List<String> statements, Set<String> tables) {

    private static final Pattern CREATE_TABLE = Pattern.compile("CREATE TABLE `(\\w+)` \\(.*", Pattern.DOTALL);

    private static final Pattern ALLOWED = Pattern.compile(
            "SET (SQL_MODE|time_zone|FOREIGN_KEY_CHECKS) ?= ?[\\w\"+:]+"
                    + "|START TRANSACTION|COMMIT"
                    + "|DROP TABLE IF EXISTS `\\w+`"
                    + "|CREATE TABLE `\\w+` \\(.*"
                    + "|INSERT INTO `\\w+` VALUES\\s\\(.*",
            Pattern.DOTALL);

    static BackupScript parse(byte[] file) {
        List<String> statements = split(new String(file, StandardCharsets.UTF_8));
        Set<String> tables = new TreeSet<>();
        for (String statement : statements) {
            if (!ALLOWED.matcher(statement).matches()) {
                throw new IllegalArgumentException("Only a backup created on this page can be restored.");
            }
            Matcher createTable = CREATE_TABLE.matcher(statement);
            if (createTable.matches()) {
                tables.add(createTable.group(1));
            }
        }
        return new BackupScript(statements, tables);
    }

    void requireTables(Collection<String> requiredTables) {
        Set<String> missing = new TreeSet<>(requiredTables);
        missing.removeAll(tables);
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("The backup is incomplete. Missing tables: " + String.join(", ", missing));
        }
    }

    /** Splits at each semicolon that is not inside quotes, and leaves out the comment lines. */
    private static List<String> split(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder statement = new StringBuilder();
        char quote = 0;

        for (int i = 0; i < sql.length(); i++) {
            char character = sql.charAt(i);
            boolean isLineStart = i == 0 || sql.charAt(i - 1) == '\n';

            if (quote == 0 && isLineStart && sql.startsWith("--", i)) {
                int lineEnd = sql.indexOf('\n', i);
                i = lineEnd == -1 ? sql.length() : lineEnd;
                continue;
            }
            if (quote == 0 && character == ';') {
                addStatement(statements, statement);
                continue;
            }

            statement.append(character);
            if (quote != 0 && character == '\\' && i + 1 < sql.length()) {
                statement.append(sql.charAt(++i));
            } else if (quote == 0 && (character == '\'' || character == '"' || character == '`')) {
                quote = character;
            } else if (character == quote) {
                quote = 0;
            }
        }
        addStatement(statements, statement);
        return statements;
    }

    private static void addStatement(List<String> statements, StringBuilder statement) {
        if (!statement.toString().isBlank()) {
            statements.add(statement.toString().trim());
        }
        statement.setLength(0);
    }
}
