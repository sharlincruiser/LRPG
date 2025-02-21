package org.rdx.lrpg;

import java.util.*;
import java.util.stream.Collectors;

public class Grammar {
    private final List<BnfItem> bnf;
    private final Set<String> terms;
    private final Set<String> nonTerm;
    private final Set<String> kws;
    private final Set<String> singleSign;
    private final Set<String> sClass;
    private final Map<String, String> code;
    private final Map<String, Integer> codeIndex;
    private final boolean annotated;
  
    public Grammar(Builder builder) {
        this.bnf = Collections.unmodifiableList(builder.getBnf());
        this.terms = Collections.unmodifiableSet(builder.getTerms());
        this.nonTerm = Collections.unmodifiableSet(builder.getNonTerm());
        this.kws = Collections.unmodifiableSet(builder.getKws());
        this.singleSign = Collections.unmodifiableSet(builder.getSingleSign());
        this.sClass = Collections.unmodifiableSet(builder.getSClass());
        this.code = Collections.unmodifiableMap(builder.getCode());
        this.codeIndex = Collections.unmodifiableMap(builder.getCodeIndex());
        this.annotated = hasAnnotation(this.bnf);
    }

    public Integer getSdtIndex(String name) {
        if(!this.codeIndex.containsKey(name)) {
            return Integer.valueOf(-1);
        }
        return this.codeIndex.get(name);
    }
    
    public void genNewTranslation(String name) {
        if(!this.code.containsKey(name)) {
            this.code.put(name, "");
            this.codeIndex.put(name, Integer.valueOf(this.codeIndex.size()));
        }
    }
    
    public String getCode(String key) {
        return this.code.get(key);
    }
    
    private static boolean hasAnnotation(List<BnfItem> bnflst) {
        for(BnfItem item : bnflst) {
            if(item.getSdtBinding() != null) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isStart(String sym) {
        return this.bnf.get(0).getReduceTo().equals(sym);
    }
    
    public List<BnfItem> getBnf() {
        return this.bnf;
    }

    public boolean isAnnotated() {
        return this.annotated;
    }

    public Set<String> findLr1FIRST(String t, String la) {
       Set<String> first = this.findFIRST(t);
       if(first.isEmpty()) {
           return Collections.singleton(la);
       }
       return first;
    }
    
    public Set<String> findFIRST(String t) {
        if(null == t) {
            return Collections.emptySet();
        }
        Set<String> rst = new HashSet<>();
        if(this.terms.contains(t)) {
            rst.add(t);
            return rst;
        }
        
        this.findFirstTerms(t, rst);
        return rst;
    }

    private void findFirstTerms(String t, Set<String> rst) {
        List<BnfItem> items = this.bnf.stream()
            .filter(x -> t.equals(x.getReduceTo()))
            .collect(Collectors.toList());
        for(BnfItem i : items) {
            String f = i.getFirst();
            if(t.equals(f)) {
                continue;
            }
            if(this.terms.contains(f)) {
                rst.add(f);
            } else {
                this.findFirstTerms(f, rst);
            }
        }
    }
    
    public Set<String> getTerms() {
        return this.terms;
    }

    public Set<String> getNonTerm() {
        return this.nonTerm;
    }

    public Set<String> getKeywords() {
        return this.kws;
    }

    public Set<String> getSingleSign() {
        return this.singleSign;
    }

    public Set<String> getSClass() {
        return this.sClass;
    }
    
    public boolean validate() {
        boolean result = true;
        Set<String> ambProd = new HashSet<>();
        Set<String> goodProd = new HashSet<>();
        Set<String> uniqReduce = new HashSet<>();
        Map<String, List<String>> uniqDefinition = new HashMap<>();

        for(BnfItem b : this.bnf) {
            uniqReduce.add(b.getReduceTo());

            if(kws.contains(b.getReduceTo())) {
                Log.error(String.format("Impossible resuce to keyword %s", b.getReduceTo()));
                result = false;
            }
            
            if(uniqDefinition.containsKey(b.getReduceTo())
               && b.getDefinition().equals(uniqDefinition.get(b.getReduceTo()))) {
                Log.error(String.format("Ambigous reduce '%s'", b.toString()));
                result = false;
            } else {
                uniqDefinition.put(b.getReduceTo(), b.getDefinition());
            }
        }

        Set<String> notDefined = new HashSet<>();
        Set<String> notUsedKeywords = new HashSet<>(this.kws);
        for(BnfItem b : this.bnf) {
            for(String item : b.getDefinition()) {
                if(this.kws.contains(item)) {
                    notUsedKeywords.remove(item);
                    continue;
                }
                
                if(this.singleSign.contains(item) || this.sClass.contains(item)) {
                    continue;
                }
                
                if(!uniqReduce.contains(item)) {
                    notDefined.add(item);
                    result = false;
                }
            }
        }

        if(!notUsedKeywords.isEmpty()) {
            Log.error(
                String.format("Keywords has never used [%s]", String.join(", ", notUsedKeywords)));
        }
        if(!notDefined.isEmpty()) {
            Log.error(String.format("Symbols are not defined [%s]", String.join(", ", notDefined)));
        }
        
        for(String rTo : uniqReduce) {
            if(this.bnf.get(0).getReduceTo().equals(rTo)){
                continue;
            }
            boolean rippedOut = true;
            for(BnfItem b : this.bnf) {
                if(b.getReduceTo().equals(rTo)) {
                    continue;
                }
                if(b.getDefinition().contains(rTo)) {
                    rippedOut = false;
                    break;
                }
            }
            if(rippedOut) {
                Log.error(String.format("Produce %s not used", rTo));
                result = false;
            }
        }

        Map<String, Boolean> codeUsageCount = new HashMap<>();
        for(String key : this.code.keySet()) {
            codeUsageCount.put(key, Boolean.FALSE);
        }
        Set<String> codeUsage = new HashSet<>();
        for(BnfItem bi : this.bnf) {
            if(null != bi.getSdtBinding()) {
                for(List<String> bindings : bi.getSdtBinding().values()) {
                    for(String bnd : bindings) {
                        if(null != bnd) {
                            codeUsage.add(bnd);
                            if(codeUsageCount.containsKey(bnd)) {
                                codeUsageCount.put(bnd, Boolean.TRUE);
                            }
                        }
                    }
                }
            }
            String rbnd = bi.getReduceSdtBinding();
            if(null != rbnd) {
                codeUsage.add(rbnd);
                if(codeUsageCount.containsKey(rbnd)) {
                    codeUsageCount.put(rbnd, Boolean.TRUE);
                }
            }
        }
        for(Map.Entry<String, Boolean> item : codeUsageCount.entrySet()) {
            if(!item.getValue()) {
                Log.warn(String.format("Unused code block '%s'", item.getKey()));
            }
        }
        for(String name : codeUsage) {
            if(!codeUsageCount.containsKey(name)) {
                Log.error(String.format("Code block '%s' not defined", name));
                result = false;
            }
        }
        return result;
    }

    public int indexOf(String reduceTo, List<String> definition) {
        BnfItem i = new BnfItem(reduceTo, definition, null, null);
        return this.bnf.indexOf(i);
    }
}
