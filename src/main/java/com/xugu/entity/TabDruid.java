package com.xugu.entity;

import javax.persistence.*;


/**
 * 用于测试数据库临时表插入数据性能的实体
 */

@Entity
@Table(name = "TAB_DRUID")
public class TabDruid  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String col1;
    private String col2;

    public TabDruid(int id, String col1, String col2) {
        this.id = id;
        this.col1 = col1;
        this.col2 = col2;
    }

    public TabDruid() {
    }

    public int getId() {
        return id;
    }


    public void setId(int id) {
        this.id = id;
    }


    public String getCol1() {
        return col1;
    }


    public void setCol1(String col1) {
        this.col1 = col1;
    }


    public String getCol2() {
        return col2;
    }


    public void setCol2(String col2) {
        this.col2 = col2;
    }

    @Override
    public String toString() {
        return "TabDruid{" +
                "id=" + id +
                ", col1='" + col1 + '\'' +
                ", col2='" + col2 + '\'' +
                '}';
    }
}
