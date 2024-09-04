package com.xugu.entity;


public class Employee {

    private int empId;
    private String empName;

    private double salary;

    private int employeeDepyId;

    @Override
    public String toString() {
        return "Employee{" +
                "empId=" + empId +
                ", empName='" + empName + '\'' +
                ", salary=" + salary +
                ", employeeDepyId=" + employeeDepyId +
                '}';
    }

    public int getEmployeeDepyId() {
        return employeeDepyId;
    }

    public void setEmployeeDepyId(int employeeDepyId) {
        this.employeeDepyId = employeeDepyId;
    }

    public Employee(int empId, String empName, double salary, int employeeDepyId, Dept dept) {
        this.empId = empId;
        this.empName = empName;
        this.salary = salary;
        this.employeeDepyId = employeeDepyId;
        this.dept = dept;
    }

    //员工与部门（多对一）
    private Dept dept;

    public Employee() {
    }

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public Employee(int empId, String empName, double salary, Dept dept) {
        this.empId = empId;
        this.empName = empName;
        this.salary = salary;
        this.dept = dept;
    }

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public Dept getDept() {
        return dept;
    }

    public void setDept(Dept dept) {
        this.dept = dept;
    }

}
