package test;

public class LrState {
    public static final LrState BOTTOM = term(0, "$");
        
    public static LrState term(int state, String symbol) {
        return new LrState(state, symbol, true);
    }
    public static LrState nTerm(int state, String symbol) {
        return new LrState(state, symbol, false);
    }
    
    private final int state;
    private final String symbol;
    private final boolean isTerm;

    private LrState(int state, String symbol, boolean isTerm) {
        this.state = state;
        this.symbol = symbol;
        this.isTerm = isTerm;
    }
    
    public boolean term() {
        return this.isTerm;
    }
    
    public int getState() {
        return this.state;
    }

    public String getSymbol() {
        return this.symbol;
    }

    @Override
    public int hashCode() {
        int hash = this.state;
        hash = hash + 31*this.symbol.hashCode();
        if(this.isTerm) {
            hash = hash + 31;
        } else {
            hash = hash + 31 * 2;
        }
        return hash;
    }

    @Override
    public boolean equals(Object other) {
        if(!(other instanceof LrState)) {
            return false;
        }
        LrState o = (LrState)other;
        return this.state == o.state
            && this.symbol.equals(o.symbol)
            && this.isTerm == o.isTerm;
    }
}
