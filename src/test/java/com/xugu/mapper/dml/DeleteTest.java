package com.xugu.mapper.dml;

import com.xugu.entity.Identity;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.*;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.hibernate3.HibernateTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description 删除表数据
 **/
public class DeleteTest {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(DeleteTest.class);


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
        DeleteTest();
        deleteTest1();
    }

    /**
     * @description 删除数据，sql方式
     **/
    @Test
    public void DeleteTest(){

        Session session =   utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        String name = "测试名1";
        //构建实体对象
        Identity identity = new Identity(name);
        //插入数据
        session.save(identity);
        //hql语句删除数据
        String  hql = "delete User where NAME = :oldName";
        int deleteEntities = session.createQuery(hql)
                .setString("oldName",name)
                .executeUpdate();
        //提交事务
        transaction.commit();
        //期望值
        int expected = 0;
        //实际值
        int actual = deleteEntities;
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();
    }

    /**
     * 删除指定持久化实例，delete 方式
     */
    @Test
    public void deleteTest1(){
        //获取session
        Session session = utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //实例化对象
        Identity identity = new Identity("测试删除指定实例");
        //插入数据
        session.save(identity);
        //提交事务
        transaction.commit();
        //查询数据
        String hql = "from Identity where name = :name_val";
        Query query = session.createQuery(hql);
        query.setParameter("name_val",  "测试删除指定实例");
        //执行语句，获取结果集
        List<Identity> list = query.list();
        for (Identity val:list) {
            log.info("查询得到的数据为："+val);
        }
        //开启事务，删除数据
        Transaction transaction1 = session.beginTransaction();
        session.delete(identity);
        transaction1.commit();
        //查询
        String hql1 = "from Identity where name = :name_val";
        Query query1 = session.createQuery(hql1);
        query1.setParameter("name_val", "测试删除指定实例" );
        //执行语句，获取结果集
        List<Identity> list1 = query.list();
        //断言判断查询的数据
        Assert.assertEquals(0,list1.size());
        //关闭资源
        session.close();
    }



}
