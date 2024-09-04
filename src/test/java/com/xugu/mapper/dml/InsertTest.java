package com.xugu.mapper.dml;

import com.xugu.entity.Dept;
import com.xugu.entity.Employee;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description 数据库表Dml操作
 **/
public class InsertTest {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(InsertTest.class);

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
        saveOneToMany();
    }


    /**
     * @description 向表中插入数据,save()
     **/
    @Test
    public void savetTest(){

        //使用sessionFactory对象创建session对象
        Session session =  utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //构建实体对象
        User user = new User();
//        user.setId(UUID.randomUUID().toString());
        user.setName("测试名1");
        user.setPassword("123456");
        user.setPolicy("hibernate测试333");
        user.setOrganflag(2);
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
     * 一对多测试级联保存,save()方法
     */
    @Test
    public void saveOneToMany() {
        Session session = utils.openSession();
        Transaction transaction = session.beginTransaction();
        //1:关键点，部门对象的初始化,创建一个部门
        Dept dept = new Dept();
        dept.setDeptName("开发部"+UUID.randomUUID().toString());

        //2:关键点，员工的初始化，创建两个人对象
        Employee emp1 = new Employee();
        emp1.setEmpName("ssss"+UUID.randomUUID().toString());

        Employee emp2 = new Employee();
        emp2.setEmpName("fesdfd"+UUID.randomUUID().toString());

       //员工放入部门集合
        dept.getEmps().add(emp1);
        dept.getEmps().add(emp2);
        session.save(dept);

        transaction.commit();
    }


}
