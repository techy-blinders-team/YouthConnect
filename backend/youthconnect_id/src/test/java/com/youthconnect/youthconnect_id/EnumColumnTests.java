package com.youthconnect.youthconnect_id;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import jakarta.persistence.Column;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Table;
import jakarta.persistence.metamodel.EntityType;

/** Hibernate compares only the types of the columns, not which values an enum column accepts. */
@SpringBootTest
@ActiveProfiles("test")
class EnumColumnTests {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void theDatabaseAcceptsEveryEnumValue() {
        int checkedColumns = 0;
        for (EntityType<?> entity : entityManagerFactory.getMetamodel().getEntities()) {
            for (Field field : entity.getJavaType().getDeclaredFields()) {
                if (!field.getType().isEnum()) {
                    continue;
                }
                String table = entity.getJavaType().getAnnotation(Table.class).name();
                String column = field.getAnnotation(Column.class).name();
                assertThat(valuesInDatabase(table, column))
                        .as("Values of %s.%s. Add a migration when an enum changes.", table, column)
                        .containsAll(Arrays.stream(field.getType().getEnumConstants()).map(value -> ((Enum<?>) value).name()).toList());
                checkedColumns++;
            }
        }
        assertThat(checkedColumns).isPositive();
    }

    private List<String> valuesInDatabase(String table, String column) {
        return jdbcTemplate.queryForList("""
                select v.value_name from information_schema.enum_values v
                join information_schema.columns c
                on c.table_name = v.object_name and c.dtd_identifier = v.enum_identifier
                where c.table_name = ? and c.column_name = ?""", String.class,
                table.toUpperCase(Locale.ROOT), column.toUpperCase(Locale.ROOT));
    }
}
