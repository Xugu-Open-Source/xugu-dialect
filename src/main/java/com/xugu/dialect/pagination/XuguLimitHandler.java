package com.xugu.dialect.pagination;

import org.hibernate.dialect.pagination.LimitLimitHandler;
import org.hibernate.query.spi.Limit;
import org.hibernate.query.spi.QueryOptions;
import org.hibernate.sql.ast.spi.ParameterMarkerStrategy;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class XuguLimitHandler extends LimitLimitHandler {

    public static final XuguLimitHandler INSTANCE = new XuguLimitHandler();

    @Override
    public String processSql(String sql, Limit limit) {
        return processSqlWithLiteralLimit(sql, limit);
    }

    @Override
    public String processSql(String sql, int jdbcParameterCount, ParameterMarkerStrategy parameterMarkerStrategy, QueryOptions queryOptions) {
        return processSqlWithLiteralLimit(sql, queryOptions.getLimit());
    }

    @Override
    protected String insert(String limitClause, String sql) {
        return insertAtEnd(limitClause, sql);
    }

    @Override
    public int bindLimitParametersAtEndOfQuery(Limit limit, PreparedStatement statement, int index) throws SQLException {
        return 0;
    }

    private String processSqlWithLiteralLimit(String sql, Limit limit) {
        if (!hasMaxRows(limit)) {
            if (hasFirstRow(limit)) {
                return insert(" limit " + getFirstRow(limit) + "," + Integer.MAX_VALUE, sql);
            }
            return sql;
        }

        final String limitClause;
        if (hasFirstRow(limit)) {
            limitClause = " limit " + getFirstRow(limit) + "," + getMaxOrLimit(limit);
        } else {
            limitClause = " limit " + getMaxOrLimit(limit);
        }
        return insert(limitClause, sql);
    }
}
