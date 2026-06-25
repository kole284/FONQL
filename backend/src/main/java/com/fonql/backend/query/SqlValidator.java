package com.fonql.backend.query;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SqlValidator {
    private static final Set<String> ALLOWED_FIRST_TOKENS = Set.of("SELECT", "WITH");
    private static final Set<String> FORBIDDEN_TOKENS = Set.of(
            "INSERT", "UPDATE", "DELETE", "MERGE", "DROP", "ALTER", "CREATE",
            "TRUNCATE", "GRANT", "REVOKE", "COMMIT", "ROLLBACK", "CALL",
            "EXEC", "BEGIN", "DECLARE"
    );
    private static final Pattern TOKEN_PATTERN = Pattern.compile("[A-Z][A-Z0-9_$#]*");

    public String validateAndNormalize(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new SqlValidationException("SQL upit ne sme biti prazan.");
        }

        ParsedSql parsed = parse(sql);
        String normalized = trimOptionalTrailingSemicolon(parsed.sqlWithoutComments()).trim();
        if (normalized.isEmpty()) {
            throw new SqlValidationException("SQL upit ne sme biti prazan.");
        }

        List<String> tokens = tokens(parsed.validationText());
        if (tokens.isEmpty()) {
            throw new SqlValidationException("SQL upit ne sme biti prazan.");
        }

        String firstToken = tokens.get(0);
        if (!ALLOWED_FIRST_TOKENS.contains(firstToken)) {
            throw new SqlValidationException("Dozvoljeni su samo SELECT i WITH upiti.");
        }

        for (String token : tokens) {
            if (FORBIDDEN_TOKENS.contains(token)) {
                throw new SqlValidationException("SQL upit sadrži zabranjenu naredbu: " + token + ".");
            }
        }

        return normalized;
    }

    private ParsedSql parse(String sql) {
        StringBuilder sqlWithoutComments = new StringBuilder(sql.length());
        StringBuilder validationText = new StringBuilder(sql.length());
        int semicolonCount = 0;
        int lastSemicolonIndex = -1;

        for (int i = 0; i < sql.length(); i++) {
            char current = sql.charAt(i);
            char next = i + 1 < sql.length() ? sql.charAt(i + 1) : '\0';

            if (current == '-' && next == '-') {
                sqlWithoutComments.append(' ');
                validationText.append(' ');
                i += 2;
                while (i < sql.length() && sql.charAt(i) != '\n' && sql.charAt(i) != '\r') {
                    sqlWithoutComments.append(' ');
                    validationText.append(' ');
                    i++;
                }
                if (i < sql.length()) {
                    sqlWithoutComments.append(sql.charAt(i));
                    validationText.append(' ');
                }
                continue;
            }

            if (current == '/' && next == '*') {
                sqlWithoutComments.append(' ');
                validationText.append(' ');
                i += 2;
                boolean closed = false;
                while (i < sql.length()) {
                    char blockCurrent = sql.charAt(i);
                    char blockNext = i + 1 < sql.length() ? sql.charAt(i + 1) : '\0';
                    if (blockCurrent == '*' && blockNext == '/') {
                        sqlWithoutComments.append(' ');
                        validationText.append(' ');
                        i++;
                        closed = true;
                        break;
                    }
                    sqlWithoutComments.append(blockCurrent == '\n' || blockCurrent == '\r' ? blockCurrent : ' ');
                    validationText.append(' ');
                    i++;
                }
                if (!closed) {
                    throw new SqlValidationException("Block komentar nije zatvoren.");
                }
                continue;
            }

            if (current == '\'') {
                sqlWithoutComments.append(current);
                validationText.append(' ');
                i++;
                boolean closed = false;
                while (i < sql.length()) {
                    char stringCurrent = sql.charAt(i);
                    sqlWithoutComments.append(stringCurrent);
                    validationText.append(' ');
                    if (stringCurrent == '\'') {
                        if (i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
                            sqlWithoutComments.append(sql.charAt(i + 1));
                            validationText.append(' ');
                            i += 2;
                            continue;
                        }
                        closed = true;
                        break;
                    }
                    i++;
                }
                if (!closed) {
                    throw new SqlValidationException("String literal nije zatvoren.");
                }
                continue;
            }

            if (current == '"') {
                sqlWithoutComments.append(current);
                validationText.append(' ');
                i++;
                boolean closed = false;
                while (i < sql.length()) {
                    char quotedCurrent = sql.charAt(i);
                    sqlWithoutComments.append(quotedCurrent);
                    validationText.append(' ');
                    if (quotedCurrent == '"') {
                        closed = true;
                        break;
                    }
                    i++;
                }
                if (!closed) {
                    throw new SqlValidationException("Citirani identifikator nije zatvoren.");
                }
                continue;
            }

            if (current == ';') {
                semicolonCount++;
                lastSemicolonIndex = validationText.length();
            }

            sqlWithoutComments.append(current);
            validationText.append(current);
        }

        String validation = validationText.toString();
        if (semicolonCount > 1) {
            throw new SqlValidationException("Dozvoljena je samo jedna SQL naredba.");
        }
        if (semicolonCount == 1 && !validation.substring(lastSemicolonIndex + 1).trim().isEmpty()) {
            throw new SqlValidationException("Tačka-zarez je dozvoljena samo na kraju upita.");
        }

        return new ParsedSql(sqlWithoutComments.toString(), validation);
    }

    private String trimOptionalTrailingSemicolon(String sql) {
        String trimmed = sql.trim();
        if (trimmed.endsWith(";")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private List<String> tokens(String sql) {
        Matcher matcher = TOKEN_PATTERN.matcher(sql.toUpperCase(Locale.ROOT));
        return matcher.results().map(match -> match.group()).toList();
    }

    private record ParsedSql(String sqlWithoutComments, String validationText) {
    }
}
