package com.youthconnect.youthconnect_id.system.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BackupScriptTests {

    private static final String BACKUP = """
            -- YouthConnect SQL Backup
            SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
            SET time_zone = "+00:00";
            START TRANSACTION;
            SET FOREIGN_KEY_CHECKS=0;
            DROP TABLE IF EXISTS `tbl_user`;
            CREATE TABLE `tbl_user` (
              `name` varchar(50) DEFAULT 'a;b'
            ) ENGINE=InnoDB;
            -- Dumping data for table `tbl_user`
            INSERT INTO `tbl_user` VALUES
            (1, 'It''s; DROP TABLE x; -- \\\\'),
            (2, NULL);
            SET FOREIGN_KEY_CHECKS=1;
            COMMIT;
            """;

    @Test
    void readsABackup() {
        BackupScript script = parse(BACKUP);

        assertThat(script.statements()).hasSize(9);
        assertThat(script.statements().get(6)).contains("'It''s; DROP TABLE x; -- \\\\'),\n(2, NULL)");
        assertThat(script.tables()).containsExactly("tbl_user");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "DROP DATABASE youthconnectdb;",
            "DELETE FROM tbl_user;",
            "GRANT ALL ON *.* TO someone;",
            "SET GLOBAL general_log = 1;",
            "CREATE TABLE copied AS SELECT * FROM tbl_user;",
            "just some text" })
    void refusesAnythingElse(String sql) {
        assertThatIllegalArgumentException().isThrownBy(() -> parse(BACKUP + sql));
    }

    @Test
    void refusesABackupWithoutAllTables() {
        BackupScript script = parse(BACKUP);

        script.requireTables(List.of("tbl_user"));
        assertThatIllegalArgumentException().isThrownBy(() -> script.requireTables(List.of("tbl_user", "tbl_event")))
                .withMessageContaining("tbl_event");
        assertThatIllegalArgumentException().isThrownBy(() -> parse(" ").requireTables(List.of("tbl_user")));
    }

    private static BackupScript parse(String sql) {
        return BackupScript.parse(sql.getBytes(StandardCharsets.UTF_8));
    }
}
