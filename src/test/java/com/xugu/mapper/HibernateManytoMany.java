package com.xugu.mapper;



import com.xugu.entity.manytomany.Role;
import com.xugu.entity.manytomany.User1;

import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.Test;

public class HibernateManytoMany {
	
	
	
	private static Utils utils = new Utils();

	SessionFactory	sessionFactory =  null;
	
	//演示维护第三张表
	@Test
	public void testTable2() {

		Session session = null;
		Transaction tx = null;
		//得到sessionFactory
		sessionFactory = utils.getSessionFactory();
		//得到session
		session = sessionFactory.openSession();
		try {
			//开启事务
			tx = session.beginTransaction();
			// 让某个用户没有有某个角色
			User1 user = session.get(User1.class, 2);
			Role role = session.get(Role.class, 3);
			//2 从用户里面把角色去掉
			user.getSetRole().remove(role);
			//提交事务
			tx.commit();
		}catch(Exception e) {
			tx.rollback();
		}finally {
			session.close();
		}
	}
	
	//演示维护第三张表
	@Test
	public void testTable1() {

		Session session = null;
		Transaction tx = null;
		//得到sessionFactory
		sessionFactory = utils.getSessionFactory();
		//得到session
		session = sessionFactory.openSession();
		try {
			//开启事务
			tx = session.beginTransaction();
			// 让某个用户有某个角色
			//让lucy有经纪人角色
			//1 查询lucy和经纪人
			User1 lucy = session.get(User1.class, 1);
			Role role = session.get(Role.class, 1);
			//2 把角色放到用户的set集合里面
			lucy.getSetRole().add(role);
			//提交事务
			tx.commit();
		}catch(Exception e) {
			tx.rollback();
		}finally {
			session.close();
		}
	}
	
	//演示多对多修级联保存
	@Test
	public void testDelete() {

		Session session = null;
		Transaction tx = null;
		//得到sessionFactory
		sessionFactory = utils.getSessionFactory();
		//得到session
		session = sessionFactory.openSession();
		try {
			//开启事务
			tx = session.beginTransaction();
			User1 user = session.get(User1.class, 1);
			session.delete(user);
			//提交事务
			tx.commit();
		}catch(Exception e) {
			tx.rollback();
		}finally {
			session.close();

		}
	}
	
	//演示多对多修级联保存
	@Test
	public void testSave() {

		Session session = null;
		Transaction tx = null;
		try {
			//得到sessionFactory
			sessionFactory = utils.getSessionFactory();
			//得到session
			session = sessionFactory.openSession();
			//开启事务
			tx = session.beginTransaction();
			
			//添加两个用户，为每个用户添加两个角色
			//1 创建对象
			User1 u1 = new User1();
			u1.setUser_name("lucy");
			u1.setUser_password("123");
			
			User1 u2 = new User1();
			u2.setUser_name("mary");
			u2.setUser_password("456");
			
			Role r1 = new Role();
			r1.setRole_name("GeneralManager");
			r1.setRole_memo("GeneralManager");
			
			Role r2 = new Role();
			r2.setRole_name("Secretary");
			r2.setRole_memo("Secretary");
			
			Role r3 = new Role();
			r3.setRole_name("Security");
			r3.setRole_memo("Security");
			
			//2 建立关系，把角色放到用户里面
			// user1 -- r1/r2
			u1.getSetRole().add(r1);
			u1.getSetRole().add(r2);
			
			// user2 -- r2/r3
			u2.getSetRole().add(r2);
			u2.getSetRole().add(r3);
			
			//3 保存用户
			session.save(u1);
			session.save(u2);
			
			//提交事务
			tx.commit();

		}catch(Exception e) {
			tx.rollback();
		}finally {
			session.close();
		}
	}
}


