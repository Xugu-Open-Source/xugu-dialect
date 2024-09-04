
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
-- Alter Table Add PrimaryKey Constraint --
alter table IDTY add constraint "PK_S24173160102603679" primary key("ID");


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
-- Alter Table Add PrimaryKey Constraint --
alter table T_DEPT add constraint "PK_S32422160093782318" primary key("DEPTID");

-- 测试实体表  Employee-T_EMPLOYEE  --
create table T_EMPLOYEE(
"EMPID" integer not null,
"EMPNAME" varchar,
"SALARY" double,
"EMPLOYEEDEPYID" integer
);
-- Alter Table Add Identity --
alter table T_EMPLOYEE alter column "EMPID" INTEGER identity(1,1) primary key;
-- Alter Table Add PrimaryKey Constraint --
alter table T_EMPLOYEE add constraint "PK_S15456160093788921" primary key("EMPID");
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
create temp table  TAB_DRUID(
"ID" integer not null,
"COL1" char(10) not null,
"COL2" varchar(200)
);
-- Alter Table Add Identity --
alter table TAB_DRUID alter column "ID" INTEGER identity(1,1);
-- Alter Table Add PrimaryKey Constraint --
alter table TAB_DRUID add constraint "PK_S372516007644006" primary key("ID","COL1");
-- Alter Table Add Unique Constraint --
alter table TAB_DRUID add constraint "UK_S663716007644005" unique("ID");


--测试存储过程传参类型包--
create or replace package pac1
is
procedure proc4(ids int,date_time out date );
procedure proc5(ids int, pass out  varchar );
 procedure proc6(name1 varchar, pass out integer);
procedure proc7(num1 in smallint ,num2 in integer,aa in  varchar, num3 in float,tt out date);
 procedure proc8(name2 varchar, pass out numeric);
 procedure proc9(name1 varchar, pass out numeric,name2 out varchar,name3 out varchar);
 procedure proc10(name1 varchar, name2 out varchar, pass1 out numeric,pass2 out numeric);

function func4(id1 int) return date;
function func5(name varchar) return varchar;
 function func6(name varchar) return varchar;
end;


create or replace package body pac1
is
 procedure proc4(ids int, date_time out date)
 as
 begin
select test_time into date_time from testDate where id = ids;
end;

 procedure proc5(name1 varchar, pass out varchar)
 as
 begin
select password into pass   from Usert where name = name1;
end;

 procedure proc6(name1 varchar, pass out integer)
 as
 begin
select empId into pass   from  t_employee where empName = name1;
end;

procedure proc7(num1 in smallint ,num2 in integer,aa in  varchar, num3 in float,tt out date)
as
begin
insert into test_table2 (num11,num22,name,num33) values(num1,num2,aa,num3);
tt:=sysdate;
end;

 procedure proc8(name2 varchar, pass out numeric)
 as
 begin
select outValue into pass   from  test_numeric where  name1= name2;
end;

 procedure proc9(name1 out varchar, pass out numeric,name2 out varchar,name3  varchar)
 as
 begin
select num1,xugu1 ,xugu2 into pass ,  name1,  name2 from  test_numeric1 where xugu3 = name3;
end;

 procedure proc10(name1 varchar, name2 out varchar, pass1 out numeric,pass2 out numeric)
 as
 begin
select num1,num2,xugu2 into pass1,pass2,name2 from  test_numeric2 where xugu1 = name1;
end;

  function func4(id1 int)
return datetime as
curr_time datetime;
begin
select test_time into curr_time  from testDate where id = id1;
return curr_time;
end;

  function func5(name1 varchar)
return varchar as
name2 varchar;
begin
select password into name2   from Usert where name = name1;
return name2;
end;

  function func6(name1 varchar)
return varchar2 as
name2 varchar2;
begin
select password into name2   from Usert where name = name1;
return name2;
end;
end;

--包体涉及相关表--

create table TESTDATE(
"ID" integer,
"TEST_TIME" datetime
);


create table TEST_TABLE2(
"NUM11" smallint,
"NUM22" integer,
"NAME" varchar,
"NUM33" float
);

create table TEST_NUMERIC(
"NAME1" varchar,
"OUTVALUE" numeric(3,0)
);


create table TEST_NUMERIC1(
"XUGU1" varchar,
"XUGU2" varchar,
"XUGU3" varchar,
"NUM1" numeric(3,0)
);

create table TEST_NUMERIC2(
"XUGU1" varchar,
"XUGU2" varchar,
"NUM1" numeric(3,0),
"NUM2" numeric(3,0)
);







