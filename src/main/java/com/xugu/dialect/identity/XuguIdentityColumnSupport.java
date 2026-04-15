package com.xugu.dialect.identity;

import org.hibernate.dialect.identity.MySQLIdentityColumnSupport;

public class XuguIdentityColumnSupport extends MySQLIdentityColumnSupport {

    public static final XuguIdentityColumnSupport INSTANCE = new XuguIdentityColumnSupport();

    @Override
    public String getIdentityColumnString(int type) {
        return "identity(1,1)";
    }
}
