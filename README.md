<<<<<<< HEAD
<p align="center">
  <a href="http://192.168.2.211/xugu-pm/xugu-rules">
    <img src="src/main/resources/images/xugu.jpg" alt="Logo" width="80" height="80">
  </a>
</p>
  <h1 align="center">项目名称 xugu-hibernate-demo</h1>

## 项目简介
本项目为虚谷数据库xugu-hibernate使用demo，提供对xugu-hibernate框架支持的基本功能的举例。
 


### 开发环境配置
| 工具                     | 版本          | 说明                     |
| ------------------------ | ------------- | ----------------------- |
| IDEA                     | 2020.1        | 后端开发IDE              |
| MAVEN                    | 3.5.0         | 项目框架                 |
| SUN JDK                  | 1.8.0_144     | JDK编译版本              |
| slf4j                    | 1.7.25        | 日志                     |
| hibernate                | 5.2.2         | ORM框架                  |
| cloudjdbc                | 11.0.8        |  虚谷数据库驱动          |                          
| XuGuDialect5             | 1.1.0         |  数据库方言              |  


### 功能介绍
- 1.C3P0连接池配置使用,配置详见(hibernate.hbm.xml)
- 2.对虚谷数据库数据的dml操作（insert,delete,select,update)，测试代码详见测试包dml
- 3.对虚谷数据库数据的批量处理（batchDelete,batchInsert,batchUpdate)代码详见测试包batch
- 4.插入数据的自增长主键值获取,代码详见测试类IdentityIdTest
- 5.对数据库metaData对象的获取，代码详见测试类MetaData
- 6.对数据库表数据查询的结果集再封装为非实体类对象并输入，测试代码详见DatabaseNativeTest类
- 7.获取连接原生jdbc多语句执行，测试代码详见BatchsqlTest类
- 8.一对多配置以及级联保存，测试代码详见HibernateOnetoMany类
- 9.多对多配置以及级联保存，测试代码详见HibernateManytoMany类
- 10.多线程连接池测试临时表插入性能，测试代码详见ThreadPoolSaveAllTaskTest类
- 11.包对象调用参数，测试代码详见procedure包

### 源代码结构(maven工程)
| 目录                          | 目的                     |
| ----------------------------- | ------------------------ |
| ${basedir}                        | 存放pom.xml和所有的子目录|
| ${basedir}/src/main/java          | 项目的java源代码|
| ${basedir}/src/main/resources     | 项目的配置文件资源|
| ${basedir}/src/test/java          | 项目的测试类，比如说Junit代码|
| ~/.m2/repository                  | Maven默认的本地仓库目录位置|

### 搭建步骤
1. 在本机安装开发工具IDEA、MAVEN软件、Git
2. 从远端服务器克隆项目代码, git 地址()
3. 在开发工具中配置MAVEN
4. 下载相关依赖包
5. 修改项目中虚谷数据库相关连接信息(db.properties(IP地址、端口、数据库名称等))
6. 在目标数据库执行src/test/resources中的初始化数据库脚本
7. 执行src/test/java目录下的测试用例


<!-- CONTACT -->
## 联系Contact
技术支持QQ：240370218
技术支持Email：xugu@vip.163.com
项目链接: 

 
