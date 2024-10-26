package org.rdx.lrpg.impl;

import org.rdx.lrpg.*;

import java.util.*;
import java.util.stream.Collectors;

public abstract class BaseLrAlgoImpl implements Algo {
    protected Grammar grammar;
    protected final LrFlags flags;
    protected boolean hasError = false;
    
    public BaseLrAlgoImpl(Grammar grammar, LrFlags flags) {
        this.grammar = grammar;
        this.flags = flags;
    }

    protected boolean needGenerateReduceName(String translationName) {
        return (!this.grammar.isAnnotated() || this.needGenerateAnnotationName(translationName))
            || (null == translationName && this.flags.isForcePtng());
    }

    protected boolean needGenerateAnnotationName(String translationName) {
        return null != translationName && '*' == translationName.charAt(0);
    }

    protected StringBuilder replaceTranslationName(String fullName, StringBuilder newName) {
        if(null == fullName) {
            return newName;
        }
        return newName.append(fullName.substring(1));
    }
                          
    private void buildFollowed(BnfItem bI, Lr1Item lr, Set<Lr1Item> outSet) {
        for(String la : this.grammar.findLr1FIRST(lr.getNextPoint(), lr.getLookahead())) {
            outSet.add(Lr1Item.of(bI, la));
        }
    }

    Set<Lr1Item> closure(Lr1Item src) {
        HashSet<Lr1Item> tmp = new HashSet<>();
        tmp.add(src);
        return this.closure(tmp);
    }
    
    Set<Lr1Item> closure(Set<Lr1Item> src) {
        Set<Lr1Item> newItems = src;

        while(true) {
            newItems = this.closureSingle(newItems);
            newItems.removeAll(src);
            if(newItems.isEmpty()) {
                return src;
            }
            if(Log.trace) {
                List<String> tmp = newItems.stream()
                    .map(Lr1Item::toString)
                    .collect(Collectors.toList());
                Log.trace(
                    String.format(
                        "\nRcall closure with %s",
                        String.join(";", tmp)));
            }
            src.addAll(newItems);
        }
    }

    private Set<Lr1Item> closureSingle(Set<Lr1Item> src) {
        if(null == src || src.isEmpty()) {
            return Collections.emptySet();
        }
         
        final Set<Lr1Item> newItems = new HashSet<>();
        for(Lr1Item i : src) {
            this.grammar.getBnf().stream()
                .filter(x -> x.isReduceTo(i.getPoint()))
                .forEach(x -> buildFollowed(x, i, newItems));
        }
        return newItems;
    }
    
    Set<Lr1Item> goTo(Set<Lr1Item> src, String sym) {
        return closure(src.stream()
                       .filter(x -> sym.equals(x.getPoint()))
                       .map(Lr1Item::goTo)
                       .filter(x -> null != x)
                       .collect(Collectors.toSet()));
    }

    @Override
    public List<Set<Lr1Item>> buildLrSet() {
        Set<Lr1Item> initial = this.closure(Lr1Item.of(this.grammar.getBnf().get(0)));
        List<Set<Lr1Item>> rst = new ArrayList<>();
        rst.add(initial);
        rst.addAll(this.buildLrSetItem(initial));

        int i = 1;
        while(i < rst.size()) {
            for(Set<Lr1Item> item : this.buildLrSetItem(rst.get(i))) {
                if(!rst.contains(item)) {
                    rst.add(item);
                }
            }
            i++;
        }
        return rst;
    }
    
    private List<Set<Lr1Item>> buildLrSetItem(Set<Lr1Item> src) {
        List<Set<Lr1Item>> rst = new ArrayList<>();
        Set<String> gs = src.stream().map(Lr1Item::getPoint).collect(Collectors.toSet());

        for(String sym : gs) {
            if(null == sym) {
                continue;
            }
            rst.add(this.goTo(src, sym));
        }
        return rst;
    }

    @Override
    public List<LR1Link> buildLrLinks(List<Set<Lr1Item>> lr1set) {
        List<LR1Link> links = new ArrayList<>();
        for(int i = 0; i < lr1set.size(); i++) {
            Set<Lr1Item> from = lr1set.get(i);
            for(int j = 0; j < lr1set.size(); j++) {
                Set<Lr1Item> to = lr1set.get(j);
                
                for(Lr1Item lri : from) {
                    String p = lri.getPoint();
                    if(to.contains(lri.goTo())) {
                        addLink(links, i, j, p);
                    }
                }
            }
        }
        return links;
    }

    private static void addLink(List<LR1Link> links, int from, int to, String on) {
        if(links.isEmpty()) {
            links.add(LR1Link.of(from, to, on));
            return;
        }

        int l = 0;
        for(; l < links.size(); l++) {
            LR1Link old = links.get(l);
            if(old.transitionEquals(from, to)) {
                break;
            }
        }
        if(links.size() == l) { //not found
            links.add(LR1Link.of(from, to, on));
            return;
        }
        LR1Link old = links.get(l);
        links.set(l, old.joinReason(on));
    }

    static String lrSetToStr(Set<Lr1Item> goal) {
        return String.join("; ",
                           goal.stream()
                           .map(Lr1Item::toString)
                           .collect(Collectors.toList()));
    }

    @Override
    public LR1Table tableCompactify(LR1Table src) {
        Map<String, List<Trn>> tbl = src.getTable();
        List<List<Trn>> values = new ArrayList<>(tbl.values());
        for(int r = 0; r < values.size(); r++) {
            List<Trn> row = values.get(r);
            boolean emptyRow = true;
            for(String k : tbl.keySet()) {
                if(null != tbl.get(k).get(r)) {
                    emptyRow = false;
                    break;
                }
            }
            if(emptyRow) {
                Log.info(String.format("[TC] Line %d is empty", r));
            }
            
            for(int i = 0; i < values.size(); i++) {
                if(r != i && row.equals(values.get(i))) {
                    Log.info(String.format("[TC] Has equals %d", i));
                }
            }
        }
        return src;
    }

    List<String> buildGrammarSymmolSet() {
        List<String> allTerms = new ArrayList<>(this.grammar.getTerms());
        allTerms.add("$");
        List<String> gs = new ArrayList<>(allTerms);
        gs.addAll(this.grammar.getNonTerm());
        String startSym = this.grammar.getBnf().get(0).getReduceTo();
        gs.remove(startSym);
        return gs;
    }

    protected OpPriority getPriority(Set<Lr1Item> srcByPoint) {
        for(Lr1Item item : srcByPoint) {
            OpPriority prio = item.pointPriority();
            if(null == prio) {
                continue;
            }
            return prio;
        }
        return null;
    }
    
    protected String validateAndGetTranslation(Set<Lr1Item> srcByPoint) {
        String translation = null;
        boolean first = true;
        Lr1Item firstNotNull = null;
        for(Lr1Item item : srcByPoint) {
            String trName = item.nextTranslationName();
            if(null == trName) {
                continue;
            }
            if(first) {
                translation = trName;
                firstNotNull = item;
                first = false;
                                
            } else if(Objects.equals(item.getPoint(), firstNotNull.getPoint())
                      && Objects.equals(item.getNextPoint(), firstNotNull.getNextPoint())
                      && !Objects.equals(translation, trName)) {
                Log.error(
                    String.format("Translation are not equals: '%s' '%s' %s != %s",
                                  item.toString(),
                                  firstNotNull.toString(),
                                  translation,
                                  trName));
                //srcByPoint.forEach(x -> Log.error(String.format("    %s", x.toFullString())));
                return null;
            }
        }
        return translation;
    }

    protected boolean validateTransitionConfilct(Trn oldT, Trn newT, String key, int i) {
        if(null == oldT) {
            return true;
        }
        String rGrm = oldT.toDot();
        String newGrm = newT.toDot();
        if(TrnType.REDUCE == oldT.getType()) {
            rGrm = this.grammar.getBnf().get(oldT.getValue()).toString();
        }
        if(TrnType.REDUCE == newT.getType()) {
            newGrm = this.grammar.getBnf().get(newT.getValue()).toString();
        }
        if(TrnType.REDUCE == oldT.getType() && TrnType.SHIFT == newT.getType()) {
            if(OpPriority.S == newT.getPriority()) {
                // priority shift over reduce
                Log.warn(
                    String.format("Action conflict '%s:%d oldT=%s new=%s'. Resolve as shift",
                                  key, i, rGrm, newGrm));
                return true; //overwrite reduce by shift

            } else {
                // in other cases reduce priority over shift
                Log.warn(
                    String.format("Action conflict '%s:%d oldT=%s new=%s'. Resolve as reduce",
                                  key, i, rGrm, newGrm));
                return false; //keep reduce
            }
        }
        if(TrnType.SHIFT == oldT.getType() && TrnType.REDUCE == newT.getType()) {
            if(OpPriority.S == newT.getPriority()) {
                // priority shift over reduce
                Log.warn(
                    String.format("Action conflict '%s:%d oldT=%s new=%s'. Resolve as shift",
                                  key, i, rGrm, newGrm));
                return false; //keep shift
            }
            //reduce priority over shift
            Log.warn(
                String.format("Action conflict '%s:%d oldT=%s new=%s'. Resolve as reduce",
                              key, i, rGrm, newGrm));
            return true; //overwrite shift by reduce
        }
        
        Log.error(
            String.format("Action conflict '%s:%d oldT=%s new=%s p={}' . Possible grammar is not LR/LALR(1)",
                          key, i, rGrm, newGrm, newT.getPriority()));
        this.hasError = true;
        return false;
    }
}
