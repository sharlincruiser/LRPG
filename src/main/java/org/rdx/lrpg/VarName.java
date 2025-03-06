package org.rdx.lrpg;

public class VarName {
    private int index = 0;
    private String prefix;

    public VarName(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return this.prefix;
    }
    
    public String newName() {
        return String.format("%s%04d", this.prefix, this.index++);
    }
}
