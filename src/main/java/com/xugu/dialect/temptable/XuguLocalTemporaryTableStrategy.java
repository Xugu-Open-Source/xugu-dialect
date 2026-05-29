package com.xugu.dialect.temptable;


import org.hibernate.dialect.temptable.MySQLLocalTemporaryTableStrategy;

public class XuguLocalTemporaryTableStrategy extends MySQLLocalTemporaryTableStrategy {

    public static final XuguLocalTemporaryTableStrategy INSTANCE = new XuguLocalTemporaryTableStrategy();

    @Override
    public String getTemporaryTableDropCommand() {
        return "drop table";
    }
}
