package com.xugu.entity;

import java.util.HashSet;
import java.util.Set;

/**
 * @author zkun
 */
public class Dept {
    private int deptId;
    private String deptName;

    /**
     * 部门对应的多个员工（一对多）
     */
    private Set<Employee> emps = new HashSet<Employee>();

    public Dept(int deptId, String deptName, Set<Employee> emps) {
        this.deptId = deptId;
        this.deptName = deptName;
        this.emps = emps;
    }

    public Set<Employee> getEmps() {
        return emps;
    }

    public void setEmps(Set<Employee> emps) {
        this.emps = emps;
    }

    @Override
    public String toString() {
        return "Dept{" +
                "deptId=" + deptId +
                ", deptName='" + deptName + '\'' +
                '}';
    }

    public Dept() {
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }


}
