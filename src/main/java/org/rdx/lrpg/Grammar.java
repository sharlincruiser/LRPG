package org.rdx.lrpg;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class Grammar {
    private final List<BnfItem> bnf;
    private final Set<String> terms;
    private final Set<String> nonTerm;
    private final Set<String> kws;
    private final Set<String> singleSign;
    private final Set<String> sClass;
    private final Map<String, String> comments;
    private final Map<String, String> code;
    private final Map<String, Integer> codeIndex;
    private final boolean annotated;
  
    private Grammar(Builder builder) {
        this.bnf = Collections.unmodifiableList(builder.bnf);
        this.terms = Collections.unmodifiableSet(builder.terms);
        this.nonTerm = Collections.unmodifiableSet(builder.nonTerm);
        this.kws = Collections.unmodifiableSet(builder.kws);
        this.singleSign = Collections.unmodifiableSet(builder.singleSign);
        this.sClass = Collections.unmodifiableSet(builder.sClass);
        this.comments = Collections.unmodifiableMap(builder.comments);
        this.code = Collections.unmodifiableMap(builder.code);
        this.codeIndex = Collections.unmodifiableMap(builder.codeIndex);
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
    
    public String getComment(String key) {
        return this.comments.get(key);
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
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String reduceTo;
        private List<BnfItem> bnf = new ArrayList<>();
        private Set<String> terms = new HashSet<>();
        private Set<String> nonTerm;
        private Set<String> kws = new HashSet<>();
        private Set<String> singleSign = new HashSet<>();
        private Set<String> sClass = new HashSet<>();
        private Map<String, String> comments = new HashMap<>();
        private Map<String, String> code = new HashMap<>();
        private Map<String, Integer> codeIndex = new HashMap<>();

        public void addComment(String key, String value) {
            if(this.comments.containsKey(key)) {
                Log.error(String.format("Duplicate comment label name %s", key));
                return;
            }
            this.comments.put(key, value);
        }

        public void addCode(String key, String value) {
            if(this.code.containsKey(key)) {
                Log.error(String.format("Duplicate code label name %s", key));
                return;
            }
            this.code.put(key, value);
        }
        
        public void keyword(String kw) {
            this.kws.add(kw);
        }

        public void single(String kw) {
            this.singleSign.add(kw);
        }

        public Builder sym(String reduceTo) {
            this.reduceTo = reduceTo;
            return this;
        }

        public Builder symClass(String sc) {
            this.sClass.add(sc);
            return this;
        }

        public Builder mean(AnnotatedProduction ap) {
            this.bnf.add(BnfItem.of(this.reduceTo, ap));
            return this;
        }
        
        public Grammar build() {
            this.nonTerm = this.bnf.stream()
                .map(BnfItem::getReduceTo)
                .collect(Collectors.toSet());
            for(BnfItem form : this.bnf) {
                for(String def : form.getDefinition()) {
                    if(!nonTerm.contains(def)) {
                        this.terms.add(def);
                    }
                }
            }
            int index = 0;
            for(String sdtName : this.code.keySet()) {
                this.codeIndex.put(sdtName, Integer.valueOf(index++));
            }
            
            Grammar ng = new Grammar(this);
            //operation priority
            for(BnfItem item : ng.getBnf()) {
                Map<String, OpPriority> pb = item.getPriorityBinding();
                if(null == pb || pb.isEmpty()) {
                    continue;
                }

                Set<String> safeKeySet = new HashSet<>(pb.keySet());
                for(String x : safeKeySet) {
                    if(!ng.getNonTerm().contains(x)) {
                        continue;
                    }
                    List<String> definition = item.getDefinition().subList(
                        0,
                        item.getDefinition().indexOf(x));
                    
                    OpPriority tmp = pb.remove(x);
                    for(String nk : ng.findFIRST(x)) {
                        //Log.info(String.format("%s first %s", x, nk)); //debug
                        pb.put(nk, tmp);

                        // for each prod might have lookahead = x
                        for(BnfItem item2 : ng.getBnf()) {
                            if(item2.isReduceTo(item.getReduceTo())
                               && item2.getDefinition().equals(definition)) {
                                item2.getPriorityBinding().put(nk, tmp);
                            }
                        }
                    }
                }
            }
            return ng;
        }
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

    public static Builder load(String filename) {
        if(! new File(filename).exists()) {
            Log.info(String.format("%s not found", filename));
            return null;
        }

        int lineConunter = 1;
        Builder bld = Grammar.builder();
        String left = null;
        StringBuilder codeBody = null;
        String codeName = null;
        GScanMode mode = GScanMode.MAIN;
        
        try (InputStream in = new FileInputStream(filename);
             InputStreamReader isr = new InputStreamReader(in);
             BufferedReader reader = new BufferedReader(isr)) {
            String ln = reader.readLine();
            while(null != ln) {
                int startComment = ln.indexOf("##");
                if(ln.trim().isEmpty() || 0 == startComment) { // first ## comment line
                    ln = reader.readLine();
                    lineConunter++;
                    continue;
                }
                if(startComment > 0) {
                    ln = ln.substring(0, startComment);
                }
                
                switch(mode) {
                case MAIN: {
                    if(ln.startsWith("~code:")) {
                        mode = GScanMode.CODE;
                        codeName = ln.substring(6).trim();
                        break;
                    } else if(ln.startsWith("~comment:")) {
                        int nameEnd = ln.indexOf(" ", 9);
                        String name = ln.substring(9, nameEnd);
                        String value = ln.substring(nameEnd);
                        bld.addComment(name, value);
                        break;
                    }
                    
                    ln = ln.trim();
                    if(ln.startsWith("KEYWORDS")) {
                        int eqOff = ln.indexOf("=");
                        Arrays.stream(ln.substring(eqOff + 1).trim().split(" ")).forEach(bld::keyword);
                        break;
                    }
                    if(ln.startsWith("SINGLE")) {
                        int eqOff = ln.indexOf("=");
                        Arrays.stream(ln.substring(eqOff + 1).trim().split(" ")).forEach(bld::single);
                        break;
                    }

                    if(ln.startsWith("CLASS")) {
                        int eqOff = ln.indexOf("=");
                        Arrays.stream(ln.substring(eqOff + 1).trim().split(" ")).forEach(bld::symClass);
                        break;
                    }
                
                    String[] kw = ln.split("::=");
                    String right = null;
                    if(kw.length == 2) {
                        left = kw[0].trim();
                        right = kw[1].trim();
                    } else if(kw.length == 1) {
                        right = kw[0].trim();
                    } else {
                        Log.error(String.format("Error at line %d", lineConunter));
                        return null;
                    }

                    for(String item : right.split("\\|")) {
                        item = item.trim();
                        if(item.isEmpty()) {
                            continue;
                        }
                        AnnotatedProduction ap = AnnotatedProduction.of(item);
                        if(null == ap) {
                            return null;
                        }
                        bld.sym(left).mean(ap);
                    }
                    break;
                }
                case CODE: {
                    if(ln.startsWith("~code: end")) {
                        bld.addCode(codeName, codeBody.toString());
                        codeBody = null;
                        codeBody = null;
                        mode = GScanMode.MAIN;
                        break;
                    }
                    if(ln.startsWith("~code:")) {
                        Log.error(String.format("Code block '%s' not ended properly", codeName));
                        return null;
                    }
                    if(null != codeBody) {
                        codeBody.append('\n').append(ln);
                    } else {
                        codeBody = new StringBuilder(ln);
                    }
                }
                }
                    
                ln = reader.readLine();
                lineConunter++;
            }
        } catch(Exception exc) {
            Log.error(String.format("Error at line %d", lineConunter));
            exc.printStackTrace();
            return null;
        }

        return bld;
    }
}
