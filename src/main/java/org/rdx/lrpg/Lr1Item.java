package org.rdx.lrpg;

import java.util.*;

public class Lr1Item {

    public static Lr1Item of(BnfItem bnf) {
        return of(bnf, "$");
    }
    
    public static Lr1Item of(BnfItem bnf, String lookahead) {
        return of(bnf.getReduceTo(),
                  bnf.getDefinition(),
                  lookahead,
                  0,
                  bnf.getSdtBinding(),
                  bnf.getReduceSdtBinding(),
                  bnf.getPriorityBinding());
    }
    
    private static Lr1Item of(String reduceTo,
                              List<String> core,
                              String lookahead,
                              int point,
                              Map<String, List<String>> sdtBinding,
                              String reduceSdtBinding,
                              Map<String, OpPriority> priorityBinding) {
        String slrStr = reduceTo + String.join("", core) + String.valueOf(point);
        return new Lr1Item(reduceTo,
                           core,
                           lookahead,
                           slrStr,
                           point,
                           sdtBinding,
                           reduceSdtBinding,
                           priorityBinding);
    }

    private static Lr1Item of(Lr1Item src, int point) {
        return of(src.getReduceTo(),
                  src.getCore(),
                  src.getLookahead(),
                  point,
                  src.getSdtBinding(),
                  src.reduceTranslationName(),
                  src.getPriorityBinding());
    }

    private final int point;
    private final String reduceTo;
    private final List<String> core;
    private final String lookahead;
    private final String slrString;
    private final Map<String, List<String>> sdtBinding;
    private final Map<String, OpPriority> priorityBinding;
    private final String reduceSdtBinding;
    private final int preEvaluatedHash;
    
    private Lr1Item(String reduceTo,
                    List<String> core,
                    String lookahead,
                    String slrString,
                    int point,
                    Map<String, List<String>> sdtBinding,
                    String reduceSdtBinding,
                    Map<String, OpPriority> priorityBinding) {
        this.reduceTo = reduceTo;
        this.core = core;
        this.lookahead = lookahead;
        this.slrString = slrString;
        this.point = point;
        this.sdtBinding = sdtBinding;
        this.reduceSdtBinding = reduceSdtBinding;
        this.priorityBinding = priorityBinding;
        this.preEvaluatedHash = evalHash(reduceTo, core, lookahead, point);
    }

    public Lr1Item goTo() { // without closure
        if(this.point + 1 > this.core.size()) {
            return null; //final. goto dont exist
        }
        int newPoint = this.point + 1;
        return of(this, newPoint);
    }

    // shift translation name
    public String nextTranslationName() {
        return this.fromPointTranslationName(this.point);
    }

    private String fromPointTranslationName(int fromPoint) {
        if(null == this.sdtBinding) {
            return null;
        }
        String pointSym = this.currentPoint(fromPoint);
        if(null == pointSym) {
            return null;
        }
        if(!this.sdtBinding.containsKey(pointSym)) {
            return null;
        }

        int pointIndex = 0;
        for(int i = fromPoint - 1; i >= 0; i--) {
            if(pointSym.equals(this.currentPoint(i))) {
                pointIndex++;
            }
        }
        
        List<String> translationNames = this.sdtBinding.get(pointSym);
        if(pointIndex >= translationNames.size()) {
            return null;
            //Log.debug(translationNames.toString());
            //Log.debug(this.toString());
        }
        return translationNames.get(pointIndex);
    }

    public OpPriority pointPriority() {
        return this.priorityBinding.get(this.lookahead);
    }
    
    public int pointValue() { // ??
        return this.point;
    }
    
    public String getPoint() {
        return this.currentPoint(this.point);
    }

    public String getNextPoint() {
        return this.currentPoint(this.point + 1);
    }

    private String currentPoint(int pnt) {
        if(pnt < 0 || pnt >= this.core.size()) {
            return null;
        }
        return this.core.get(pnt);
    }
    
    public boolean isReduceTo(String src) {
        return this.reduceTo.equals(src);
    }
    
    public String getReduceTo() {
        return this.reduceTo;
    }

    public List<String> getCore() {
        return this.core;
    }

    public String getLookahead() {
        return this.lookahead;
    }
    
    private Map<String, List<String>> getSdtBinding() {
        return this.sdtBinding;
    }

    private Map<String, OpPriority> getPriorityBinding() {
        return this.priorityBinding;
    }
    
    private static int evalHash(String reduceTo,
                                List<String> core,
                                String lookahead,
                                int point) {
        int rst = Integer.hashCode(point);
        rst = 31 * reduceTo.hashCode();
        rst = 31 * rst + lookahead.hashCode();
        for(String cI : core) {
            rst = 31 * rst + cI.hashCode();
        }
        return rst;
    }
    
    @Override
    public int hashCode() {
        return this.preEvaluatedHash;
    }

    @Override
    public boolean equals(Object other) {
        if(!(other instanceof Lr1Item)) {
            return false;
        }
        Lr1Item o = (Lr1Item)other;
        return this.point == o.point
            && Objects.equals(this.reduceTo, o.reduceTo)
            && Objects.equals(this.lookahead, o.lookahead)
            && Objects.equals(this.core, o.core);
    }

    public String toFullString() {
        final StringBuilder tmp = new StringBuilder(this.toString());
        if(null != this.sdtBinding) {
            tmp.append(" {");
            for(Map.Entry<String, List<String>> item : this.sdtBinding.entrySet()) {
                tmp.append(item.getKey()).append("=").append(item.getValue()).append(" ");
            }
            tmp.append("}");
        }
        return tmp.toString();
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(this.reduceTo).append(" -> ");
        for(int i = 0; i < this.core.size(); i++) {
            if(i > 0) {
                sb.append(" ");
            }
            if(this.point == i) {
                sb.append("·");
            }
            
            sb.append(this.core.get(i));
        }
        if(this.point == this.core.size()) {
            sb.append("·");
        }
        return sb.append(", ").append(this.lookahead).toString();
    }

    public String toHtmlString() {
        StringBuilder sb = new StringBuilder(this.reduceTo).append(" -> ");
        for(int i = 0; i < this.core.size(); i++) {
            if(i > 0) {
                sb.append(" ");
            }
            if(this.point == i) {
                sb.append("·");
            }
            
            sb.append(this.core.get(i));
            String pointTr = this.fromPointTranslationName(i);
            if(null != pointTr) {
                sb.append(" <b>"+pointTr+"</b> ");
            }
        }
        if(this.point == this.core.size()) {
            sb.append("·");
        }
        sb.append(", ").append(this.lookahead);
        if(null != this.reduceSdtBinding) {
            sb.append(" <b>"+this.reduceSdtBinding+"</b> ");
        }
        return sb.toString();
    }

    public String getSlrString() {
        return this.slrString;
    }

    public String reduceTranslationName() {
        return this.reduceSdtBinding;
    }
}
