package org.rdx.lrpg;


public class LrFlags {
    private final boolean forcePtng;  // force postfix translation names generate
    
    public boolean isForcePtng() {
        return this.forcePtng;
    }
    
    private LrFlags(Builder builder) {
        this.forcePtng = builder.forcePtng;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private boolean forcePtng = false;
        
        public Builder forcePtng(boolean forcePtng) {
            this.forcePtng = forcePtng;
            return this;
        }
        
        public LrFlags build() {
            return new LrFlags(this);
        }
    }
}
