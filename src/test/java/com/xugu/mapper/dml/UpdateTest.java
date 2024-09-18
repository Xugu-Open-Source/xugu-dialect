package com.xugu.mapper.dml;

import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.hibernate.query.NativeQuery;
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
 * @description 对表中数据更新
 **/
public class UpdateTest {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(UpdateTest.class);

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
        UpdateTest();
        saveOrUpdateTest();
    }

    /**
     * @description 更新表中数据，update()方法
     **/
    @Test
    public  void UpdateTest() throws SQLException {


        //使用sessionFactory对象创建session对象
        Session session =  utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        SessionFactory sessionFactory = utils.getSessionFactory();
        //从sessionFactory中获取connection
        Connection connection = sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class).getConnection();
        Statement statement = connection.createStatement();
        //清空表
        String sql1 = "truncate usert";
        statement.execute(sql1);
        User user = new User(UUID.randomUUID().toString(),"新的测试名","rqerer","reqegfrqtgrr",3.0f);
        //插入对象
        session.save(user);
        //指定条件查询
        String sql = "select * from usert where name = '新的测试名'";
        NativeQuery<User> query = session.createNativeQuery(sql,User.class);
        //获取结果集
        List<User> list = query.getResultList();
        for (User val:list) {
            user = val;
            log.info("更新前的数据为："+user);
        }
        //更新数据
        user.setName("测试名");
        session.update(user);
        //提交事务
        transaction.commit();
        log.info("更新后的数据"+user);
        //期望值
        String expected = user.toString();
        //实际值
        String actual = session.load(User.class,user.getId()).toString();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();

    }

    /**
     * saveOrUpdate方法保存对象
     */
    @Test
    public void  saveOrUpdateTest() throws SQLException {
        //使用sessionFactory对象创建session对象
        Session session =  utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        SessionFactory sessionFactory = utils.getSessionFactory();
        //从sessionFactory中获取connection
        Connection connection = sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class).getConnection();
        Statement statement = connection.createStatement();
        //清空表
        String sql1 = "truncate usert";
        statement.execute(sql1);
        User user = new User(UUID.randomUUID().toString(),"新的测试名","rqerer","reqegfrqtgrr",3.0f);
        //插入对象
        session.save(user);
        //指定条件查询
        String sql = "select * from usert where name = '新的测试名'";
        NativeQuery<User> query = session.createNativeQuery(sql,User.class);
        //获取结果集
        List<User> list = query.getResultList();
        for (User val:list) {
            user = val;
            log.info("更新前的数据为："+user);
        }
        //更新数据
        user.setName("saveOrUpdate测试");
        session.saveOrUpdate(user);
        //提交事务
        transaction.commit();
        log.info("更新后的数据"+user);
        //期望值
        String expected = user.toString();
        //实际值
        String actual = session.load(User.class,user.getId()).toString();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();
    }

}
