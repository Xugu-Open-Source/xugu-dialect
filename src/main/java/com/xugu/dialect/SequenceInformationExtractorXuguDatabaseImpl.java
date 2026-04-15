package com.xugu.dialect;

import org.hibernate.tool.schema.extract.internal.SequenceInformationExtractorLegacyImpl;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SequenceInformationExtractorXuguDatabaseImpl extends SequenceInformationExtractorLegacyImpl {

    public static final SequenceInformationExtractorXuguDatabaseImpl INSTANCE =
            new SequenceInformationExtractorXuguDatabaseImpl();

    @Override
    protected String sequenceCatalogColumn() {
        return null;
    }

    @Override
    protected String sequenceSchemaColumn() {
        return null;
    }

    @Override
    protected String sequenceStartValueColumn() {
        return null;
    }

    @Override
    protected String sequenceMinValueColumn() {
        return "MIN_VAL";
    }

    @Override
    protected String sequenceMaxValueColumn() {
        return "MAX_VAL";
    }

    @Override
    protected String sequenceIncrementColumn() {
        return "STEP_VAL";
    }

    @Override
    protected Number resultSetMinValue(ResultSet resultSet) throws SQLException {
        return asBigDecimal(resultSet, sequenceMinValueColumn());
    }

    @Override
    protected Number resultSetMaxValue(ResultSet resultSet) throws SQLException {
        return asBigDecimal(resultSet, sequenceMaxValueColumn());
    }

    @Override
    protected Number resultSetIncrementValue(ResultSet resultSet) throws SQLException {
        return asBigDecimal(resultSet, sequenceIncrementColumn());
    }

    private static BigDecimal asBigDecimal(ResultSet resultSet, String columnName) throws SQLException {
        final BigDecimal value = resultSet.getBigDecimal(columnName);
        return value == null ? BigDecimal.ZERO : value;
    }
}
