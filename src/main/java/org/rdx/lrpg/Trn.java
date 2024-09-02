package org.rdx.lrpg;

import java.util.Objects;

public class Trn {
    private static final Trn ERROR = new Trn(TrnType.ERROR, -1, null);
    private static final Trn ACCEPT = new Trn(TrnType.ACCEPT, -1, null);
    
    public static Trn shift(int n, String sdt, OpPriority p) {
        return new Trn(TrnType.SHIFT, n, sdt, p);
    }
    public static Trn reduce(int n, String sdt) {
        return new Trn(TrnType.REDUCE, n, sdt);
    }
    public static Trn go(int n) {
        return new Trn(TrnType.GO, n, null);
    }
    public static Trn error() {
        return ERROR;
    }
    public static Trn accept() {
        return ACCEPT;
    }
    
    private final TrnType type;
    private final int value;
    private final OpPriority priority;
    private String sdtName;

    public String getSdtName() {
        return this.sdtName;
    }

    public OpPriority getPriority() {
        return this.priority;
    }
    
    public TrnType getType() {
        return this.type;
    }
    
    public int getValue() {
        return this.value;
    }
    
    private Trn(TrnType type,int value,String sdtName) {
        this(type, value, sdtName, OpPriority.R);
    }

    private Trn(TrnType type,int value,String sdtName, OpPriority p) {
        this.type = type;
        this.value = value;
        this.sdtName = sdtName;
        this.priority = p;
    }

    @Override
    public String toString() {
        return this.type.name() + String.valueOf(this.value);
    }

    public String toGen() {
        String sdt = "";
        if(null != this.sdtName) {
            String[] splitted = this.sdtName.split(":");
            sdt = ", \"" + splitted[0] + "\"";
        }
        if(TrnType.SHIFT == this.type) {
            return String.format("T.S(%d%s)", this.value, sdt);
            
        } else if(TrnType.REDUCE == this.type) {
            return String.format("T.R(%d%s)", this.value, sdt);
            
        } else if(TrnType.GO == this.type) {
            return String.format("T.G(%d)", this.value);
            
        } else if(TrnType.ACCEPT == this.type) {
            return "T.A()";
        }
        return "null";
    }
    
    public String toDot() {
        String rst = String.valueOf(this.value);
        if(TrnType.SHIFT == this.type) {
            rst += "s";
        } else if(TrnType.REDUCE == this.type) {
            rst += "r";
        } else if(TrnType.ERROR == this.type) {
            rst = "err";
        } else if(TrnType.ACCEPT == this.type) {
            rst = "acc";
        }
        return rst;
    }

    @Override
    public int hashCode() {
        return this.value + 31 * Objects.hashCode(this.type);
    }
    
    @Override
    public boolean equals(Object o) {
        if(!(o instanceof Trn)) {
            return false;
        }
        Trn other = (Trn)o;
        return this.value == other.value
            && this.type == other.type;
    }
}
