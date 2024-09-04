package com.xugu.mapper;

import com.xugu.entity.Identity;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.UUID;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description  获取自增长id
 **/
public class IdentityIdTest {

    /**
     * @description 构建日志对象
     **/

    Logger log = LoggerFactory.getLogger(IdentityIdTest.class);

    /**
     * Session工具类
     */
    private static Utils utils;




    /**
     * Session
     */

    private static Session session;


    @BeforeClass
    public static void beforeClass(){
        utils = new Utils();
        session = utils.openSession();
    }


    @AfterClass
    public static void afterClass(){
        utils.closeSession(session);
    }

    /**
     * @description 获取主键自增长值
     **/
    @Test
    public void getPrimaryKeyIdentityValue(){

        Configuration configuration = new Configuration();
        configuration.configure();

        // 获取一个sessionFactory
       SessionFactory sessionFactory=configuration.buildSessionFactory();

        session = sessionFactory.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //构建实体对象
        Identity identity = new Identity();
        identity.setName(UUID.randomUUID().toString());
        log.info("插入的数据为："+identity);
        //调用save() 保存数据到表
        session.save(identity);
        //提交事务
        transaction.commit();
        //期望值
        int expected = identity.getId();
        log.info("自增长值为{}",expected);
        //实际值
        int actual =session.load(Identity.class,identity.getId()).getId();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
    }

    /**
     * 获取主键uuid自增的值
     */
    @Test
    public void getuuidPrimarykeyValue(){
        //获取session
        Session session = utils.openSession();
        //开启事务
        Transaction transaction = session.beginTransaction();
        User user = new User("testName","testPassword","testPolicy",3.0f);
        //插入数据
        session.save(user);
        //提交事务
        transaction.commit();
        String  id = user.getId();
        log.info("自增长uuid：{}",id);
        Assert.assertNotNull(id);
    }


    /**
     * 获取插入值的id
     */
    @Test
    public void  testPrimaryKeyvalue(){
        //获取session
        Session session = utils.openSession();
        //开启事务
        Transaction transaction = session.beginTransaction();
        User user = new User("test_id","testName","testPassword","testPolicy",3.0f);
        //插入数据
        Serializable id = session.save(user);
        //提交事务
        transaction.commit();
        log.info("插入数据的id：{}",id.toString());
        Assert.assertNotNull(id);
    }
}
