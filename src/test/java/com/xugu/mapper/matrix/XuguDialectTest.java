package com.xugu.mapper.matrix;

import com.xugu.dialect.XuguDialect;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

//@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class XuguDialectTest {


    /*@Test
    public void testEscapeLiteral() {
        // 创建 XuguDialect 的 Mock 对象
        XuguDialect dialect = mock(XuguDialect.class);

        // 定义 escapeLiteral 方法的行为
        when(dialect.escapeLiteral("O'Reilly")).thenReturn("O''Reilly");
        when(dialect.escapeLiteral("C:\\Program Files")).thenReturn("C:\\\\Program Files");
        when(dialect.escapeLiteral("O'Reilly\\Books")).thenReturn("O''Reilly\\\\Books");

        // 测试用例 1: 包含单引号的字符串
        String input1 = "O'Reilly";
        String expected1 = "O''Reilly";
        String result1 = dialect.escapeLiteral(input1);
        assertEquals(expected1, result1, "单引号未正确转义");

        // 测试用例 2: 包含反斜杠的字符串
        String input2 = "C:\\Program Files";
        String expected2 = "C:\\\\Program Files";
        String result2 = dialect.escapeLiteral(input2);
        assertEquals(expected2, result2, "反斜杠未正确转义");

        // 测试用例 3: 包含单引号和反斜杠的字符串
        String input3 = "O'Reilly\\Books";
        String expected3 = "O''Reilly\\\\Books";
        String result3 = dialect.escapeLiteral(input3);
        assertEquals(expected3, result3, "单引号和反斜杠未正确转义");
    }*/







   // @Test
    public void testEscapeLiteral1() throws Exception {
        // 创建 XuguDialect 实例
        XuguDialect dialect = new XuguDialect();

        // 获取 escapeLiteral 方法
        Method escapeLiteralMethod = XuguDialect.class.getDeclaredMethod("escapeLiteral", String.class);
        escapeLiteralMethod.setAccessible(true); // 设置为可访问

        // 测试用例 1: 包含单引号的字符串
        String input1 = "O'Reilly";
        String expected1 = "O''Reilly";
        String result1 = (String) escapeLiteralMethod.invoke(dialect, input1);
        assertEquals(expected1, result1, "单引号未正确转义");

        // 测试用例 2: 包含反斜杠的字符串
        String input2 = "C:\\Program Files";
        String expected2 = "C:\\\\Program Files";
        String result2 = (String) escapeLiteralMethod.invoke(dialect, input2);
        assertEquals(expected2, result2, "反斜杠未正确转义");

        // 测试用例 3: 包含单引号和反斜杠的字符串
        String input3 = "O'Reilly\\Books";
        String expected3 = "O''Reilly\\\\Books";
        String result3 = (String) escapeLiteralMethod.invoke(dialect, input3);
        assertEquals(expected3, result3, "单引号和反斜杠未正确转义");
    }



    public String inlineLiteral(String literal) {
        return String.format( "\'%s\'", escapeLiteral( literal ) );
    }
    protected String escapeLiteral(String literal) {
        return literal.replace("'", "''");
    }


    protected String escapeLiteral1(String literal) {
        return escapeLiteral( literal ).replace("\\", "\\\\");
    }


    //@Test
    public void runTest(){
        // 测试用例 1: 包含单引号的字符串
        String input1 = "O'Reilly";
        String expected1 = "O''Reilly";
        String result1 = escapeLiteral1(input1);
        assertEquals(expected1, result1, "单引号未正确转义");

        // 测试用例 2: 包含反斜杠的字符串
        String input2 = "C:\\Program Files";
        String expected2 = "C:\\\\Program Files";
        String result2 = escapeLiteral1(input2);
        assertEquals(expected2, result2, "反斜杠未正确转义");

        // 测试用例 3: 包含单引号和反斜杠的字符串
        String input3 = "O'Reilly\\Books";
        String expected3 = "O''Reilly\\\\Books";
        String result3 = escapeLiteral1(input3);
        assertEquals(expected3, result3, "单引号和反斜杠未正确转义");
    }


   /* @Order(3)
    @Test
    public void test1(){
        System.out.println(1);
    }
    @Order(2)
    @Test
    public void test2(){
        System.out.println(2);
    }
    @Order(-1)
    @Test
    public void test3(){
        System.out.println(3);

    }*/
}