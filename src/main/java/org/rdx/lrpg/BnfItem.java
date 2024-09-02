package org.rdx.lrpg;

import java.util.*;

public class BnfItem {
    public static BnfItem of(String reduceTo, AnnotatedProduction ap) {
        return new BnfItem(reduceTo,
                           Arrays.asList(ap.getProduction()),
                           ap.getAnnotation(),
                           ap.getReduceAnnotation(),
                           ap.getPriority());
    }
    
    private final String reduceTo;
    private final List<String> definition;
    private final Map<String, List<String>> sdtBinding;
    private final String reduceSdtBinding;
    private final Map<String, OpPriority> priorityBinding;

    private final int preEvaluatedHash;

    public BnfItem(String reduceTo,
                   List<String> definition) {
        this(reduceTo, definition, null);
    }
    public BnfItem(String reduceTo,
                   List<String> definition,
                   Map<String, List<String>> sdtBinding) {
        this(reduceTo, definition, sdtBinding, null);
    }
    public BnfItem(String reduceTo,
                   List<String> definition,
                   Map<String, List<String>> sdtBinding,
                   String reduceSdtBinding) {
        this(reduceTo, definition, sdtBinding, reduceSdtBinding, null);
    }
    
    public BnfItem(String reduceTo,
                   List<String> definition,
                   Map<String, List<String>> sdtBinding,
                   String reduceSdtBinding,
                   Map<String, OpPriority> priorityBinding) {
        this.reduceTo = reduceTo;
        this.definition = definition;
        this.reduceSdtBinding = reduceSdtBinding;
        if(null != sdtBinding) {
            this.sdtBinding = Collections.unmodifiableMap(sdtBinding);
        } else {
            this.sdtBinding = null;
        }
        this.priorityBinding = priorityBinding;
        // Log.info(
        //     String.format("%s %s",
        //                   this.toString(),
        //                   Objects.toString(this.sdtBinding)));
        this.preEvaluatedHash = evalHash(reduceTo, definition);
    }
    
    public boolean isReduceTo(String src) {
        return this.reduceTo.equals(src);
    }
    
    public String getReduceTo() {
        return this.reduceTo;
    }

    public String getFirst() {
        return this.definition.get(0);
    }

    public List<String> getDefinition() {
        return this.definition;
    }

    public Map<String, List<String>> getSdtBinding() {
        return this.sdtBinding;
    }

    public String getReduceSdtBinding() {
        return this.reduceSdtBinding;
    }

    public Map<String, OpPriority> getPriorityBinding() {
        return this.priorityBinding;
    }
    
    private static int evalHash(String reduceTo,
                                List<String> definition) {
        int rst =  reduceTo.hashCode();
        for(String cI : definition) {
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
        if(!(other instanceof BnfItem)) {
            return false;
        }
        BnfItem o = (BnfItem)other;
        return Objects.equals(this.reduceTo, o.reduceTo)
            && Objects.equals(this.definition, o.definition);
    }

    @Override
    public String toString() {
        return String.format("[ %s -> %s ]", this.reduceTo, String.join(" ", this.definition));
    }
}
