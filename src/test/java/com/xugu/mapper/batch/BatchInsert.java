package com.xugu.mapper.batch;

import com.xugu.entity.Identity;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.*;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description
 **/
public class BatchInsert {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(BatchInsert.class);

    /**
     * Session工具类
     */
    private static Utils utils;


    @BeforeClass
    public  static void beforeClass(){

        utils = new Utils();
    }


    /**
     * @description hibernate批量插入
     **/
    @Test
    public void batchSave() throws SQLException {
        List<Identity> list1 = new ArrayList<Identity>();
        //构建实体对象
        for (int i = 0; i <1000 ; i++) {
            Identity identity = new Identity();
            identity.setName(UUID.randomUUID().toString());
            list1.add(identity);
        }
        //使用sessionFactory对象创建session对象
        Session session =  utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();

        String sql = "truncate idty";
        //获取SessionFactory
        SessionFactory sessionFactory = utils.getSessionFactory();
        //从sessionFactory中获取connection
        Connection connection = sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class).getConnection();
        Statement statement = connection.createStatement();
        //清空表数据
        statement.execute(sql);

        for(int i = 0; i < list1.size(); i++) {
            session.save(list1.get(i));
            if (i % 100 == 0) {
                session.flush();
                session.clear();
            }
        }
        session.flush();
        session.clear();
        //提交事务
        transaction.commit();
        //指定条件查询
        String hql = "from Identity";
        //开启事务
        session.beginTransaction();
        Query query = session.createQuery(hql);
        //执行语句，获取结果集
        List<Identity> identityList = query.list();
        log.info("表数据行数"+identityList.size());
        //提交事务
        transaction.commit();
        //期望值
        int expected = list1.size();
        //实际值
        int actual = identityList.size();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();
        statement.close();
    }


}
