package com.xugu.mapper.batch;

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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description
 **/
public class BatchUpdate {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(BatchUpdate.class);

    /**
     * Session工具类
     */
    private static Utils utils;


    @BeforeClass
    public static void beforeClass(){
        utils = new Utils();
    }


    /**
     * @description hibernate批量更新
     **/
    @Test
    public void batchUpdate() {

        //使用sessionFactory对象创建session对象
        Session session =   utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //指定条件查询
        String hql = "from  Identity";
        Query query = session.createQuery(hql);
        //执行语句，获取结果集
        List<Identity> list = query.list();
        for(int i = 0; i < list.size(); i++) {
             list.get(i).setName("xugu"+i);
            session.update(list.get(i));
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
        String hql1 = "from Identity where id = :id_val";
        //开启事务
        session.beginTransaction();
        Query query1 = session.createQuery(hql1).setParameter("id_val",148670);
        //执行语句，获取结果集
        List<Identity> identityList = query1.list();
        for (Identity vo:identityList) {
            log.info("查询数据为"+vo);
        }
        //提交事务
        transaction.commit();
        //期望值
        int expected = 1;
        //实际值
        int actual = identityList.size();
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
        session.close();
    }
}
