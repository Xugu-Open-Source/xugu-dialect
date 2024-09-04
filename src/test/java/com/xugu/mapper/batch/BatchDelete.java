package com.xugu.mapper.batch;

import com.xugu.entity.Identity;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description
 **/
public class BatchDelete {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(BatchDelete.class);

    /**
     * Session工具类
     */
    private  static Utils utils;


    @BeforeClass
    public static void beforeClass(){
        utils = new Utils();
    }



    /**
     * @description  delete批量删除
     **/
    @Test
    public void BatchDelete(){
        Session session =   utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        User user = null;
        //hql查询
        String hql = "from Identity ";
        Query query = session.createQuery(hql);
        List<Identity> list = query.list();
        //删除50个数据
        for (int i = 0; i <50 ; i++) {
            session.delete(list.get(i));
          if (i%10==0){
              session.flush();
              session.clear();
          }
        }
        session.flush();
        session.clear();
        //提交事务
        transaction.commit();
        List<User> identityList = query.list();
        //期望值
        int expected = 950;
        //实际值
        int actual =identityList.size();
        log.info("删除后的数据行数"+identityList.size());
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
       utils.closeSession(session);
    }

}
