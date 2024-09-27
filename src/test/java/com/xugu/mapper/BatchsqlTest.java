package com.xugu.mapper;


import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * @Author: Gosin 多条sql语句执行
 * @Date: 2020/9/25 16:03
 */
public class BatchsqlTest {

    private Utils utils = new Utils();
    private Logger log = LoggerFactory.getLogger(BatchsqlTest.class);

    @Test
    public void batchSqlTest() throws SQLException {
        //获取session
        Session session = utils.openSession();
        //手动开启事务
        Transaction transaction = session.beginTransaction();
        //获取SessionFactory
        SessionFactory sessionFactory = utils.getSessionFactory();
        //从sessionFactory中获取connection
        Connection connection = sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class).getConnection();
        Statement statement = null;
        ResultSet rs = null;
        try{
            //设置事务自动提交
            connection.setAutoCommit(true);
            statement = connection.createStatement();
            //sql语句
            String sql = "insert into idty values(66,'dfefe');update idty set name = 'xuguweiyeougaun' where id =66;select * from idty;delete from idty where id=66;";
            boolean result = statement.execute(sql);
            log.info("result:"+result);
            Assert.assertEquals(false,result);
        }catch (SQLException e){
            log.info(e.getMessage());
            transaction.rollback();
        }finally {
            if(statement!=null){
                statement.close();
            }
        }
    }


}
