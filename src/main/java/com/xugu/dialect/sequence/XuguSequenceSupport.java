package com.xugu.dialect.sequence;

import org.hibernate.dialect.sequence.NextvalSequenceSupport;
import org.hibernate.dialect.sequence.OracleSequenceSupport;
import org.hibernate.dialect.sequence.SequenceSupport;


public class XuguSequenceSupport extends NextvalSequenceSupport {

    public static final SequenceSupport INSTANCE = new OracleSequenceSupport();

    @Override
    public String getFromDual() {
        return " from dual";
    }

    @Override
    public boolean sometimesNeedsStartingValue() {
        return true;
    }
}