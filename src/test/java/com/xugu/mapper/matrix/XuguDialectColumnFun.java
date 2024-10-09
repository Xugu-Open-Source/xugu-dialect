package com.xugu.mapper.matrix;

import com.xugu.dialect.XuguDialect;
import org.hibernate.dialect.function.SQLFunction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Types;
import java.util.Map;

/**
 * @author jowee
 * @version 1.0
 * @date 2024
 * @description 关于数据类型和函数是否被加载测试
 **/

public class XuguDialectColumnFun {

    private static XuguDialect dialect;

    @BeforeAll
    public static void setUp() {
        dialect = new XuguDialect();
    }

    @Test
    public void testRegisteredColumnTypes() {
        assertEquals("bit", dialect.getTypeName(Types.BIT));
        assertEquals("bigint", dialect.getTypeName(Types.BIGINT));
        assertEquals("smallint", dialect.getTypeName(Types.SMALLINT));
        assertEquals("tinyint", dialect.getTypeName(Types.TINYINT));
        assertEquals("integer", dialect.getTypeName(Types.INTEGER));
        assertEquals("char(1)", dialect.getTypeName(Types.CHAR));
        assertEquals("float", dialect.getTypeName(Types.FLOAT));
        assertEquals("double precision", dialect.getTypeName(Types.DOUBLE));
        assertEquals("boolean", dialect.getTypeName(Types.BOOLEAN));
        assertEquals("date", dialect.getTypeName(Types.DATE));
        assertEquals("time", dialect.getTypeName(Types.TIME));
        assertEquals("datetime", dialect.getTypeName(Types.TIMESTAMP));
        assertEquals("blob", dialect.getTypeName(Types.BLOB));
       // assertEquals("mediumblob", dialect.getTypeName(Types.BLOB, 16777215L));
       // assertEquals("blob", dialect.getTypeName(Types.BLOB, 65535L));
       // assertEquals("tinyblob", dialect.getTypeName(Types.BLOB, 255L));
        assertEquals("binary($l)", dialect.getTypeName(Types.BINARY));
        assertEquals("blob", dialect.getTypeName(Types.LONGVARBINARY));
        //assertEquals("mediumblob", dialect.getTypeName(Types.LONGVARBINARY, 16777215L));
        assertEquals("decimal($p,$s)", dialect.getTypeName(Types.NUMERIC));
        assertEquals("blob", dialect.getTypeName(Types.LONGVARBINARY));
        assertEquals("clob", dialect.getTypeName(Types.CLOB));
        assertEquals("clob", dialect.getTypeName(Types.VARCHAR));
       // assertEquals("varchar($l)", dialect.getTypeName(Types.VARCHAR, 255L));
        assertEquals("clob", dialect.getTypeName(Types.LONGVARCHAR));
    }

    @Test
    public void testRegisteredFunctions() {
        Map<String, SQLFunction> functions = dialect.getFunctions();
        assertTrue(functions.containsKey("to_base64"));
        assertTrue(functions.containsKey("from_base64"));
        assertTrue(functions.containsKey("regexp_replace"));
        assertTrue(functions.containsKey("regexp_instr"));
        assertTrue(functions.containsKey("regexp_substr"));
        assertNotNull(functions);
        assertTrue(functions.containsKey("ascii"));
        assertTrue(functions.containsKey("bin"));
        assertTrue(functions.containsKey("char_length"));
        assertTrue(functions.containsKey("character_length"));
        assertTrue(functions.containsKey("lcase"));
        assertTrue(functions.containsKey("lower"));
        assertTrue(functions.containsKey("ltrim"));
        assertTrue(functions.containsKey("ord"));
        assertTrue(functions.containsKey("quote"));
        assertTrue(functions.containsKey("reverse"));
        assertTrue(functions.containsKey("rtrim"));
        assertTrue(functions.containsKey("soundex"));
        assertTrue(functions.containsKey("space"));
        assertTrue(functions.containsKey("ucase"));
        assertTrue(functions.containsKey("upper"));
        assertTrue(functions.containsKey("unhex"));
        assertTrue(functions.containsKey("abs"));
        assertTrue(functions.containsKey("sign"));
        assertTrue(functions.containsKey("acos"));
        assertTrue(functions.containsKey("asin"));
        assertTrue(functions.containsKey("atan"));
        assertTrue(functions.containsKey("cos"));
        assertTrue(functions.containsKey("cot"));
        assertTrue(functions.containsKey("crc32"));
        assertTrue(functions.containsKey("exp"));
        assertTrue(functions.containsKey("ln"));
        assertTrue(functions.containsKey("log"));
        assertTrue(functions.containsKey("log2"));
        assertTrue(functions.containsKey("log10"));
        assertTrue(functions.containsKey("pi"));
        assertTrue(functions.containsKey("rand"));
        assertTrue(functions.containsKey("sin"));
        assertTrue(functions.containsKey("sqrt"));
        assertTrue(functions.containsKey("stddev"));
        assertTrue(functions.containsKey("tan"));
        assertTrue(functions.containsKey("radians"));
        assertTrue(functions.containsKey("degrees"));
        assertTrue(functions.containsKey("ceiling"));
        assertTrue(functions.containsKey("ceil"));
        assertTrue(functions.containsKey("floor"));
        assertTrue(functions.containsKey("round"));
        assertTrue(functions.containsKey("datediff"));
        assertTrue(functions.containsKey("timediff"));
        assertTrue(functions.containsKey("date_format"));
        assertTrue(functions.containsKey("curdate"));
        assertTrue(functions.containsKey("curtime"));
        assertTrue(functions.containsKey("current_date"));
        assertTrue(functions.containsKey("current_time"));
        assertTrue(functions.containsKey("current_timestamp"));
        assertTrue(functions.containsKey("date"));
        assertTrue(functions.containsKey("day"));
        assertTrue(functions.containsKey("dayofmonth"));
        assertTrue(functions.containsKey("dayname"));
        assertTrue(functions.containsKey("dayofweek"));
        assertTrue(functions.containsKey("dayofyear"));
        assertTrue(functions.containsKey("from_days"));
        assertTrue(functions.containsKey("from_unixtime"));
        assertTrue(functions.containsKey("hour"));
        assertTrue(functions.containsKey("last_day"));
        assertTrue(functions.containsKey("localtime"));
        assertTrue(functions.containsKey("localtimestamp"));
        assertTrue(functions.containsKey("microseconds"));
        assertTrue(functions.containsKey("minute"));
        assertTrue(functions.containsKey("month"));
        assertTrue(functions.containsKey("monthname"));
        assertTrue(functions.containsKey("now"));
        assertTrue(functions.containsKey("quarter"));
        assertTrue(functions.containsKey("second"));
        assertTrue(functions.containsKey("sec_to_time"));
        assertTrue(functions.containsKey("sysdate"));
        assertTrue(functions.containsKey("time"));
        assertTrue(functions.containsKey("timestamp"));
        assertTrue(functions.containsKey("time_to_sec"));
        assertTrue(functions.containsKey("to_days"));
        assertTrue(functions.containsKey("unix_timestamp"));
        assertTrue(functions.containsKey("utc_date"));
        assertTrue(functions.containsKey("utc_time"));
        assertTrue(functions.containsKey("utc_timestamp"));
        assertTrue(functions.containsKey("week"));
        assertTrue(functions.containsKey("weekday"));
        assertTrue(functions.containsKey("weekofyear"));
        assertTrue(functions.containsKey("year"));
        assertTrue(functions.containsKey("yearweek"));
        assertTrue(functions.containsKey("hex"));
        assertTrue(functions.containsKey("oct"));
        assertTrue(functions.containsKey("octet_length"));
        assertTrue(functions.containsKey("bit_length"));
        assertTrue(functions.containsKey("bit_count"));
        assertTrue(functions.containsKey("encrypt"));
        assertTrue(functions.containsKey("md5"));
        assertTrue(functions.containsKey("sha1"));
        assertTrue(functions.containsKey("sha"));
        assertTrue(functions.containsKey("concat"));
    }

    @Test
    public void testDefaultProperties() {
        assertEquals("2", dialect.getDefaultProperties().getProperty("hibernate.max_fetch_depth"));
        assertEquals("15", dialect.getDefaultProperties().getProperty("hibernate.jdbc.batch_size"));
    }
}