package com.xugu.dialect.pagination;

import com.xugu.dialect.pagination.identity.XuguIdentityColumnSupport;
import com.xugu.dialect.pagination.pagination.XuguLimitHandler;
import com.xugu.dialect.pagination.sequence.XuguSequenceSupport;
import jakarta.persistence.TemporalType;
import org.hibernate.LockOptions;
import org.hibernate.PessimisticLockException;
import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.TypeContributions;
import org.hibernate.dialect.*;
import org.hibernate.dialect.function.CommonFunctionFactory;
import org.hibernate.dialect.identity.IdentityColumnSupport;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.dialect.sequence.SequenceSupport;
import org.hibernate.dialect.temptable.TemporaryTable;
import org.hibernate.dialect.temptable.TemporaryTableKind;
import org.hibernate.engine.jdbc.env.spi.IdentifierCaseStrategy;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelper;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelperBuilder;
import org.hibernate.engine.jdbc.env.spi.NameQualifierSupport;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.exception.LockAcquisitionException;
import org.hibernate.exception.spi.SQLExceptionConversionDelegate;
import org.hibernate.exception.spi.ViolatedConstraintNameExtractor;
import org.hibernate.metamodel.mapping.EntityMappingType;
import org.hibernate.metamodel.spi.RuntimeModelCreationContext;
import org.hibernate.query.sqm.function.SqmFunctionRegistry;
import org.hibernate.query.sqm.mutation.internal.temptable.AfterUseAction;
import org.hibernate.query.sqm.mutation.internal.temptable.BeforeUseAction;
import org.hibernate.query.sqm.mutation.internal.temptable.LocalTemporaryTableInsertStrategy;
import org.hibernate.query.sqm.mutation.internal.temptable.LocalTemporaryTableMutationStrategy;
import org.hibernate.query.sqm.mutation.spi.SqmMultiTableInsertStrategy;
import org.hibernate.query.sqm.mutation.spi.SqmMultiTableMutationStrategy;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.sql.ast.SqlAstTranslator;
import org.hibernate.sql.ast.SqlAstTranslatorFactory;
import org.hibernate.sql.ast.spi.SqlAppender;
import org.hibernate.sql.ast.spi.StandardSqlAstTranslatorFactory;
import org.hibernate.sql.ast.tree.Statement;
import org.hibernate.sql.exec.spi.JdbcOperation;
import org.hibernate.tool.schema.extract.spi.SequenceInformationExtractor;
import org.hibernate.type.BasicTypeRegistry;
import org.hibernate.type.SqlTypes;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.descriptor.jdbc.*;
import org.hibernate.type.descriptor.jdbc.spi.JdbcTypeRegistry;
import org.hibernate.type.descriptor.sql.internal.DdlTypeImpl;
import org.hibernate.type.descriptor.sql.spi.DdlTypeRegistry;

import java.sql.*;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.hibernate.type.SqlTypes.*;
import static org.hibernate.type.descriptor.DateTimeUtils.*;

public class XuguDialect extends Dialect {

    @Override
    protected String columnType(int sqlTypeCode) {
        switch (sqlTypeCode) {
            case VARBINARY:
                return "binary";
            case NCHAR:
                return "CHAR($l)";
            case NVARCHAR:
            case NCLOB:
                return "clob";
            default:
                return super.columnType(sqlTypeCode);
        }
    }

    @Override
    protected void registerColumnTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.registerColumnTypes(typeContributions, serviceRegistry);
        final DdlTypeRegistry ddlTypeRegistry = typeContributions.getTypeConfiguration().getDdlTypeRegistry();
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(BIT, "BINARY", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(REAL, "FLOAT", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(DECIMAL, "NUMERIC($p,$s)", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(CHAR, "CHAR($l)", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(VARCHAR, "VARCHAR($l)", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(LONGVARCHAR, "VARCHAR", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(VARBINARY, "BINARY", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(LONGVARBINARY, "BLOB", this));
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(CLOB, "clob", this));
    }

    @Override
    public void initializeFunctionRegistry(FunctionContributions functionContributions) {
        super.initializeFunctionRegistry(functionContributions);
        CommonFunctionFactory functionFactory = new CommonFunctionFactory(functionContributions);
        functionFactory.radians();
        functionFactory.degrees();
        functionFactory.cot();
        functionFactory.log();
        functionFactory.log2();
        functionFactory.log10();
        functionFactory.pi();
        functionFactory.trim2();
        functionFactory.reverse();
        functionFactory.space();
        functionFactory.repeat();
        functionFactory.pad_space();
        functionFactory.md5();
        functionFactory.yearMonthDay();
        functionFactory.hourMinuteSecond();
        functionFactory.dayofweekmonthyear();
        functionFactory.weekQuarter();
        functionFactory.daynameMonthname();
        functionFactory.lastDay();
        functionFactory.date();
        functionFactory.timestamp();
        functionFactory.utcDateTimeTimestamp();
        functionFactory.rand();
        functionFactory.bitLength();
        functionFactory.ascii();
        functionFactory.chr_char();
        functionFactory.instr();
        functionFactory.substr();
        functionFactory.position();
        functionFactory.nowCurdateCurtime();
        functionFactory.trunc_truncate();
        functionFactory.insert();
        functionFactory.bitandorxornot_operator();
        functionFactory.bitAndOr();
        functionFactory.stddev();
        functionFactory.stddevPopSamp();
        functionFactory.variance();
        functionFactory.varPopSamp();
        functionFactory.datediff();
        functionFactory.adddateSubdateAddtimeSubtime();
        functionFactory.format_dateFormat();
        functionFactory.makedateMaketime();
        functionFactory.localtimeLocaltimestamp();

        BasicTypeRegistry basicTypeRegistry = functionContributions.getTypeConfiguration().getBasicTypeRegistry();
        SqmFunctionRegistry functionRegistry = functionContributions.getFunctionRegistry();
        functionRegistry.noArgsBuilder("localtime")
                .setInvariantType(basicTypeRegistry.resolve(StandardBasicTypes.TIMESTAMP))
                .setUseParenthesesWhenNoArgs(false)
                .register();
        functionFactory.listagg_groupConcat();
    }

    @Override
    public void contributeTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.contributeTypes(typeContributions, serviceRegistry);
        final JdbcTypeRegistry jdbcTypeRegistry = typeContributions.getTypeConfiguration().getJdbcTypeRegistry();
        if (useInputStreamToInsertBlob()) {
            jdbcTypeRegistry.addDescriptor(Types.CLOB, ClobJdbcType.STREAM_BINDING);
        }
        if (getTimeZoneSupport() == TimeZoneSupport.NATIVE) {
            jdbcTypeRegistry.addDescriptor(TimestampUtcAsOffsetDateTimeJdbcType.INSTANCE);
            jdbcTypeRegistry.addDescriptor(TimeUtcAsOffsetTimeJdbcType.INSTANCE);
        } else {
            jdbcTypeRegistry.addDescriptor(TimestampUtcAsJdbcTimestampJdbcType.INSTANCE);
            jdbcTypeRegistry.addDescriptor(TimeUtcAsJdbcTimeJdbcType.INSTANCE);
        }
        if (supportsMaterializedLobAccess()) {
            jdbcTypeRegistry.addDescriptor(SqlTypes.MATERIALIZED_BLOB, BlobJdbcType.MATERIALIZED);
            jdbcTypeRegistry.addDescriptor(SqlTypes.MATERIALIZED_CLOB, ClobJdbcType.MATERIALIZED);
            jdbcTypeRegistry.addDescriptor(SqlTypes.MATERIALIZED_NCLOB, NClobJdbcType.MATERIALIZED);
        }
    }

    @Override
    public void appendDateTimeLiteral(SqlAppender appender, TemporalAccessor temporalAccessor, TemporalType precision, TimeZone jdbcTimeZone) {
        switch (precision) {
            case DATE:
                appender.appendSql("date '");
                appendAsDate(appender, temporalAccessor);
                appender.appendSql('\'');
                break;
            case TIME:
                appender.appendSql("time '");
                appendAsLocalTime(appender, temporalAccessor);
                appender.appendSql('\'');
                break;
            case TIMESTAMP:
                if (temporalAccessor instanceof ZonedDateTime) {
                    temporalAccessor = ((ZonedDateTime) temporalAccessor).toOffsetDateTime();
                }
                appender.appendSql("timestamp '");
                appendAsTimestampWithMicros(appender, temporalAccessor, supportsTemporalLiteralOffset(), jdbcTimeZone, false);
                appender.appendSql('\'');
                break;
            default:
                throw new IllegalArgumentException();
        }
    }

    @Override
    public void appendDateTimeLiteral(SqlAppender appender, Date date, TemporalType precision, TimeZone jdbcTimeZone) {
        switch (precision) {
            case DATE:
                appender.appendSql("date '");
                appendAsDate(appender, date);
                appender.appendSql('\'');
                break;
            case TIME:
                appender.appendSql("time '");
                appendAsLocalTime(appender, date);
                appender.appendSql('\'');
                break;
            case TIMESTAMP:
                appender.appendSql("timestamp '");
                appendAsTimestampWithMicros(appender, date, jdbcTimeZone);
                appender.appendSql('\'');
                break;
            default:
                throw new IllegalArgumentException();
        }
    }

    @Override
    public void appendDateTimeLiteral(SqlAppender appender, Calendar calendar, TemporalType precision, TimeZone jdbcTimeZone) {
        switch (precision) {
            case DATE:
                appender.appendSql("date '");
                appendAsDate(appender, calendar);
                appender.appendSql('\'');
                break;
            case TIME:
                appender.appendSql("time '");
                appendAsLocalTime(appender, calendar);
                appender.appendSql('\'');
                break;
            case TIMESTAMP:
                appender.appendSql("timestamp '");
                appendAsTimestampWithMillis(appender, calendar, jdbcTimeZone);
                appender.appendSql('\'');
                break;
            default:
                throw new IllegalArgumentException();
        }
    }

    @Override
    public SqlAstTranslatorFactory getSqlAstTranslatorFactory() {
        return new StandardSqlAstTranslatorFactory() {
            @Override
            protected <T extends JdbcOperation> SqlAstTranslator<T> buildTranslator(SessionFactoryImplementor sessionFactory, Statement statement) {
                return new XuguSqlAstTranslator<>(sessionFactory, statement);
            }
        };
    }

    @Override
    public SelectItemReferenceStrategy getGroupBySelectItemReferenceStrategy() {
        return SelectItemReferenceStrategy.ALIAS;
    }

    @Override
    public SequenceSupport getSequenceSupport() {
        return XuguSequenceSupport.INSTANCE;
    }

    @Override
    public ViolatedConstraintNameExtractor getViolatedConstraintNameExtractor() {
        return super.getViolatedConstraintNameExtractor();
    }

    @Override
    public boolean qualifyIndexName() {
        return false;
    }

    @Override
    public String getAddForeignKeyConstraintString(String constraintName, String[] foreignKey, String referencedTable, String[] primaryKey, boolean referencesPrimaryKey) {
        final String cols = String.join(", ", foreignKey);
        final String referencedCols = String.join(", ", primaryKey);
        return String.format(" add constraint %s foreign key (%s) references %s (%s)", constraintName, cols, referencedTable, referencedCols);
    }

    @Override
    public String getDropForeignKeyString() {
        return " drop constraint ";
    }

    @Override
    public String getDropUniqueKeyString() {
        return "drop constraint";
    }

    @Override
    public String getAlterColumnTypeString(String columnName, String columnType, String columnDefinition) {
        return "alter column " + columnName + " " + columnType;
    }

    @Override
    public boolean supportsAlterColumnType() {
        return true;
    }

    @Override
    public LimitHandler getLimitHandler() {
        return XuguLimitHandler.INSTANCE;
    }

    @Override
    public char closeQuote() {
        return '`';
    }

    @Override
    public char openQuote() {
        return '`';
    }

    @Override
    public boolean canCreateCatalog() {
        return true;
    }

    @Override
    public String[] getCreateCatalogCommand(String catalogName) {
        return new String[]{"create database " + catalogName};
    }

    @Override
    public String[] getDropCatalogCommand(String catalogName) {
        return new String[]{"drop database " + catalogName};
    }

    @Override
    public boolean supportsIfExistsBeforeTableName() {
        return true;
    }

    @Override
    public String getSelectGUIDString() {
        return "select uuid()";
    }

    @Override
    public boolean supportsCommentOn() {
        return true;
    }

    @Override
    public String getTableComment(String comment) {
        return " comment '" + comment + "'";
    }

    @Override
    public String getColumnComment(String comment) {
        return " comment '" + comment + "'";
    }

    @Override
    public NullOrdering getNullOrdering() {
        return NullOrdering.GREATEST;
    }

    @Override
    public SqmMultiTableMutationStrategy getFallbackSqmMutationStrategy(EntityMappingType rootEntityDescriptor, RuntimeModelCreationContext runtimeModelCreationContext) {
        return new LocalTemporaryTableMutationStrategy(
                TemporaryTable.createIdTable(rootEntityDescriptor, basename -> TemporaryTable.ID_TABLE_PREFIX + basename, this, runtimeModelCreationContext),
                runtimeModelCreationContext.getSessionFactory()
        );
    }

    @Override
    public SqmMultiTableInsertStrategy getFallbackSqmInsertStrategy(EntityMappingType rootEntityDescriptor, RuntimeModelCreationContext runtimeModelCreationContext) {
        return new LocalTemporaryTableInsertStrategy(
                TemporaryTable.createEntityTable(rootEntityDescriptor, name -> TemporaryTable.ENTITY_TABLE_PREFIX + name, this, runtimeModelCreationContext),
                runtimeModelCreationContext.getSessionFactory()
        );
    }

    @Override
    public TemporaryTableKind getSupportedTemporaryTableKind() {
        return TemporaryTableKind.LOCAL;
    }

    @Override
    public String getTemporaryTableCreateCommand() {
        return "create temporary table if not exists";
    }

    @Override
    public String getTemporaryTableDropCommand() {
        return "drop  table";
    }

    public AfterUseAction getTemporaryTableAfterUseAction() {
        return AfterUseAction.CLEAN;
    }

    public BeforeUseAction getTemporaryTableBeforeUseAction() {
        return BeforeUseAction.CREATE;
    }

    @Override
    public String getQuerySequencesString() {
        return "SELECT * FROM all_sequences sq, all_schemas sh WHERE sq.schema_id = sh.schema_id AND sh.schema_name IN (SELECT  current_schema)";
    }

    public SequenceInformationExtractor getSequenceInformationExtractor() {
        return SequenceInformationExtractorXuguDatabaseImpl.INSTANCE;
    }

    @Override
    public boolean supportsIsTrue() {
        return true;
    }

    @Override
    public boolean supportsCurrentTimestampSelection() {
        return true;
    }

    @Override
    public boolean isCurrentTimestampSelectStringCallable() {
        return false;
    }

    @Override
    public String getCurrentTimestampSelectString() {
        return "select now()";
    }

    @Override
    public int registerResultSetOutParameter(CallableStatement statement, int col) throws SQLException {
        statement.registerOutParameter(col, Types.OTHER);
        return col;
    }

    @Override
    public ResultSet getResultSet(CallableStatement ps) throws SQLException {
        boolean isResultSet = ps.execute();
        while (!isResultSet && ps.getUpdateCount() != -1) {
            isResultSet = ps.getMoreResults();
        }
        return ps.getResultSet();
    }

    @Override
    public boolean supportsLockTimeouts() {
        return false;
    }

    @Override
    public SQLExceptionConversionDelegate buildSQLExceptionConversionDelegate() {
        return (sqlException, message, sql) -> {
            switch (sqlException.getErrorCode()) {
                case 14001:
                    return new PessimisticLockException(message, sqlException, sql);
                case 14011:
                case 14012:
                case 14014:
                case 14015:
                case 14016:
                case 14017:
                case 14018:
                    return new LockAcquisitionException(message, sqlException, sql);
                default:
                    return null;
            }
        };
    }

    @Override
    public NameQualifierSupport getNameQualifierSupport() {
        return NameQualifierSupport.SCHEMA;
    }

    @Override
    public IdentifierHelper buildIdentifierHelper(IdentifierHelperBuilder builder, DatabaseMetaData dbMetaData) throws SQLException {
        if (dbMetaData == null) {
            builder.setUnquotedCaseStrategy(IdentifierCaseStrategy.MIXED);
            builder.setQuotedCaseStrategy(IdentifierCaseStrategy.MIXED);
        }
        return super.buildIdentifierHelper(builder, dbMetaData);
    }

    @Override
    public IdentityColumnSupport getIdentityColumnSupport() {
        return XuguIdentityColumnSupport.INSTANCE;
    }

    @Override
    public boolean hasSelfReferentialForeignKeyBug() {
        return true;
    }

    @Override
    public boolean dropConstraints() {
        return false;
    }

    @Override
    public void appendLiteral(SqlAppender appender, String literal) {
        appender.appendSql('\'');
        for (int i = 0; i < literal.length(); i++) {
            final char c = literal.charAt(i);
            switch (c) {
                case '\'':
                    appender.appendSql('\'');
                    break;
                case '\\':
                    appender.appendSql('\\');
                    break;
                default:
                    break;
            }
            appender.appendSql(c);
        }
        appender.appendSql('\'');
    }

    @Override
    public void appendDatetimeFormat(SqlAppender appender, String format) {
        appender.appendSql(XuguDialect.datetimeFormat(format, true, true).result());
    }

    public static Replacer datetimeFormat(String format, boolean useFm, boolean resetFm) {
        String fm = useFm ? "fm" : "";
        String fmReset = resetFm ? fm : "";
        return new Replacer(format, "'", "\"")
                .replace("GG", "AD").replace("G", "AD")
                .replace("yyyy", "YYYY").replace("yyy", fm + "YYYY" + fmReset).replace("yy", "YY").replace("y", fm + "YYYY" + fmReset)
                .replace("MMMM", fm + "Month" + fmReset).replace("MMM", "Mon").replace("MM", "MM").replace("M", fm + "MM" + fmReset)
                .replace("ww", "IW").replace("w", fm + "IW" + fmReset)
                .replace("YYYY", "IYYY").replace("YYY", fm + "IYYY" + fmReset).replace("YY", "IY").replace("Y", fm + "IYYY" + fmReset)
                .replace("W", "W")
                .replace("EEEE", fm + "Day" + fmReset).replace("EEE", "Dy").replace("ee", "D").replace("e", fm + "D" + fmReset)
                .replace("dd", "DD").replace("d", fm + "DD" + fmReset)
                .replace("DDD", "DDD").replace("DD", fm + "DDD" + fmReset).replace("D", fm + "DDD" + fmReset)
                .replace("a", "AM")
                .replace("hh", "HH12").replace("HH", "HH24").replace("h", fm + "HH12" + fmReset).replace("H", fm + "HH24" + fmReset)
                .replace("mm", "MI").replace("m", fm + "MI" + fmReset)
                .replace("ss", "SS").replace("s", fm + "SS" + fmReset)
                .replace("SSSSSS", "FF6").replace("SSSSS", "FF5").replace("SSSS", "FF4").replace("SSS", "FF3").replace("SS", "FF2").replace("S", "FF1")
                .replace("zzz", "TZR").replace("zz", "TZR").replace("z", "TZR")
                .replace("ZZZ", "TZHTZM").replace("ZZ", "TZHTZM").replace("Z", "TZHTZM")
                .replace("xxx", "TZH:TZM").replace("xx", "TZHTZM").replace("x", "TZH");
    }

    private String withTimeout(String lockString, int timeout) {
        switch (timeout) {
            case LockOptions.NO_WAIT:
                return supportsNoWait() ? lockString + " nowait" : lockString;
            case LockOptions.SKIP_LOCKED:
                return supportsSkipLocked() ? lockString + " skip locked" : lockString;
            case LockOptions.WAIT_FOREVER:
                return lockString;
            default:
                return supportsWait() ? lockString + " wait " + getTimeoutInSeconds(timeout) : lockString;
        }
    }

    @Override
    public String getWriteLockString(int timeout) {
        return withTimeout(getForUpdateString(), timeout);
    }

    @Override
    public String getWriteLockString(String aliases, int timeout) {
        return withTimeout(getForUpdateString(aliases), timeout);
    }

    @Override
    public String getReadLockString(int timeout) {
        return withTimeout(supportsForShare() ? " for share" : " lock in share mode", timeout);
    }

    @Override
    public String getReadLockString(String aliases, int timeout) {
        if (supportsAliasLocks() && supportsForShare()) {
            return withTimeout(" for share of " + aliases, timeout);
        }
        return getReadLockString(timeout);
    }

    @Override
    public String getForUpdateString() {
        return " for update";
    }

    @Override
    public String getForUpdateSkipLockedString() {
        return supportsSkipLocked() ? " for update skip locked" : getForUpdateString();
    }

    @Override
    public String getForUpdateSkipLockedString(String aliases) {
        return supportsSkipLocked() && supportsAliasLocks()
                ? getForUpdateString(aliases) + " skip locked"
                : getForUpdateSkipLockedString();
    }

    @Override
    public String getForUpdateNowaitString() {
        return supportsNoWait() ? " for update nowait" : getForUpdateString();
    }

    @Override
    public String getForUpdateNowaitString(String aliases) {
        return supportsNoWait() && supportsAliasLocks()
                ? getForUpdateString(aliases) + " nowait"
                : getForUpdateNowaitString();
    }

    @Override
    public String getForUpdateString(String aliases) {
        return supportsAliasLocks() ? " for update of " + aliases : getForUpdateString();
    }

    @Override
    public boolean supportsOffsetInSubquery() {
        return true;
    }

    @Override
    public boolean supportsWindowFunctions() {
        return true;
    }

    @Override
    public boolean supportsLateral() {
        return true;
    }

    @Override
    public boolean supportsRecursiveCTE() {
        return false;
    }

    @Override
    public boolean supportsSkipLocked() {
        return true;
    }

    @Override
    public boolean supportsNoWait() {
        return true;
    }

    @Override
    public boolean supportsWait() {
        return false;
    }

    @Override
    public RowLockStrategy getWriteRowLockStrategy() {
        return supportsAliasLocks() ? RowLockStrategy.TABLE : RowLockStrategy.NONE;
    }

    boolean supportsForShare() {
        return true;
    }

    boolean supportsAliasLocks() {
        return true;
    }

    @Override
    protected void registerDefaultKeywords() {
        super.registerDefaultKeywords();
        registerKeyword("key");
    }

    @Override
    public boolean supportsSubqueryOnMutatingTable() {
        return false;
    }

    @Override
    public boolean supportsUnionAll() {
        return true;
    }

    @Override
    public FunctionalDependencyAnalysisSupport getFunctionalDependencyAnalysisSupport() {
        return FunctionalDependencyAnalysisSupportImpl.NONE;
    }

    @Override
    public boolean canDisableConstraints() {
        return true;
    }

    @Override
    public String getDisableConstraintsStatement() {
        return null;
    }

    @Override
    public String getEnableConstraintsStatement() {
        return null;
    }

    @Override
    public String getDisableConstraintStatement(String tableName, String name) {
        return "alter table " + tableName + " disable constraint " + name;
    }

    @Override
    public String getEnableConstraintStatement(String tableName, String name) {
        return "alter table " + tableName + " enable constraint " + name;
    }

    @Override
    public DmlTargetColumnQualifierSupport getDmlTargetColumnQualifierSupport() {
        return DmlTargetColumnQualifierSupport.TABLE_ALIAS;
    }

    @Override
    public boolean supportsFromClauseInUpdate() {
        return true;
    }

    @Override
    public String getDual() {
        return "dual";
    }

    @Override
    public int getMaxAliasLength() {
        return 128;
    }

    @Override
    public int getMaxIdentifierLength() {
        return 128;
    }

    @Override
    public boolean supportsNullPrecedence() {
        return false;
    }

    @Override
    public boolean supportsLobValueChangePropagation() {
        return false;
    }

    @Override
    public boolean isJdbcLogWarningsEnabledByDefault() {
        return false;
    }

    @Override
    public boolean supportsBindingNullSqlTypeForSetNull() {
        return true;
    }
}
