package com.xugu.mapper.dml;

import com.xugu.entity.Identity;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;


/**
 * @author
 * @version 1.0
 * @date 2020
 * @description
 **/
public class SelectTest {
    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(SelectTest.class);

    /**
     * Session工具类
     */
    private static Utils utils;


    @BeforeClass
    public static void beforeClass(){
        utils = new Utils();
    }

    /**
     * 启动所有测试
     * @throws Exception
     */
    @Test
    public void startAll() throws Exception{
        savetTest();
        SelectTest();
        test1();
        test2();
        test3();
        test4();
        test5();
        test6();
        test7();
        test8();
        test9();
    }


    @Test
    public void savetTest() throws SQLException {

        //使用sessionFactory对象创建session对象
        Session session =  utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        String sql = "truncate usert";
        //获取SessionFactory
        SessionFactory sessionFactory = utils.getSessionFactory();
        //从sessionFactory中获取connection
        Connection connection =  session.connection();
        Statement statement = connection.createStatement();
        //清空表
        statement.execute(sql);
        //构建实体对象
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setName("测试名1");
        user.setPassword("123456");
        user.setPolicy("hibernate测试444");
        user.setOrganflag(2.0f);
        log.info("插入的数据为："+user);
        //调用save() 保存数据到表
        session.save(user);
        //提交事务
        transaction.commit();
        //期望值
        String expected = user.toString();
        //实际值
        String actual =session.load(User.class,user.getId()).toString();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();

    }



    /**
     * @description hql查询
     **/
    @Test
    public void SelectTest(){

        Session session =  utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();

        User user = new User();

        //指定条件查询
        String hql = "from User where name = :name_val";
        Query query = session.createQuery(hql);
        query.setParameter("name_val", "测试名1");
        //执行语句，获取结果集
        List<User> list = query.list();
        for (User val:list) {
            log.info("查询得到的数据为："+val);
        }
        //期望值
        int expected = 1;
        //实际值
        int actual = list.size();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();
    }

    /**
     * 全表查询
     */
    @Test
    public void test1(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();

        Query query = session.createQuery("from User");
        List<User> list = query.list();
        for (User user : list) {
            log.info("User表数据{}",user);
        }
        Assert.assertNotNull(list.get(0));
        tx.commit();
        session.close();
    }

    /**
     * 别名查询
     */
    @Test
    public void test2(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();
        Query query = session.createQuery("select o from User o");
        List<User> list = query.list();
        for (User user : list) {
            log.info("User表数据{}",user);
        }
        tx.commit();
        Assert.assertNotNull(list.get(0));
        session.close();
    }

    /**
     * 条件查询
     */
    @Test
    public void test3(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();

        Query query = session.createQuery("from User where  name = '测试名1'");
        List<User> list = query.list();
        for (User user : list) {
            log.info("User表数据{}",user);
        }
        tx.commit();
        Assert.assertNotNull(list.get(0));
        session.close();
    }

    /**
     * 条件查询2
     */
    @Test
    public void test4(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();

        Query query = session.createQuery("from User where  name = ?");
        query.setParameter(0, "测试名1");
        List<User> list = query.list();
        for (User user : list) {
            log.info("User表数据{}",user);
        }
        tx.commit();
        Assert.assertNotNull(list.get(0));
        session.close();
    }

    /**
     * 具名查询
     */
    @Test
    public void test5(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();

        Query query = session.createQuery("from User where name = :name");
        query.setParameter("name", "测试名1");
        List<User> list = query.list();
        for (User user : list) {
            log.info("User表数据{}",user);
        }

        tx.commit();
        Assert.assertNotNull(list.get(0));
        session.close();
    }


    /**
     * 分页查询
     */
    @Test
    public void test6(){

        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();
        //设置起始行，设置查询行数
        Query query = session.createQuery("from Identity").setFirstResult(0).setMaxResults(5);
        List<Identity> list = query.list();
        for (Identity identity : list) {
            log.info("Identity表数据{}",identity);
        }
        tx.commit();
        Assert.assertNotNull(list.get(0));
        session.close();
    }

    /**
     * 查询排序
     */
    @Test
    public void test7(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();
        Query query = session.createQuery("  from Identity order by id desc");
        List<Identity> list = query.list();
        for (Identity identity : list) {
            log.info("排序记录:{}",identity);
        }
        tx.commit();
        Assert.assertNotNull(list.get(0));
        session.close();
    }


    /**
     * 聚合查询
     */
    @Test
    public void test8(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();
        Query query = session.createQuery("select count(*) from User");
        long count = (Long)query.uniqueResult();
        log.info("结果集数据条数{}",count);
        tx.commit();
        Assert.assertNotEquals( 0,count);
        session.close();
    }


    /**
     * 投影查询（查询局部字段）
     */
    @Test
    public void test9(){
        Session session = utils.openSession();
        Transaction tx = session.beginTransaction();
        Query query = session.createQuery("select u.id, u.name from User u");
        List<Object[]> list = query.list();
        for (Object[] objects : list) {
            for (Object object : objects) {
              log.info(object+"\t");
            }
            log.info("----");
        }
        Assert.assertNotNull(list.get(0));
        tx.commit();
        session.close();
    }

}
