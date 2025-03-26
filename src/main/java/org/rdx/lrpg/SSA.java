package org.rdx.lrpg;

import java.util.Objects;
import java.util.function.Function;

public class SSA {
    public static SSA of(String pattern,String varName) {
        return new SSA()
            .setPattern(pattern)
            .setVarName(varName);
    }
    
    public static SSA of(String pattern,
                         String varName,
                         String arg1) {
        return new SSA()
            .setPattern(pattern)
            .setVarName(varName)
            .setArg1(arg1);
    }
    
    public static SSA of(String pattern,
                         String varName,
                         String arg1,
                         String arg2) {
        return new SSA()
            .setPattern(pattern)
            .setVarName(varName)
            .setArg1(arg1)
            .setArg2(arg2);
    }

    public static SSA of(String pattern, SSA other) {
        return new SSA()
            .setPattern(pattern)
            .setVarName(other.getVarName())
            .setArg1(other.getArg1())
            .setArg2(other.getArg2());
    }
    
    private String pattern;
    private String varName;
    private String arg1;
    private String arg2;
    private String comment; // todo replace with StringBuilder
    private boolean modifiable = true;

    private SSA() {
    }

    public boolean isModifiable() {
        return this.modifiable;
    }
    
    public SSA unmodifiable() {
        this.modifiable = false;
        return this;
    }
    
    public String getPattern() {
        return this.pattern;
    }

    public SSA setPattern(String pattern) {
        this.pattern = pattern;
        return this;
    }

    public String getVarName() {
        return this.varName;
    }

    public SSA setVarName(String varName) {
        this.varName = varName;
        return this;
    }

    public String getArg1() {
        return this.arg1;
    }

    public SSA setArg1(String arg1) {
        this.arg1 = arg1;
        return this;
    }

    public String getArg2() {
        return this.arg2;
    }

    public SSA setArg2(String arg2) {
        this.arg2 = arg2;
        return this;
    }

    public SSA comment(String comment) {
        this.comment = comment;
        return this;
    }

    public SSA addComment(String comment) {
        if(null == this.comment) {
            this.comment = comment;
        } else {
            this.comment = this.comment + " / " + comment;
        }
        return this;
    }

    public String gen() {
        return String.format(this.pattern, this.varName, this.arg1, this.arg2);
    }
    public String gen(Function<String, String> commentModify) {
        String tmp = this.gen();
        if(null != this.comment) {
            return tmp + commentModify.apply(this.comment);
        }
        return tmp;
    }

    @Override
    public int hashCode() {
        int hash = this.pattern.hashCode();
        hash = 31 * hash + this.varName.hashCode();
        if(null != this.arg1) {
            hash = 31 * hash + this.arg1.hashCode();
        }
        if(null != this.arg2) {
            hash = 31 * hash + this.arg2.hashCode();
        }
        return hash;
    }

    @Override
    public boolean equals(Object other_) {
        if(!(other_ instanceof SSA)) {
            return false;
        }
        SSA other = (SSA)other_;
        return Objects.equals(this.pattern, other.pattern)
            && Objects.equals(this.varName, other.varName)
            && Objects.equals(this.arg1, other.arg1)
            && Objects.equals(this.arg2, other.arg2);
    }
}
