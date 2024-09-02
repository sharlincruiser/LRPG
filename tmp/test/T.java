package test;

public class T {
    private static final T ACCEPT = new T(TransitionType.ACCEPT, -1, null);

    public static T S(int n, String tn) {
        return new T(TransitionType.SHIFT, n, tn);
    }
    public static T R(int n, String tn) {
        return new T(TransitionType.REDUCE, n, tn);
    }
    public static T S(int n) {
        return new T(TransitionType.SHIFT, n, null);
    }
    public static T R(int n) {
        return new T(TransitionType.REDUCE, n, null);
    }
    public static T G(int n) {
        return new T(TransitionType.GO, n, null);
    }
    public static T A() {
        return ACCEPT;
    }
    
    private final TransitionType type;
    private final int value;
    private final String translationName;

    public String getTranslationName() {
        return this.translationName;
    }

    public TransitionType getType() {
        return this.type;
    }

    public int getValue() {
        return this.value;
    }

    private T(TransitionType type,int value, String translationName) {
        this.type = type;
        this.value = value;
        this.translationName = translationName;
    }
}
