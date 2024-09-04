package com.xugu.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 数据库表对应实体类(表名：USERT)
 * 
 * @author xugu-publish
 * @date 2019-02-01
 * @since 1.8
 */
@Entity
@Table(name = "USERT")
public class User implements Serializable {
	private static final long serialVersionUID = 1L;
	@Id
	private String id;
	private String name;
	private String password;
	private String policy;
	private Float organflag;

	public float getOrganflag() {
		return organflag;
	}

	public void setOrganflag(float organflag) {
		this.organflag = organflag;
	}

	public User(String id, String name, String password, String policy, float organflag) {
		this.id = id;
		this.name = name;
		this.password = password;
		this.policy = policy;
		this.organflag = organflag;
	}

	public User(String name, String password, String policy, Float organflag) {
		this.name = name;
		this.password = password;
		this.policy = policy;
		this.organflag = organflag;
	}

	public String getPolicy() {
		return policy;
	}

	public void setPolicy(String policy) {
		this.policy = policy;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public User() {
	}

	@Override
	public String toString() {
		return "User{" +
				"id=" + id +
				", name='" + name + '\'' +
				", password='" + password + '\'' +
				", policy='" + policy + '\'' +
				", organflag=" + organflag +
				'}';
	}
}
