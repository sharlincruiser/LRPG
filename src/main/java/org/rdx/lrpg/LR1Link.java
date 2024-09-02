package org.rdx.lrpg;


public class LR1Link {
    public static LR1Link of(int from,int to,String on) {
        return new LR1Link(from, to, on);
    }
    
    private final int from;
    private final int to;
    private final String on;

    public String toDot() {
        return new StringBuilder("I").append(this.from)
            .append(" -> I").append(this.to)
            .append(" [label=\"").append(this.on)
            .append("\"]\n").toString();
    }

    public int getFrom() {
        return this.from;
    }

    public int getTo() {
        return this.to;
    }

    public String getOn() {
        return this.on;
    }

    private LR1Link(int from,int to,String on) {
        this.from = from;
        this.to = to;
        this.on = on;
    }

    public LR1Link joinReason(String newReason) {
        if(this.on.equals(newReason)) {
            return this;
        }
        return new LR1Link(this.from, this.to, this.on + "/" + newReason);
    }
    
    public boolean transitionEquals(int from, int to) {
        return this.from == from && this.to == to;
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof LR1Link)) {
            return false;
        }
        LR1Link other = (LR1Link)o;
        return this.from == other.from
            && this.to == other.to
            && this.on == other.on;
    }
}
