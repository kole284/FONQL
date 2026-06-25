package com.fonql.backend.query;

import com.fonql.backend.api.QueryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.Reader;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class QueryService {
    private final DataSource dataSource;
    private final SqlValidator sqlValidator;
    private final int timeoutSeconds;
    private final int maxRows;

    public QueryService(
            DataSource dataSource,
            SqlValidator sqlValidator,
            @Value("${fonql.query.timeout-seconds:10}") int timeoutSeconds,
            @Value("${fonql.query.max-rows:500}") int maxRows
    ) {
        this.dataSource = dataSource;
        this.sqlValidator = sqlValidator;
        this.timeoutSeconds = timeoutSeconds;
        this.maxRows = maxRows;
    }

    public QueryResponse execute(String sql) {
        String normalizedSql = sqlValidator.validateAndNormalize(sql);

        try (Connection connection = dataSource.getConnection()) {
            setReadOnly(connection);

            try (Statement statement = connection.createStatement()) {
                statement.setQueryTimeout(timeoutSeconds);
                statement.setMaxRows(maxRows + 1);

                try (ResultSet resultSet = statement.executeQuery(normalizedSql)) {
                    ResultSetMetaData metaData = resultSet.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    List<String> columns = new ArrayList<>(columnCount);
                    for (int i = 1; i <= columnCount; i++) {
                        String label = metaData.getColumnLabel(i);
                        columns.add(label == null || label.isBlank() ? metaData.getColumnName(i) : label);
                    }

                    List<List<String>> rows = new ArrayList<>();
                    boolean truncated = false;
                    while (resultSet.next()) {
                        if (rows.size() >= maxRows) {
                            truncated = true;
                            break;
                        }

                        List<String> row = new ArrayList<>(columnCount);
                        for (int i = 1; i <= columnCount; i++) {
                            row.add(toJsonValue(resultSet.getObject(i)));
                        }
                        rows.add(row);
                    }

                    return new QueryResponse(columns, rows, rows.size(), truncated);
                }
            }
        } catch (SQLTimeoutException e) {
            throw new OracleQueryException("Upit je prekoračio vremensko ograničenje od " + timeoutSeconds + " sekundi.", e);
        } catch (SQLException e) {
            throw new OracleQueryException(safeSqlMessage(e), e);
        }
    }

    private void setReadOnly(Connection connection) {
        try {
            connection.setReadOnly(true);
        } catch (SQLException ignored) {
            // Some drivers/databases do not support changing read-only state.
        }
    }

    private String toJsonValue(Object value) throws SQLException {
        if (value == null) {
            return null;
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        if (value instanceof Date date) {
            return date.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        }
        if (value instanceof Time time) {
            return time.toLocalTime().format(DateTimeFormatter.ISO_LOCAL_TIME);
        }
        if (value instanceof Clob clob) {
            return readClob(clob);
        }
        return value.toString();
    }

    private String readClob(Clob clob) throws SQLException {
        try (Reader reader = clob.getCharacterStream()) {
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[2048];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                builder.append(buffer, 0, read);
                if (builder.length() > 10_000) {
                    return builder.substring(0, 10_000);
                }
            }
            return builder.toString();
        } catch (Exception e) {
            throw new SQLException("CLOB vrednost nije mogla da se pročita.", e);
        }
    }

    private String safeSqlMessage(SQLException e) {
        String message = e.getMessage();
        if (message == null || message.isBlank()) {
            return "Oracle je prijavio grešku pri izvršavanju upita.";
        }
        return message.lines().findFirst().orElse(message);
    }
}
