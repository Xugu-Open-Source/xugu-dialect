package com.xugu.mapper;

import com.xugu.entity.User;
import com.xugu.utils.Utils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.metadata.ClassMetadata;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author
 * @version 1.0
 * @date 2020
 * @description
 **/
public class MetaData {

    /**
     * @description 构建日志对象
     **/
    Logger log = LoggerFactory.getLogger(MetaData.class);

    @Test
    public void getMetaData(){
        //构建配置对象
        Configuration configuration = new Configuration();
        //加载hibernate核心配置文件
        configuration.configure();
        //读取配置文件内容创建SessionFactory对象
        SessionFactory sessionFactory = configuration.buildSessionFactory();
        ClassMetadata cm = sessionFactory.getClassMetadata(User.class);
        //获取实体名称
        log.info("实体名称为"+cm.getEntityName());
        //获取主键名称
        log.info("主键名称为"+cm.getIdentifierPropertyName());
        //获取主键外的属性名称
        String [] s = cm.getPropertyNames();
        for (int i = 0; i <s.length ; i++) {
            log.info("属性"+i+":"+s[i]);
        }
        log.info("实体是否版本化"+cm.isVersioned());
        log.info("版本属性"+cm.getVersionProperty());
        //关闭资源
        sessionFactory.close();
    }

}
