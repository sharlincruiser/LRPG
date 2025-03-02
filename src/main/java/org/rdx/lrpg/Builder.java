package org.rdx.lrpg;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class Builder {
    private String reduceTo;
    private List<BnfItem> bnf = new ArrayList<>();
    private Set<String> terms = new HashSet<>();
    private Set<String> nonTerm;
    private Set<String> kws = new HashSet<>();
    private Set<String> singleSign = new HashSet<>();
    private Set<String> sClass = new HashSet<>();
    private Map<String, String> code = new HashMap<>();
    private Map<String, Integer> codeIndex = new HashMap<>();
    private List<String> lexDefOrder = new ArrayList<>();
    private Map<String, List<String>> lexDef = new HashMap<>();
    private String kwSubset;

    public String getKwSubset() {
        return this.kwSubset;
    }
    
    public String getReduceTo() {
        return this.reduceTo;
    }

    public List<BnfItem> getBnf() {
        return this.bnf;
    }

    public Set<String> getTerms() {
        return this.terms;
    }

    public Set<String> getNonTerm() {
        return this.nonTerm;
    }

    public Set<String> getKws() {
        return this.kws;
    }

    public Set<String> getSingleSign() {
        return this.singleSign;
    }

    public Set<String> getSClass() {
        return this.sClass;
    }

    public Map<String, String> getCode() {
        return this.code;
    }

    public Map<String, Integer> getCodeIndex() {
        return this.codeIndex;
    }

    public Map<String, List<String>> getLexDef() {
        return this.lexDef;
    }

    public List<String> getLexDefOrder() {
        return this.lexDefOrder;
    }
    
    public void addLexDef(String name, List<String> def) {
        List<String> exists = this.lexDef.get(name);
        if(null == exists) {
            exists = new ArrayList<String>();
            this.lexDef.put(name, exists);
            this.lexDefOrder.add(name);
        }
        exists.addAll(def);
    }
    public void addLexDef(String name, String def) {
         List<String> exists = this.lexDef.get(name);
        if(null == exists) {
            exists = new ArrayList<String>();
            this.lexDef.put(name, exists);
            this.lexDefOrder.add(name);
        }
        exists.add(def);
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
    
    public Builder kwSubset(String kwSubset) {
        this.kwSubset = kwSubset;
        return this;
    }
    
    public Grammar buildGrammar() {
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

    public LexGenerator buildLex() {
        if(!this.sClass.contains(this.kwSubset)) {
            Log.error(String.format("Incorrect keywords subset: %s", this.kwSubset));
            return null;
        }
        return new LexGenerator(this);
    }
}
