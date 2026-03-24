/*
 * Hibernate, Relational Persistence for Idiomatic Java
 *
 * License: GNU Lesser General Public License (LGPL), version 2.1 or later
 * See the lgpl.txt file in the root directory or http://www.gnu.org/licenses/lgpl-2.1.html
 */
package com.xugu.dialect.pagination;

import org.hibernate.dialect.Dialect;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.query.IllegalQueryOperationException;
import org.hibernate.query.sqm.ComparisonOperator;
import org.hibernate.sql.ast.Clause;
import org.hibernate.sql.ast.spi.AbstractSqlAstTranslator;
import org.hibernate.sql.ast.tree.Statement;
import org.hibernate.sql.ast.tree.expression.CastTarget;
import org.hibernate.sql.ast.tree.expression.Expression;
import org.hibernate.sql.ast.tree.expression.Literal;
import org.hibernate.sql.ast.tree.expression.Summarization;
import org.hibernate.sql.ast.tree.from.NamedTableReference;
import org.hibernate.sql.ast.tree.from.ValuesTableReference;
import org.hibernate.sql.ast.tree.insert.ConflictClause;
import org.hibernate.sql.ast.tree.insert.InsertSelectStatement;
import org.hibernate.sql.ast.tree.predicate.BooleanExpressionPredicate;
import org.hibernate.sql.ast.tree.select.QueryGroup;
import org.hibernate.sql.ast.tree.select.QueryPart;
import org.hibernate.sql.ast.tree.select.QuerySpec;
import org.hibernate.sql.exec.internal.JdbcOperationQueryInsertImpl;
import org.hibernate.sql.exec.spi.JdbcOperation;
import org.hibernate.sql.exec.spi.JdbcOperationQueryInsert;

import java.util.Locale;

public class XuguSqlAstTranslator<T extends JdbcOperation> extends AbstractSqlAstTranslator<T> {

    public XuguSqlAstTranslator(SessionFactoryImplementor sessionFactory, Statement statement) {
        super(sessionFactory, statement);
    }

    @Override
    protected void renderExpressionAsClauseItem(Expression expression) {
        expression.accept(this);
    }

    @Override
    public void visitBooleanExpressionPredicate(BooleanExpressionPredicate booleanExpressionPredicate) {
        final boolean isNegated = booleanExpressionPredicate.isNegated();
        if (isNegated) {
            appendSql("not(");
        }
        booleanExpressionPredicate.getExpression().accept(this);
        if (isNegated) {
            appendSql(CLOSE_PARENTHESIS);
        }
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
    public void visitValuesTableReference(ValuesTableReference tableReference) {
        emulateValuesTableReferenceColumnAliasing(tableReference);
    }

    @Override
    public void visitOffsetFetchClause(QueryPart queryPart) {
        if (!isRowNumberingCurrentQueryPart()) {
            renderCombinedLimitClause(queryPart);
        }
    }

    @Override
    protected void renderComparison(Expression lhs, ComparisonOperator operator, Expression rhs) {
        renderComparisonDistinctOperator(lhs, operator, rhs);
    }

    @Override
    protected void renderPartitionItem(Expression expression) {
        if (expression instanceof Literal) {
            appendSql("'0'");
        } else if (expression instanceof Summarization) {
            Summarization summarization = (Summarization) expression;
            renderCommaSeparated(summarization.getGroupings());
            appendSql(" with ");
            appendSql(summarization.getKind().sqlText());
        } else {
            expression.accept(this);
        }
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
    protected boolean supportsRowValueConstructorSyntaxInQuantifiedPredicates() {
        return false;
    }

    @Override
    protected boolean supportsWithClause() {
        return true;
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
    protected boolean supportsSimpleQueryGrouping() {
        return true;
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
    protected JdbcOperationQueryInsert translateInsert(InsertSelectStatement sqlAst) {
        visitInsertStatement(sqlAst);
        return new JdbcOperationQueryInsertImpl(
                getSql(),
                getParameterBinders(),
                getAffectedTableNames(),
                getUniqueConstraintNameThatMayFail(sqlAst)
        );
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
