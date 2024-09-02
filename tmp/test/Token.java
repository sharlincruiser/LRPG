package test;

public class Token {
    public static final Token EOS = Token.of(Type.SIGN, "$");
    
    public static Token of(Type type, String value) {
        return new Token(type, value);
    }
    
    private final Type type;
    private final String value;
    private final String grammarSymbol;
    
    public Type getType() {
        return this.type;
    }

    public String getGrammarSymbol() {
        return this.grammarSymbol;
    }
        
    public String getValue() {
        return this.value;
    }
        
    private Token(Type type, String value) {
        this.type = type;
        this.value = value;
        if(Type.SIGN == type || Type.KW == type) {
            this.grammarSymbol = value;
        } else {
            this.grammarSymbol = type.name();
        }
    }

    @Override
    public String toString() {
        return this.grammarSymbol + ":" + this.value;
    }
}
