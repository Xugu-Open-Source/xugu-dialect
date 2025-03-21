package com.xugu.dialect;


import com.xugu.dialect.identity.XuguIdentityColumnSupport;
import com.xugu.dialect.pagination.XuguLimitHandler;
import com.xugu.dialect.sequence.XuguSequenceSupport;
import com.xugu.dialect.unique.XuguUniqueDelegate;


import org.hibernate.LockOptions;
import org.hibernate.PessimisticLockException;

import org.hibernate.boot.model.TypeContributions;
import org.hibernate.dialect.*;

import java.sql.*;


import org.hibernate.dialect.function.CommonFunctionFactory;

import org.hibernate.dialect.identity.IdentityColumnSupport;

import org.hibernate.dialect.pagination.LimitHandler;


import org.hibernate.dialect.sequence.SequenceSupport;
import org.hibernate.dialect.temptable.TemporaryTable;
import org.hibernate.dialect.temptable.TemporaryTableKind;
import org.hibernate.dialect.unique.DefaultUniqueDelegate;

import org.hibernate.dialect.unique.UniqueDelegate;
import org.hibernate.engine.jdbc.env.spi.IdentifierCaseStrategy;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelper;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelperBuilder;
import org.hibernate.engine.jdbc.env.spi.NameQualifierSupport;

import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.exception.LockAcquisitionException;

import org.hibernate.exception.spi.SQLExceptionConversionDelegate;
import org.hibernate.exception.spi.TemplatedViolatedConstraintNameExtractor;
import org.hibernate.exception.spi.ViolatedConstraintNameExtractor;
import org.hibernate.internal.util.JdbcExceptionHelper;

import org.hibernate.metamodel.mapping.EntityMappingType;
import org.hibernate.metamodel.spi.RuntimeModelCreationContext;
import org.hibernate.query.spi.QueryEngine;
import org.hibernate.query.sqm.NullOrdering;
import org.hibernate.query.sqm.mutation.internal.temptable.*;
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
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.descriptor.sql.internal.DdlTypeImpl;
import org.hibernate.type.descriptor.sql.spi.DdlTypeRegistry;




import static org.hibernate.exception.spi.TemplatedViolatedConstraintNameExtractor.extractUsingTemplate;
import static org.hibernate.type.SqlTypes.*;
import static org.hibernate.type.SqlTypes.CLOB;

public class XuguDialect extends Dialect {

    private final DefaultUniqueDelegate uniqueDelegate  = new XuguUniqueDelegate( this );


    @Override
    protected String columnType(int sqlTypeCode) {
        switch ( sqlTypeCode ) {
            case VARBINARY:
                return "binary";
            case NCHAR:
                return "CHAR($l)";
            case NVARCHAR:
            case NCLOB:
                return "clob";
        }
        return super.columnType( sqlTypeCode );
    }


    @Override
    protected void registerColumnTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.registerColumnTypes( typeContributions, serviceRegistry );
        final DdlTypeRegistry ddlTypeRegistry = typeContributions.getTypeConfiguration().getDdlTypeRegistry();
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( BIT, "BINARY", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( REAL, "FLOAT", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( DECIMAL, "NUMERIC($p,$s)", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( DECIMAL, "NUMERIC($p,$s)", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( CHAR, "CHAR($l)", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( VARCHAR, "VARCHAR($l)", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( LONGVARCHAR, "VARCHAR", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( VARBINARY, "BINARY", this ) );
        ddlTypeRegistry.addDescriptor( new DdlTypeImpl( LONGVARBINARY, "BLOB", this ) );
        ddlTypeRegistry.addDescriptor(new DdlTypeImpl(CLOB,"clob",this));
    }

    @Override
    public void initializeFunctionRegistry(QueryEngine queryEngine) {
        super.initializeFunctionRegistry( queryEngine );

        CommonFunctionFactory functionFactory = new CommonFunctionFactory(queryEngine);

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
        //also natively supports ANSI-style substring()
        functionFactory.position();
        functionFactory.nowCurdateCurtime();
        functionFactory.truncate();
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

        BasicTypeRegistry basicTypeRegistry = queryEngine.getTypeConfiguration().getBasicTypeRegistry();

        queryEngine.getSqmFunctionRegistry().noArgsBuilder( "localtime" )
                .setInvariantType(basicTypeRegistry.resolve( StandardBasicTypes.TIMESTAMP ))
                .setUseParenthesesWhenNoArgs( false )
                .register();

        functionFactory.listagg_groupConcat();
    }


    @Override
    public void contributeTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.contributeTypes( typeContributions, serviceRegistry );
    }



    @Override
    public SqlAstTranslatorFactory getSqlAstTranslatorFactory() {
        return new StandardSqlAstTranslatorFactory() {
            @Override
            protected <T extends JdbcOperation> SqlAstTranslator<T> buildTranslator(
                    SessionFactoryImplementor sessionFactory, Statement statement) {
                return new XuguSqlAstTranslator<>( sessionFactory, statement );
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
    public String getAddForeignKeyConstraintString(
            String constraintName,
            String[] foreignKey,
            String referencedTable,
            String[] primaryKey,
            boolean referencesPrimaryKey) {
        final String cols = String.join( ", ", foreignKey );
        final String referencedCols = String.join( ", ", primaryKey );
        return String.format(
                " add constraint %s foreign key (%s) references %s (%s)",
                constraintName,
                cols,
                referencedTable,
                referencedCols
        );
    }

    @Override
    public String getDropForeignKeyString() {
        return " drop constraint ";
    }

    @Override
    public LimitHandler getLimitHandler() {
        return 	 XuguLimitHandler.INSTANCE;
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
        return new String[] { "create database " + catalogName };
    }

    @Override
    public String[] getDropCatalogCommand(String catalogName) {
        return new String[] { "drop database " + catalogName };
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
    public SqmMultiTableMutationStrategy getFallbackSqmMutationStrategy(
            EntityMappingType rootEntityDescriptor,
            RuntimeModelCreationContext runtimeModelCreationContext) {
        return new LocalTemporaryTableMutationStrategy(
                TemporaryTable.createIdTable(
                        rootEntityDescriptor,
                        basename -> TemporaryTable.ID_TABLE_PREFIX + basename,
                        this,
                        runtimeModelCreationContext
                ),
                runtimeModelCreationContext.getSessionFactory()
        );
    }


    @Override
    public SqmMultiTableInsertStrategy getFallbackSqmInsertStrategy(
            EntityMappingType rootEntityDescriptor,
            RuntimeModelCreationContext runtimeModelCreationContext) {
        return new LocalTemporaryTableInsertStrategy(
                TemporaryTable.createEntityTable(
                        rootEntityDescriptor,
                        name -> TemporaryTable.ENTITY_TABLE_PREFIX + name,
                        this,
                        runtimeModelCreationContext
                ),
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
        return AfterUseAction.DROP;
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
    public UniqueDelegate getUniqueDelegate() {
        return uniqueDelegate;
    }

    @Override
    public boolean supportsLockTimeouts() {
        // yes, we do handle "lock timeout" conditions in the exception conversion delegate,
        // but that's a hardcoded lock timeout period across the whole entire MySQL database.
        // MySQL does not support specifying lock timeouts as part of the SQL statement, which is really
        // what this meta method is asking.
        return false;
    }

    @Override
    public SQLExceptionConversionDelegate buildSQLExceptionConversionDelegate() {
        return (sqlException, message, sql) -> {
            switch ( sqlException.getErrorCode() ) {
                // from E14
                case 14001:
                    return new PessimisticLockException( message, sqlException, sql );
                case 14011:
                case 14012:
                case 14014:
                case 14015:
                case 14016:
                case 14017:
                case 14018:
                    return new LockAcquisitionException( message, sqlException, sql );
            }

            return null;
        };
    }

    @Override
    public NameQualifierSupport getNameQualifierSupport() {
        return NameQualifierSupport.SCHEMA;
    }

    @Override
    public IdentifierHelper buildIdentifierHelper(IdentifierHelperBuilder builder, DatabaseMetaData dbMetaData)
            throws SQLException {

        if ( dbMetaData == null ) {
            builder.setUnquotedCaseStrategy( IdentifierCaseStrategy.MIXED );
            builder.setQuotedCaseStrategy( IdentifierCaseStrategy.MIXED );
        }

        return super.buildIdentifierHelper( builder, dbMetaData );
    }

    @Override
    public IdentityColumnSupport getIdentityColumnSupport() {
        return new XuguIdentityColumnSupport();
    }

    public boolean hasSelfReferentialForeignKeyBug() {
        return true;
    }

    public boolean dropConstraints() {
        return false;
    }

    @Override
    public void appendLiteral(SqlAppender appender, String literal) {
        appender.appendSql( '\'' );
        for ( int i = 0; i < literal.length(); i++ ) {
            final char c = literal.charAt( i );
            switch ( c ) {
                case '\'':
                    appender.appendSql( '\'' );
                    break;
                case '\\':
                    appender.appendSql( '\\' );
                    break;
            }
            appender.appendSql( c );
        }
        appender.appendSql( '\'' );
    }

    @Override
    public void appendDatetimeFormat(SqlAppender appender, String format) {

        appender.appendSql( datetimeFormat( format, true, true ).result() );
    }

    public static Replacer datetimeFormat(String format, boolean useFm, boolean resetFm) {
        String fm = useFm ? "fm" : "";
        String fmReset = resetFm ? fm : "";
        return new Replacer( format, "'", "\"" )
                //era
                .replace("GG", "AD")
                .replace("G", "AD")

                //year
                .replace("yyyy", "YYYY")
                .replace("yyy", fm + "YYYY" + fmReset)
                .replace("yy", "YY")
                .replace("y", fm + "YYYY" + fmReset)

                //month of year
                .replace("MMMM", fm + "Month" + fmReset)
                .replace("MMM", "Mon")
                .replace("MM", "MM")
                .replace("M", fm + "MM" + fmReset)

                //week of year
                .replace("ww", "IW")
                .replace("w", fm + "IW" + fmReset)
                //year for week
                .replace("YYYY", "IYYY")
                .replace("YYY", fm + "IYYY" + fmReset)
                .replace("YY", "IY")
                .replace("Y", fm + "IYYY" + fmReset)

                //week of month
                .replace("W", "W")

                //day of week
                .replace("EEEE", fm + "Day" + fmReset)
                .replace("EEE", "Dy")
                .replace("ee", "D")
                .replace("e", fm + "D" + fmReset)

                //day of month
                .replace("dd", "DD")
                .replace("d", fm + "DD" + fmReset)

                //day of year
                .replace("DDD", "DDD")
                .replace("DD", fm + "DDD" + fmReset)
                .replace("D", fm + "DDD" + fmReset)

                //am pm
                .replace("a", "AM")

                //hour
                .replace("hh", "HH12")
                .replace("HH", "HH24")
                .replace("h", fm + "HH12" + fmReset)
                .replace("H", fm + "HH24" + fmReset)

                //minute
                .replace("mm", "MI")
                .replace("m", fm + "MI" + fmReset)

                //second
                .replace("ss", "SS")
                .replace("s", fm + "SS" + fmReset)

                //fractional seconds
                .replace("SSSSSS", "FF6")
                .replace("SSSSS", "FF5")
                .replace("SSSS", "FF4")
                .replace("SSS", "FF3")
                .replace("SS", "FF2")
                .replace("S", "FF1")

                //timezones
                .replace("zzz", "TZR")
                .replace("zz", "TZR")
                .replace("z", "TZR")
                .replace("ZZZ", "TZHTZM")
                .replace("ZZ", "TZHTZM")
                .replace("Z", "TZHTZM")
                .replace("xxx", "TZH:TZM")
                .replace("xx", "TZHTZM")
                .replace("x", "TZH"); //note special case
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
                return supportsWait() ? lockString + " wait " + timeout : lockString;
        }
    }

    @Override
    public String getWriteLockString(int timeout) {
        return withTimeout( getForUpdateString(), timeout );
    }

    @Override
    public String getWriteLockString(String aliases, int timeout) {
        return withTimeout( getForUpdateString(aliases), timeout );
    }

    @Override
    public String getReadLockString(int timeout) {
        return getWriteLockString( timeout );
    }

    @Override
    public String getReadLockString(String aliases, int timeout) {
        return getWriteLockString( aliases, timeout );
    }





    @Override
    public String getForUpdateString() {
        return " for update";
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
        return RowLockStrategy.COLUMN;
    }




    @Override
    public boolean supportsSubqueryOnMutatingTable() {
        return false;
    }


    @Override
    public boolean supportsUnionAll() {
        return true;
    }








}
