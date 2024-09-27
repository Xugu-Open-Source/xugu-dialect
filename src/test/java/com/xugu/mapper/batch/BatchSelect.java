package com.xugu.mapper.batch;

import com.xugu.entity.Identity;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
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
public class BatchSelect {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(BatchSelect.class);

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
    public void BatchSelect(){
        Session session =   utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //hql查询
        String hql1 = "select count(*) from Identity ";
        String hql = "from Identity ";
        Query query1 = session.createQuery(hql1);
        List<Long> list1 = query1.list();
        String hql3 = "from Identity";
        List<Identity> allList = session.createQuery(hql3).list();
        int size = allList.size();
        Long aLongong = list1.get(0);
        if (aLongong.intValue()==size){
            log.info("插入数据不对:大小{},统计{}",allList.size(),list1.get(0));
        }
        Query query = session.createQuery(hql);
        //设置分页参数
        query.setFirstResult(1);
        query.setMaxResults(10);
        List<Identity> list = query.list();
        for (Identity identity : list) {
            System.out.println(identity.toString());
        }
        session.flush();
        session.clear();
        //提交事务
        transaction.commit();
        //判断
        //期望值
        int expected = 10;
        //实际值
        int actual =list.size();
        log.info("分页查询数据行数"+list.size());
        //使用断言机制判断
        Assert.assertEquals(expected,actual);
        //关闭资源
       utils.closeSession(session);
    }

}
