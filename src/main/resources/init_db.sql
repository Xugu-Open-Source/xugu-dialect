
-- 测试实体表  User-USERT  --
create table USERT(
                      "ID" varchar(20) not null,
                      "NAME" varchar(20),
                      "PASSWORD" varchar(20),
                      "POLICY" varchar(20),
                      "ORGANFLAG" float
);
-- Alter Table Add PrimaryKey Constraint --
alter table USERT add constraint "pk_USERT_ID" primary key("ID");


-- 测试实体表  Identity-IDTY  --
create table IDTY(
                     "ID" integer not null,
                     "NAME" varchar(20)
);
-- Alter Table Add Identity --
alter table IDTY alter column "ID" INTEGER identity(1,1) primary key;



-- 测试一对多实体表  Customer-T_CUSTOMER  --
create table T_CUSTOMER(
                           "CID" integer not null,
                           "CUSTNAME" varchar(255),
                           "CUSTLEVEL" varchar(255),
                           "CUSTSOURCE" varchar(255),
                           "CUSTPHONE" varchar(255),
                           "CUSTMOBILE" varchar(255)
);
-- Alter Table Add PrimaryKey Constraint --
alter table T_CUSTOMER add constraint "PK_S4340160102375274" primary key("CID");

---- 测试实体表  dept-T_DEPT  --
create table T_DEPT(
                       "DEPTID" integer not null,
                       "DEPTNAME" varchar
);
-- Alter Table Add Identity --
alter table T_DEPT alter column "DEPTID" INTEGER identity(1,1) primary key;


-- 测试实体表  Employee-T_EMPLOYEE  --
create table T_EMPLOYEE(
                           "EMPID" integer not null,
                           "EMPNAME" varchar,
                           "SALARY" double,
                           "EMPLOYEEDEPYID" integer
);
-- Alter Table Add Identity --
alter table T_EMPLOYEE alter column "EMPID" INTEGER identity(1,1) primary key;
-- Alter Table Add ForeignKey Constraint --
alter table T_EMPLOYEE add constraint "FK_1" foreign key("EMPLOYEEDEPYID") references T_DEPT("DEPTID") on update no action on delete no action;


-- 测试一对多实体表  LinkMan-T_LINKMAN  --
create table T_LINKMAN(
                          "LKM_ID" integer not null,
                          "LKM_NAME" varchar(255),
                          "LKM_GENDER" varchar(255),
                          "LKM_PHONE" varchar(255),
                          "CLID" integer
);
-- Alter Table Add PrimaryKey Constraint --
alter table T_LINKMAN add constraint "PK_S5393160102375276" primary key("LKM_ID");
-- Alter Table Add ForeignKey Constraint --
alter table T_LINKMAN add constraint "FKJTGU0OOCF35IJ4FMULU123VWK" foreign key("CLID") references T_CUSTOMER("CID") on update no action on delete no action;

-- 测试多对多实体表  Role-T_ROLE  --
create table T_ROLE(
                       "ROLE_ID" integer not null,
                       "ROLE_NAME" varchar(255),
                       "ROLE_MEMO" varchar(255)
);
-- Alter Table Add PrimaryKey Constraint --
alter table T_ROLE add constraint "PK_S29592160094159728" primary key("ROLE_ID");

-- 测试多对多实体表  User-T_USER  --
create table T_USER(
                       "USER_ID" integer not null,
                       "USER_NAME" varchar(255),
                       "USER_PASSWORD" varchar(255)
);
-- Alter Table Add PrimaryKey Constraint --
alter table T_USER add constraint "PK_S30235160094159730" primary key("USER_ID");

-- 测试多对多中间表   --
create table USER_ROLE(
                          "USERID" integer not null,
                          "ROLEID" integer not null
);
-- Alter Table Add PrimaryKey Constraint --
alter table USER_ROLE add constraint "PK_S6799160094159732" primary key("ROLEID","USERID");
-- Alter Table Add ForeignKey Constraint --
alter table USER_ROLE add constraint "FKCWOF70UFE1SG8JH46FHRGV5WP" foreign key("ROLEID") references T_ROLE("ROLE_ID") on update no action on delete no action;
-- Alter Table Add ForeignKey Constraint --
alter table USER_ROLE add constraint "FKKCA1YTIL11I8FFAMB9X4IT65M" foreign key("USERID") references T_USER("USER_ID") on update no action on delete no action;


--测试临时表--
create  table  TAB_DRUID(
                            "ID" integer not null,
                            "COL1" char(10) not null,
                            "COL2" varchar(200)
);
-- Alter Table Add Identity --
alter table TAB_DRUID alter column "ID" INTEGER identity(1,1);
-- Alter Table Add PrimaryKey Constraint --
alter table TAB_DRUID add constraint "PK_S372516007644006" primary key("ID","COL1");









