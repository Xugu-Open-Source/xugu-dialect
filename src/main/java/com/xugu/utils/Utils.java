package com.xugu.utils;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * @Author: Gosin
 * @Date: 2020/9/18 9:12
 * Hibernate工具类，用于获取SessionFactory,Session。
 */
public class Utils {

    static Configuration configuration =null;
    static SessionFactory sessionFactory = null;
    static
    {
        // 加载一次配置文件
        configuration = new Configuration();
        configuration.configure();

        // 获取一个sessionFactory
        sessionFactory=configuration.buildSessionFactory();

    }


    public static void main(String[] args) {

    }

    // 从连接池获取的
    public  Session openSession()
    {
        return sessionFactory.openSession();
    }

    //获取SessionFactory
    public  SessionFactory getSessionFactory(){
        return sessionFactory;
    }

    /**
     * 关闭session
     * @param session
     */
    public void closeSession(Session session){
        if(session != null) {
            session.close();
        }
    }

    /**
     * 关闭SeesionFactory
     * @param sessionFactory
     */
    public void closeSessionFactory(SessionFactory sessionFactory){
        if(sessionFactory != null){
            sessionFactory.close();
        }
    }


}
