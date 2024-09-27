package com.xugu.mapper;


import com.xugu.entity.DataCount;
import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.cfg.Configuration;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.Query;
import org.hibernate.query.internal.NativeQueryImpl;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.transform.Transformers;
import org.hibernate.type.LongType;
import org.hibernate.type.StandardBasicTypes;
import org.junit.AfterClass;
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
 * 数据库表操作(非实体类数据获取)
 * 
 * @author xugu-publish
 * @date 2019-02-01
 * @since 1.8
 *
 */
public class DatabaseNativeTest {

	/**
	 * @description 构建日志对象
	 **/
	 Logger log = LoggerFactory.getLogger(DatabaseNativeTest.class);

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
	 *  插入测试数据
	 */
	@Test
	public void testInsert() throws SQLException {

		//手动开启事务
		Transaction transaction = session.beginTransaction();

		SessionFactory sessionFactory = utils.getSessionFactory();
		//从sessionFactory中获取connection
		Connection connection = sessionFactory.getSessionFactoryOptions().getServiceRegistry().getService(ConnectionProvider.class).getConnection();
		Statement statement = connection.createStatement();
		//清空表
		String sql1 = "truncate usert";
		statement.execute(sql1);

		//构建实体对象
		User user = new User();
		user.setId(UUID.randomUUID().toString());
		user.setName("实体表测试名");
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

	}

	/**
	 * 获取实体表数据
	 */
	@Test
	public void testSelect() {

		//手动开启事务
		Transaction transaction = session.beginTransaction();
		User user = null;
		//指定条件查询
		String hql = "from User where name = :name_val";
		Query query = session.createQuery(hql);
		query.setParameter("name_val", "实体表测试名");
		//执行语句，获取结果集
		List<User> list = query.list();
		for (User val:list) {
			user = val ;
			log.info("查询得到的数据为："+val);
		}
		transaction.commit();
		//期望值
		int expected = 1;
		//实际值
		int actual = list.size();
		//使用断言机制判断
		Assert.assertEquals(expected,actual);


	}

	/**
	 * 获取非实体表数据
	 */
	@Test
	public void testStatis() throws ClassNotFoundException {

		String sql = "SELECT u.id  as id  , u.name as countId  from USERT u ";
		//手动开启事务
		Transaction transaction = session.beginTransaction();

		// 执行原生SQL语句
		Query<DataCount> query =  session.createNativeQuery(sql)
				.addScalar("id", StandardBasicTypes.STRING)
				.addScalar("countId",StandardBasicTypes.STRING);
		// SQL语句返回结果集封装为Bean
		query.unwrap(NativeQueryImpl.class).setResultTransformer(Transformers.aliasToBean(DataCount.class));
		List<DataCount> list = query.getResultList();
		//提交事务
		transaction.commit();
		for (DataCount o : list) {
			log.info("非实体类数据：" + o);
		}
		//期望值
		int expected = 1;
		//实际值
		int actual =list.size();
		//使用断言机制判断
		Assert.assertEquals(expected,actual);


	}
}
