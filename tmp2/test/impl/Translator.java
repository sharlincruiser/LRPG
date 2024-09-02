package test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class Translator extends BaseSynImpl {
    private static final Logger LOG = LoggerFactory.getLogger(Translator.class);

    private final LrState[] tmp = new LrState[1];
    private final Map<String, SDTFunc> sdtList;
    
    public Translator() {
        super();
        this.sdtList = buildSDT();
    }

    @Override
    protected boolean atShift(LrState prev, String translationName) {
        if(!this.sdtList.containsKey(translationName)) {
            return false;
        }
        this.tmp[0] = prev;
        return this.sdtList.get(translationName).call(this.tmp);
    }

    @Override
    protected boolean atReduce(LrState[] body, String translationName) {
       if(!this.sdtList.containsKey(translationName)) {
            return false;
        }
       return this.sdtList.get(translationName).call(body);
    }
    
    private Map<String, SDTFunc> buildSDT() {
        Map<String, SDTFunc> tmp = new HashMap<>(12);
        tmp.put("reduceN1", this::reduceN1);  // [ sentence -> sentence logic sentence ]
        tmp.put("reduceN10", this::reduceN10);  // [ Val -> FLOAT ]
        tmp.put("reduceN11", this::reduceN11);  // [ Val -> NUM ]
        tmp.put("reduceN2", this::reduceN2);  // [ sentence -> ( sentence ) ]
        tmp.put("reduceN3", this::reduceN3);  // [ sentence -> Val ]
        tmp.put("reduceN4", this::reduceN4);  // [ logic -> and ]
        tmp.put("reduceN5", this::reduceN5);  // [ logic -> or ]
        tmp.put("reduceN6", this::reduceN6);  // [ logic -> = ]
        tmp.put("reduceN7", this::reduceN7);  // [ logic -> not ]
        tmp.put("reduceN8", this::reduceN8);  // [ Val -> ID ]
        tmp.put("reduceN9", this::reduceN9);  // [ Val -> STR ]
        return tmp;
 }
    
    private boolean reduceN1(LrState[] body) { // [ sentence -> sentence logic sentence ]  
        return true;
    }
    private boolean reduceN10(LrState[] body) { // [ Val -> FLOAT ]  
        return true;
    }
    private boolean reduceN11(LrState[] body) { // [ Val -> NUM ]  
        return true;
    }
    private boolean reduceN2(LrState[] body) { // [ sentence -> ( sentence ) ]  
        return true;
    }
    private boolean reduceN3(LrState[] body) { // [ sentence -> Val ]  
        return true;
    }
    private boolean reduceN4(LrState[] body) { // [ logic -> and ]  
        return true;
    }
    private boolean reduceN5(LrState[] body) { // [ logic -> or ]  
        return true;
    }
    private boolean reduceN6(LrState[] body) { // [ logic -> = ]  
        return true;
    }
    private boolean reduceN7(LrState[] body) { // [ logic -> not ]  
        return true;
    }
    private boolean reduceN8(LrState[] body) { // [ Val -> ID ]  
        return true;
    }
    private boolean reduceN9(LrState[] body) { // [ Val -> STR ]  
        return true;
    }
}
