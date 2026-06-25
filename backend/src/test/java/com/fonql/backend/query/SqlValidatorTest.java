package com.fonql.backend.query;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SqlValidatorTest {
    private final SqlValidator validator = new SqlValidator();

    @Test
    void rejectsBlankSql() {
        assertThatThrownBy(() -> validator.validateAndNormalize("   "))
                .isInstanceOf(SqlValidationException.class)
                .hasMessageContaining("ne sme biti prazan");
    }

    @Test
    void allowsSelect() {
        assertThat(validator.validateAndNormalize("SELECT * FROM STUDENT"))
                .isEqualTo("SELECT * FROM STUDENT");
    }

    @Test
    void allowsWith() {
        assertThat(validator.validateAndNormalize("WITH s AS (SELECT * FROM STUDENT) SELECT * FROM s"))
                .isEqualTo("WITH s AS (SELECT * FROM STUDENT) SELECT * FROM s");
    }

    @Test
    void rejectsDelete() {
        assertThatThrownBy(() -> validator.validateAndNormalize("DELETE FROM STUDENT"))
                .isInstanceOf(SqlValidationException.class)
                .hasMessageContaining("SELECT i WITH");
    }

    @Test
    void rejectsInsert() {
        assertThatThrownBy(() -> validator.validateAndNormalize("INSERT INTO STUDENT VALUES (1)"))
                .isInstanceOf(SqlValidationException.class)
                .hasMessageContaining("SELECT i WITH");
    }

    @Test
    void rejectsMultipleStatements() {
        assertThatThrownBy(() -> validator.validateAndNormalize("SELECT * FROM STUDENT; SELECT * FROM PREDMET"))
                .isInstanceOf(SqlValidationException.class)
                .hasMessageContaining("Tačka-zarez");
    }

    @Test
    void allowsCommentBeforeSelect() {
        assertThat(validator.validateAndNormalize("-- komentar\nSELECT * FROM STUDENT"))
                .isEqualTo("SELECT * FROM STUDENT");
    }

    @Test
    void allowsOneTrailingSemicolon() {
        assertThat(validator.validateAndNormalize("SELECT * FROM STUDENT;"))
                .isEqualTo("SELECT * FROM STUDENT");
    }

    @Test
    void rejectsSelectThenDropTable() {
        assertThatThrownBy(() -> validator.validateAndNormalize("SELECT * FROM STUDENT; DROP TABLE STUDENT"))
                .isInstanceOf(SqlValidationException.class)
                .hasMessageContaining("Tačka-zarez");
    }
}
