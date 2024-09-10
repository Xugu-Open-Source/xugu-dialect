package com.xugu.mapper.matrix;

import com.xugu.dialect.XuguDialect;
import com.xugu.utils.Utils;
import org.hibernate.NullPrecedence;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.TempTableDdlTransactionHandling;
import org.hibernate.dialect.pagination.LimitHandler;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.hibernate.engine.spi.RowSelection;
import org.hibernate.hql.spi.id.MultiTableBulkIdStrategy;
import org.hibernate.hql.spi.id.local.AfterUseAction;
import org.hibernate.hql.spi.id.local.LocalTemporaryTableBulkIdStrategy;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author jowee
 * @version 1.0
 * @date 2024
 * @description sql 发送到数据库执行测试
 **/

public class XuguDialectTestSQL {

    // 数据库连接信息
    private static final String URL = "jdbc:xugu://localhost:5138/SYSTEM";
    private static final String USER = "SYSDBA";
    private static final String PASSWORD = "SYSDBA";

    private static Connection connection;
    private XuguDialect dialect = new XuguDialect();


    @BeforeEach
    public void setUp() throws SQLException {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
        // 初始化数据库表和数据
        try (PreparedStatement stmt = connection.prepareStatement("DROP TABLE IF EXISTS test_table")) {
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE test_table (id INT PRIMARY KEY, name VARCHAR(255))")) {
            stmt.executeUpdate();
        }
    }


    // todo
    @Test
    public void testRenderOrderByElement() throws SQLException {
        // 测试 NULLS FIRST
        String orderBySql1 = "SELECT * FROM test_table ORDER BY " + dialect.renderOrderByElement("name", "id", "ASC", NullPrecedence.FIRST);
        try (PreparedStatement stmt = connection.prepareStatement(orderBySql1)) {
            ResultSet rs = stmt.executeQuery();
            List<String> result = new ArrayList<>();
            while (rs.next()) {
                result.add(rs.getString("name"));
            }
            // 验证结果集是否符合预期
            assertOrder(result, true);
        }

        // 测试 NULLS LAST
        String orderBySql2 = "SELECT * FROM test_table ORDER BY " + dialect.renderOrderByElement("name", "id", "DESC", NullPrecedence.LAST);
        try (PreparedStatement stmt = connection.prepareStatement(orderBySql2)) {
            ResultSet rs = stmt.executeQuery();
            List<String> result = new ArrayList<>();
            while (rs.next()) {
                result.add(rs.getString("name"));
            }
            // 验证结果集是否符合预期
            assertOrder(result, false);
        }

        // 测试 NONE
        String orderBySql3 = "SELECT * FROM test_table ORDER BY " + dialect.renderOrderByElement("name", "id", "ASC", NullPrecedence.NONE);
        try (PreparedStatement stmt = connection.prepareStatement(orderBySql3)) {
            ResultSet rs = stmt.executeQuery();
            List<String> result = new ArrayList<>();
            while (rs.next()) {
                result.add(rs.getString("name"));
            }
            // 验证结果集是否符合预期
            assertOrder(result, null);
        }
    }

    private void assertOrder(List<String> result, Boolean nullsFirst) {
        for (int i = 0; i < result.size() - 1; i++) {
            String current = result.get(i);
            String next = result.get(i + 1);
            if (current == null && next != null && nullsFirst != null && !nullsFirst) {
                throw new AssertionError("Nulls should be last but found null before non-null");
            }
            if (current != null && next == null && nullsFirst != null && nullsFirst) {
                throw new AssertionError("Nulls should be first but found non-null before null");
            }
            if (current != null && next != null && current.compareTo(next) > 0) {
                throw new AssertionError("Order is incorrect");
            }
        }
    }



    @Test
    public void testGetAddColumnString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("ALTER TABLE test_table " + dialect.getAddColumnString() + " age INT")) {
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connection.
                prepareStatement("SELECT COUNT(*) FROM SYSDBA.all_columns WHERE col_name = 'AGE'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next() && rs.getInt(1) > 0);
        }
    }

    // todo    // todo 于5.0.12.Final 升级为 5.1.0.Fianl 升级后注释

/*    @Test
    public void testSupportsIdentityColumns() {
        assertTrue(dialect.supportsIdentityColumns());
    }

    @Test
    public void testGetIdentitySelectString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("INSERT INTO test_table (id, name) VALUES (1, 'test')")) {
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connection.prepareStatement(dialect.getIdentitySelectString())) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertNotNull(rs.getInt(1));
        }
    }

    @Test
    public void testGetIdentityColumnString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE identity_test (id INT " + dialect.getIdentityColumnString() + ", name VARCHAR(255))")) {
            stmt.executeUpdate();
        }*/
    @Test
    public void testSupportsIdentityColumns() {
        assertTrue(dialect.getIdentityColumnSupport().supportsIdentityColumns());
    }

    @Test
    public void testGetIdentitySelectString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("INSERT INTO test_table (id, name) VALUES (1, 'test')")) {
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connection.prepareStatement(dialect.getIdentityColumnSupport().getIdentitySelectString("","",1))) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertNotNull(rs.getInt(1));
        }
    }

    @Test
    public void testGetIdentityColumnString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE identity_test (id INT " + dialect.getIdentityColumnSupport().getIdentityColumnString(1) + ", name VARCHAR(255))")) {
            stmt.executeUpdate();
        }
//        try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM SYSDBA.all_columns WHERE table_name = 'identity_test' AND extra = 'auto_increment'")) {
//            ResultSet rs = stmt.executeQuery();
//            assertTrue(rs.next() && rs.getInt(1) > 0);
//        }
    }

    @Test
    public void testGetAddForeignKeyConstraintString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE ref_table (id INT PRIMARY KEY, name VARCHAR(255))")) {
            stmt.executeUpdate();
        }
        String[] foreignKey = {"id"};
        String[] primaryKey = {"id"};
        String sql = "ALTER TABLE test_table " + dialect.getAddForeignKeyConstraintString("fk_name", foreignKey, "ref_table", primaryKey, true);
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
        /*try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_name = 'fk_name'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next() && rs.getInt(1) > 0);
        }*/
    }

    @Test
    public void testSupportsLimit() {
        assertTrue(dialect.supportsLimit());
    }

    @Test
    public void testGetLimitString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("INSERT INTO test_table (id, name) VALUES (1, 'test1'), (2, 'test2'), (3, 'test3')")) {
            stmt.executeUpdate();
        }
        String sql = "SELECT * FROM test_table ";
        String limitedSql = dialect.getLimitString(sql, true);
        String sql2 = sql + "limit 0,2";
        try (PreparedStatement stmt = connection.prepareStatement(sql2)) {
            ResultSet rs = stmt.executeQuery();
            int count = 0;
            while (rs.next()) {
                count++;
            }
            assertEquals(2, count);
        }
    }

    @Test
    public void testGetDropForeignKeyString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("ALTER TABLE test_table ADD CONSTRAINT fk_name FOREIGN KEY (id) REFERENCES ref_table(id)")) {
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connection.prepareStatement("ALTER TABLE test_table " + dialect.getDropForeignKeyString() + "fk_name")) {
            stmt.executeUpdate();
        }
     /*   try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_name = 'fk_name'")) {
            ResultSet rs = stmt.executeQuery();
            assertFalse(rs.next() && rs.getInt(1) > 0);
        }*/
    }

    @Test
    public void testGetTableComment() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("CREATE TABLE comment_test (id INT) " + dialect.getTableComment("test_comment"))) {
            stmt.executeUpdate();
        }
      /*  try (PreparedStatement stmt = connection.prepareStatement("SELECT table_comment FROM information_schema.tables WHERE table_name = 'comment_test'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertEquals("test_comment", rs.getString(1));
        }*/
    }

    @Test
    public void testGetColumnComment() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement("ALTER TABLE test_table ADD COLUMN comment_col INT " + dialect.getColumnComment("test_comment"))) {
            stmt.executeUpdate();
        }
     /*   try (PreparedStatement stmt = connection.prepareStatement("SELECT column_comment FROM information_schema.columns WHERE table_name = 'test_table' AND column_name = 'comment_col'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertEquals("test_comment", rs.getString(1));
        }*/
    }

    // 5.0.0.Beta2中淘汰
  /*  @Test
    public void testGetCreateTemporaryTableString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(dialect.getCreateTemporaryTableString() + " temp_table (id INT)")) {
            stmt.executeUpdate();
        }
       *//* try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'temp_table'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next() && rs.getInt(1) > 0);
        }*//*
    }

    @Test
    public void testGetDropTemporaryTableString() throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(dialect.getCreateTemporaryTableString() + " temp_table (id INT)")) {
            stmt.executeUpdate();
        }
        try (PreparedStatement stmt = connection.prepareStatement(dialect.getDropTemporaryTableString() + " temp_table")) {
            stmt.executeUpdate();
        }
       *//* try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'temp_table'")) {
            ResultSet rs = stmt.executeQuery();
            assertFalse(rs.next() && rs.getInt(1) > 0);
        }*//*
    }*/

    @Test
    public void testGetCastTypeName() throws SQLException {
        String sql = "SELECT CAST(1 AS " + dialect.getCastTypeName(java.sql.Types.BOOLEAN) + ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    //
    @Test
    public void testCreate() throws Exception{
        String sql = "SELECT * FROM example_table1 WHERE IS_ACTIVE ='1'";
        PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            int id = resultSet.getInt("id");
            Boolean is_active = resultSet.getBoolean("is_active");
            System.out.print("id = " + id);
            System.out.println("is_active = " + is_active);
        }

    }
    private Utils utils = new Utils();
    @Test
    public void testCreate1() throws Exception{
        //获取session
        Session session = utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //获取SessionFactory
        SessionFactory sessionFactory = utils.getSessionFactory();
        //从sessionFactory中获取connection
        Connection connection = sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class).getConnection();
        Statement statement = null;
        ResultSet rs = null;
        try{
            //设置事务自动提交
            connection.setAutoCommit(true);
            statement = connection.createStatement();
            //sql语句
            String sql = "SELECT * FROM example_table1 WHERE IS_ACTIVE ='1'";
            ResultSet resultSet = statement.executeQuery(sql);
            //boolean result = statement.execute(sql);
            while (resultSet.next()){
                int id = resultSet.getInt("id");
                Boolean is_active = resultSet.getBoolean("is_active");
                System.out.print("id = " + id);
                System.out.println("is_active = " + is_active);
            }
            //Assert.assertEquals(false,result);
        }catch (SQLException e){
            System.out.println(e.getMessage());
            transaction.rollback();
        }finally {
            if(statement!=null){
                statement.close();
            }
        }
    }



    @Test
    public void testGetCurrentTimestampSelectString() throws SQLException {
        String sql = dialect.getCurrentTimestampSelectString();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertNotNull(rs.getTimestamp(1));
        }
    }

    @Test
    public void testGetForUpdateString() throws SQLException {
        String sql = "SELECT * FROM test_table WHERE id = 1 " + dialect.getForUpdateString();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeQuery(); // 确保不会抛出异常
        }
    }

    @Test
    public void testGetWriteLockString() throws SQLException {
        String sql = "SELECT * FROM test_table WHERE id = 1 " + dialect.getWriteLockString(10);
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeQuery(); // 确保不会抛出异常
        }
    }

    @Test
    public void testGetReadLockString() throws SQLException {
        String sql = "SELECT * FROM test_table WHERE id = 1 " + dialect.getReadLockString(10);
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeQuery(); // 确保不会抛出异常
        }
    }

    @Test
    public void testGetNotExpression() throws SQLException {
        String sql = "SELECT " + dialect.getNotExpression("1 = 1") + " AS result";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next());
            assertFalse(rs.getBoolean(1));
        }
    }


    @Test
    public void testProcessSqlWithOffset() throws SQLException {
        RowSelection selection = new RowSelection();
        selection.setFirstRow(10); // 设置偏移量
        selection.setMaxRows(20); // 设置最大行数

        LimitHandler limitHandler = dialect.getLimitHandler();
        String sql = "SELECT * FROM IDTY";
        String processedSql = limitHandler.processSql(sql, selection);

        // 验证生成的 SQL 语句
        assertEquals("SELECT * FROM IDTY limit ?, ?", processedSql);

        try (PreparedStatement stmt = connection.prepareStatement(processedSql)) {
            stmt.setInt(1, selection.getFirstRow());
            stmt.setInt(2, selection.getMaxRows());
            ResultSet rs = stmt.executeQuery();
            // 验证结果集
            int rowCount = 0;
            while (rs.next()) {
                rowCount++;
                // 验证每一行的内容
                // 例如，假设表中有一个名为 "id" 的列
                int id = rs.getInt("id");
                // 根据实际需求添加更多的验证逻辑
                assertTrue(id > 0);
            }
            // 验证返回的行数
            assertEquals(20, rowCount);
        }
    }

    @Test
    public void testProcessSqlWithoutOffset() throws SQLException {
        RowSelection selection = new RowSelection();
        selection.setMaxRows(20); // 设置最大行数

        LimitHandler limitHandler = dialect.getLimitHandler();
        String sql = "SELECT * FROM IDTY";
        String processedSql = limitHandler.processSql(sql, selection);

        // 验证生成的 SQL 语句
        assertEquals("SELECT * FROM IDTY limit ?", processedSql);

        try (PreparedStatement stmt = connection.prepareStatement(processedSql)) {
            stmt.setInt(1, selection.getMaxRows());
            ResultSet rs = stmt.executeQuery();
            // 验证结果集
            int rowCount = 0;
            while (rs.next()) {
                rowCount++;
                // 验证每一行的内容
                // 例如，假设表中有一个名为 "id" 的列
                int id = rs.getInt("id");
                // 根据实际需求添加更多的验证逻辑
                assertTrue(id > 0);
            }
            // 验证返回的行数
            assertEquals(20, rowCount);
        }
    }


    @Test
    public void testDefaultMultiTableBulkIdStrategy() throws Exception{
        LocalTemporaryTableBulkIdStrategy localStrategy = (LocalTemporaryTableBulkIdStrategy)dialect.getDefaultMultiTableBulkIdStrategy();
        try (PreparedStatement stmt = connection.prepareStatement(localStrategy.getIdTableSupport().getCreateIdTableCommand() + " temp_table (id INT)")) {
            stmt.executeUpdate();
        }

        try (PreparedStatement stmt = connection.prepareStatement(localStrategy.getIdTableSupport().getDropIdTableCommand() + " temp_table")) {
            stmt.executeUpdate();
        }

    }
    // 参照Or 10 语法
/*

    @Test
    public void testGetCreateCatalogCommand() throws Exception{
        String sql1 = String.join(" ", dialect.getCreateCatalogCommand("myDatabase"));
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql1)){
            preparedStatement.executeUpdate();
        }

        try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM  ALL_DATABASES WHERE  db_name  = 'myDatabase'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next() && rs.getInt(1) > 0);
        }
        assertEquals("create database myDatabase",sql1);
    }

    @Test
    public void getDropCatalogCommand() throws Exception{
        String sql1 = String.join(" ", dialect.getDropCatalogCommand("myDatabase"));
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql1)){
            preparedStatement.executeUpdate();
        }
        try (PreparedStatement stmt = connection.prepareStatement("SELECT COUNT(*) FROM  ALL_DATABASES WHERE  db_name  = 'myDatabase'")) {
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next() && rs.getInt(1) == 0);
        }
        assertEquals("drop database myDatabase",sql1);
    }*/



    //@Test
    @AfterAll
    public static void delTestTable() throws Exception{
        Thread.sleep(200);
        String delSql = "DROP TABLE SYSDBA.COMMENT_TEST;\n" +
                "DROP TABLE  SYSDBA.IDENTITY_TEST;\n" +
                "DROP TABLE SYSDBA.REF_TABLE;\n" +
                "DROP TABLE  SYSDBA.TEST_TABLE;";
        try(PreparedStatement preparedStatement = connection.prepareStatement(delSql);){
            int i = preparedStatement.executeUpdate();
        }
    }





}