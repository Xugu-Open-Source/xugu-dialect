/*
 * Hibernate, Relational Persistence for Idiomatic Java
 *
 * License: GNU Lesser General Public License (LGPL), version 2.1 or later
 * See the lgpl.txt file in the root directory or http://www.gnu.org/licenses/lgpl-2.1.html
 */
package com.xugu.dialect;

import org.hibernate.LockMode;
import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.MySQLSqlAstTranslator;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.query.IllegalQueryOperationException;
import org.hibernate.query.sqm.*;
import org.hibernate.sql.ast.Clause;
import org.hibernate.sql.ast.spi.AbstractSqlAstTranslator;
import org.hibernate.sql.ast.tree.Statement;
import org.hibernate.sql.ast.tree.expression.*;
import org.hibernate.sql.ast.tree.from.NamedTableReference;
import org.hibernate.sql.ast.tree.from.ValuesTableReference;
import org.hibernate.sql.ast.tree.insert.ConflictClause;
import org.hibernate.sql.ast.tree.insert.InsertSelectStatement;
import org.hibernate.sql.ast.tree.predicate.BooleanExpressionPredicate;
import org.hibernate.sql.ast.tree.select.*;
import org.hibernate.sql.exec.internal.JdbcOperationQueryInsertImpl;
import org.hibernate.sql.exec.spi.JdbcOperation;
import org.hibernate.sql.exec.spi.JdbcOperationQueryInsert;

import java.util.Locale;

public class XuguSqlAstTranslator<T extends JdbcOperation> extends MySQLSqlAstTranslator<T> {

    private QueryPart deferredLimitQueryPart;

    public XuguSqlAstTranslator(SessionFactoryImplementor sessionFactory, Statement statement) {
        super(sessionFactory, statement);
    }

    protected boolean shouldEmulateFetchClause(QueryPart queryPart) {
        return useOffsetFetchClause(queryPart)
                && getQueryPartForRowNumbering() != queryPart
                && getDialect().supportsWindowFunctions()
                && !isRowsOnlyFetchClauseType(queryPart);
    }

    @Override
    public void visitQueryGroup(QueryGroup queryGroup) {
        if (shouldEmulateFetchClause(queryGroup)) {
            emulateFetchOffsetWithWindowFunctions(queryGroup, true);
        } else {
            super.visitQueryGroup(queryGroup);
        }
    }

    @Override
    public void visitQuerySpec(QuerySpec querySpec) {
        if (shouldEmulateFetchClause(querySpec)) {
            emulateFetchOffsetWithWindowFunctions(querySpec, true);
        } else {
            super.visitQuerySpec(querySpec);
        }
    }

    @Override
    public void visitOffsetFetchClause(QueryPart queryPart) {
        if (!isRowNumberingCurrentQueryPart()) {
            if (shouldDeferLimitClause(queryPart)) {
                deferredLimitQueryPart = queryPart;
            } else {
                renderCombinedLimitClause(queryPart);
            }
        }
    }

    @Override
    protected void visitForUpdateClause(QuerySpec querySpec) {
        super.visitForUpdateClause(querySpec);
        if (deferredLimitQueryPart == querySpec) {
            renderCombinedLimitClause(querySpec);
            deferredLimitQueryPart = null;
        }
    }

    private boolean shouldDeferLimitClause(QueryPart queryPart) {
        return queryPart instanceof QuerySpec
                && queryPart.isRoot()
                && getLockOptions() != null
                && LockMode.READ.lessThan(getLockOptions().getLockMode());
    }

    @Override
    public boolean supportsRowValueConstructorSyntaxInSet() {
        return true;
    }

    @Override
    public boolean supportsRowValueConstructorSyntaxInInList() {
        return false;
    }

    @Override
    protected boolean needsRecursiveKeywordInWithClause() {
        return false;
    }

    @Override
    protected boolean supportsIntersect() {
        return true;
    }

    @Override
    protected boolean supportsDistinctFromPredicate() {
        return false;
    }

    @Override
    public XuguDialect getDialect() {
        return (XuguDialect) super.getDialect();
    }

    @Deprecated(forRemoval = true)
    public static String getSqlType(CastTarget castTarget, Dialect dialect) {
        return getSqlType(castTarget, castTarget.getSqlType(), dialect);
    }

    public static String getSqlType(CastTarget castTarget, SessionFactoryImplementor factory) {
        final String sqlType = getCastTypeName(castTarget, factory.getTypeConfiguration());
        return getSqlType(castTarget, sqlType, factory.getJdbcServices().getDialect());
    }

    public static String getSqlType(CastTarget castTarget, String sqlType, Dialect dialect) {
        if (sqlType != null) {
            int parenthesesIndex = sqlType.indexOf('(');
            final String baseName = parenthesesIndex == -1 ? sqlType : sqlType.substring(0, parenthesesIndex);
            switch (baseName.toLowerCase(Locale.ROOT)) {
                case "nclob":
                    return "clob";
                case "long varbinary":
                case "varbinary":
                    return "binary";
                case "decimal":
                    return "numeric";
                default:
                    break;
            }
        }
        return sqlType;
    }

    @Override
    public void visitCastTarget(CastTarget castTarget) {
        String sqlType = getSqlType(castTarget, getSessionFactory());
        if (sqlType != null) {
            appendSql(sqlType);
        } else {
            super.visitCastTarget(castTarget);
        }
    }

    @Override
    protected void renderDmlTargetTableExpression(NamedTableReference tableReference) {
        super.renderDmlTargetTableExpression(tableReference);
        if (getClauseStack().getCurrent() != Clause.INSERT) {
            renderTableReferenceIdentificationVariable(tableReference);
        }
    }

    @Override
    protected boolean supportsJoinsInDelete() {
        return false;
    }

    @Override
    protected void visitConflictClause(ConflictClause conflictClause) {
        if (conflictClause != null) {
            if (conflictClause.isDoUpdate() && conflictClause.getConstraintName() != null) {
                throw new IllegalQueryOperationException("Insert conflict 'do update' clause with constraint name is not supported");
            }
        }
    }
}
