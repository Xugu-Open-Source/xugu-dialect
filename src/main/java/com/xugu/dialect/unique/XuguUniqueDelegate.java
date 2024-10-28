package com.xugu.dialect.unique;

import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.unique.DefaultUniqueDelegate;

public class XuguUniqueDelegate extends DefaultUniqueDelegate {

    public XuguUniqueDelegate(Dialect dialect) {
        super(dialect);
    }

    @Override
    protected String getDropUnique() {
        return " drop constraint ";
    }
}
