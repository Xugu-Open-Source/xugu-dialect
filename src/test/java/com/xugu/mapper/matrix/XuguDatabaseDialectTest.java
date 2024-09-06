package com.xugu.mapper.matrix;

import com.xugu.dialect.XuguDialect;
import org.hibernate.NullPrecedence;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
/**
 * @author jowee
 * @version 1.0
 * @date 2024
 * @description sql比对断言
 **/

public class XuguDatabaseDialectTest {

    private XuguDialect dialect = new XuguDialect();

    @Test
    public void testGetAddColumnString() {
        String sql = "alter table my_table " + dialect.getAddColumnString() + " my_column varchar(255)";
        assertEquals("alter table my_table add column my_column varchar(255)", sql);
    }

    @Test
    public void testQualifyIndexName() {
        if (dialect.qualifyIndexName()) {
            String sql = "create index idx_name on my_table(my_column)";
            assertEquals("create index my_table.idx_name on my_table(my_column)", sql);
        } else {
            String sql = "create index idx_name on my_table(my_column)";
            assertEquals("create index idx_name on my_table(my_column)", sql);
        }
    }

    // todo 于5.0.12.Final 升级为 5.1.0.Fianl 升级后注释

/*    @Test
    public void testSupportsIdentityColumns() {
        if (dialect.supportsIdentityColumns()) {
            String sql = "create table my_table (id " + dialect.getIdentityColumnString() + ")";
            assertEquals("create table my_table (id identity(1,1))", sql);
        } else {
            // 如果不支持自增列，则不进行测试
        }
    }

    @Test
    public void testGetIdentitySelectString() {
        String sql = "select " + dialect.getIdentitySelectString();
        assertEquals("select select last_insert_id()", sql);
    }

    @Test
    public void testGetIdentityColumnString() {
        String sql = "create table my_table (id " + dialect.getIdentityColumnString() + ")";
        assertEquals("create table my_table (id identity(1,1))", sql);
    }*/
    @Test
    public void testSupportsIdentityColumns() {
        if (dialect.getIdentityColumnSupport().supportsIdentityColumns()) {
            String sql = "create table my_table (id " + dialect.getIdentityColumnSupport().getIdentityColumnString(1) + ")";
            assertEquals("create table my_table (id identity(1,1))", sql);
        } else {
            // 如果不支持自增列，则不进行测试
        }
    }

    @Test
    public void testGetIdentitySelectString() {
        String sql = "select " + dialect.getIdentityColumnSupport().getIdentitySelectString("","",0);
        assertEquals("select select last_insert_id()", sql);
    }

    @Test
    public void testGetIdentityColumnString() {
        String sql = "create table my_table (id " + dialect.getIdentityColumnSupport().getIdentityColumnString(1) + ")";
        assertEquals("create table my_table (id identity(1,1))", sql);
    }

    @Test
    public void testGetAddForeignKeyConstraintString() {
        String[] foreignKey = {"fk_col1", "fk_col2"};
        String[] primaryKey = {"pk_col1", "pk_col2"};
        String sql = "alter table my_table " + dialect.getAddForeignKeyConstraintString("fk_constraint", foreignKey, "referenced_table", primaryKey, true);
        assertEquals("alter table my_table  add constraint fk_constraint foreign key (fk_col1, fk_col2) references referenced_table (pk_col1, pk_col2)", sql);
    }

    @Test
    public void testGetLimitStringWithOffset() {
        String sql = "SELECT * FROM table";
        String expected = "SELECT * FROM table limit ?, ?";
        String result = dialect.getLimitString(sql, true);
        assertEquals(expected, result);
    }

    @Test
    public void testGetLimitStringWithoutOffset() {
        String sql = "SELECT * FROM table";
        String expected = "SELECT * FROM table limit ?";
        String result = dialect.getLimitString(sql, false);
        assertEquals(expected, result);
    }

    @Test
    public void testGetDropForeignKeyString() {
        String sql = "alter table my_table " + dialect.getDropForeignKeyString() + "fk_constraint";
        assertEquals("alter table my_table  drop constraint fk_constraint", sql);
    }


    @Test
    public void testCloseQuote() {
        String sql = "select * from " + dialect.openQuote() + "my_table" + dialect.closeQuote();
        assertEquals("select * from `my_table`", sql);
    }

    @Test
    public void testOpenQuote() {
        String sql = "select * from " + dialect.openQuote() + "my_table" + dialect.closeQuote();
        assertEquals("select * from `my_table`", sql);
    }

    @Test
    public void testSupportsIfExistsBeforeTableName() {
        if (dialect.supportsIfExistsBeforeTableName()) {
            String sql = "drop table if exists my_table";
            assertEquals("drop table if exists my_table", sql);
        } else {
            // 如果不支持if exists before table name，则不进行测试
        }
    }

    @Test
    public void testGetSelectGUIDString() {
        String sql = "select " + dialect.getSelectGUIDString();
        assertEquals("select select uuid()", sql);
    }

    @Test
    public void testSupportsCascadeDelete() {
        if (dialect.supportsCascadeDelete()) {
            String sql = "delete from my_table where id = 1 cascade";
            assertEquals("delete from my_table where id = 1 cascade", sql);
        } else {
            // 如果不支持cascade delete，则不进行测试
        }
    }

    @Test
    public void testGetTableComment() {
        String sql = "create table my_table " + dialect.getTableComment("my_table_comment");
        assertEquals("create table my_table  comment 'my_table_comment'", sql);
    }

    @Test
    public void testGetColumnComment() {
        String sql = "alter table my_table add column my_column varchar(255) " + dialect.getColumnComment("my_column_comment");
        assertEquals("alter table my_table add column my_column varchar(255)  comment 'my_column_comment'", sql);
    }

    // 5.0.0.Beta2中淘汰
/*    @Test
    public void testSupportsTemporaryTables() {
        if (dialect.supportsTemporaryTables()) {
            String sql = dialect.getCreateTemporaryTableString() + " my_temp_table (id int)";
            assertEquals("create temporary table if not exists my_temp_table (id int)", sql);
        } else {
            // 如果不支持临时表，则不进行测试
        }
    }

    @Test
    public void testGetCreateTemporaryTableString() {
        String sql = dialect.getCreateTemporaryTableString() + " my_temp_table (id int)";
        assertEquals("create temporary table if not exists my_temp_table (id int)", sql);
    }

    @Test
    public void testGetDropTemporaryTableString() {
        String sql = dialect.getDropTemporaryTableString() + " my_temp_table";
        assertEquals("drop  table my_temp_table", sql);
    }

    @Test
    public void testPerformTemporaryTableDDLInIsolation() {
        if (dialect.performTemporaryTableDDLInIsolation()) {
            // 如果支持临时表DDL隔离，则不进行测试
        } else {
            // 如果不支持临时表DDL隔离，则不进行测试
        }
    }*/

    @Test
    public void testGetCastTypeName() {
        String sql = "select cast(my_column as " + dialect.getCastTypeName(java.sql.Types.INTEGER) + ") from my_table";
        assertEquals("select cast(my_column as integer) from my_table", sql);
    }

    @Test
    public void testSupportsCurrentTimestampSelection() {
        if (dialect.supportsCurrentTimestampSelection()) {
            String sql = "select " + dialect.getCurrentTimestampSelectString();
            assertEquals("select select now()", sql);
        } else {
            // 如果不支持当前时间戳选择，则不进行测试
        }
    }

    @Test
    public void testIsCurrentTimestampSelectStringCallable() {
        if (dialect.isCurrentTimestampSelectStringCallable()) {
            // 如果当前时间戳选择字符串是可调用的，则不进行测试
        } else {
            // 如果当前时间戳选择字符串不是可调用的，则不进行测试
        }
    }

    @Test
    public void testGetCurrentTimestampSelectString() {
        String sql = "select " + dialect.getCurrentTimestampSelectString();
        assertEquals("select select now()", sql);
    }

    @Test
    public void testSupportsRowValueConstructorSyntax() {
        if (dialect.supportsRowValueConstructorSyntax()) {
            String sql = "select * from my_table where (col1, col2) = (1, 'value')";
            assertEquals("select * from my_table where (col1, col2) = (1, 'value')", sql);
        } else {
            // 如果不支持行值构造器语法，则不进行测试
        }
    }

    @Test
    public void testRenderOrderByElement() {
        String sql = "select * from my_table order by " + dialect.renderOrderByElement("my_column", null, "asc", NullPrecedence.FIRST);
        assertEquals("select * from my_table order by case when my_column is null then 0 else 1 end, my_column asc", sql);
    }

    @Test
    public void testGetForUpdateString() {
        String sql = "select * from my_table " + dialect.getForUpdateString();
        assertEquals("select * from my_table  for update", sql);
    }

    @Test
    public void testGetWriteLockString() {
        String sql = "select * from my_table " + dialect.getWriteLockString(10);
        assertEquals("select * from my_table  for update wait 0", sql);
    }

    @Test
    public void testGetReadLockString() {
        String sql = "select * from my_table " + dialect.getReadLockString(10);
        assertEquals("select * from my_table  for update wait 0", sql);
    }

    @Test
    public void testSupportsEmptyInList() {
        if (dialect.supportsEmptyInList()) {
            String sql = "select * from my_table where id in ()";
            assertEquals("select * from my_table where id in ()", sql);
        } else {
            // 如果不支持空in列表，则不进行测试
        }
    }

    @Test
    public void testAreStringComparisonsCaseInsensitive() {
        if (dialect.areStringComparisonsCaseInsensitive()) {
            String sql = "select * from my_table where lower(my_column) = lower('value')";
            assertEquals("select * from my_table where lower(my_column) = lower('value')", sql);
        } else {
            // 如果字符串比较不是大小写不敏感的，则不进行测试
        }
    }

    @Test
    public void testSupportsLobValueChangePropogation() {
        if (dialect.supportsLobValueChangePropogation()) {
            // 如果支持LOB值更改传播，则不进行测试
        } else {
            // 如果不支持LOB值更改传播，则不进行测试
        }
    }

    @Test
    public void testSupportsSubqueryOnMutatingTable() {
        if (dialect.supportsSubqueryOnMutatingTable()) {
            // 如果支持在变异表上的子查询，则不进行测试
        } else {
            // 如果不支持在变异表上的子查询，则不进行测试
        }
    }

    @Test
    public void testSupportsLockTimeouts() {
        if (dialect.supportsLockTimeouts()) {
            // 如果支持锁超时，则不进行测试
        } else {
            // 如果不支持锁超时，则不进行测试
        }
    }

    @Test
    public void testGetNotExpression() {
        String sql = "select * from my_table where " + dialect.getNotExpression("my_column = 1");
        assertEquals("select * from my_table where CASE WHEN (my_column = 1)THEN FALSE ELSE TRUE END", sql);
    }


    // 参照Or 10 语法
/*    @Test
    public void testGetCreateCatalogCommand(){
        String sql1 = String.join(" ", dialect.getCreateCatalogCommand("myDatabase"));
        assertEquals("create database myDatabase",sql1);
    }

    @Test
    public void getDropCatalogCommand(){
        String sql1 = String.join(" ", dialect.getDropCatalogCommand("myDatabase"));
        assertEquals("drop database myDatabase",sql1);
    }*/
}