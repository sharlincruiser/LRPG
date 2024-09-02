package org.rdx.lrpg.impl;

import org.rdx.lrpg.*;

import java.util.*;
import java.util.stream.Collectors;

public class Lr1AlgoImpl extends BaseLrAlgoImpl {

    public Lr1AlgoImpl(Grammar grammar, LrFlags flags) {
        super(grammar, flags);
    }

    @Override
    public LR1Table buildLrTable(List<Set<Lr1Item>> lr1set) {
        List<String> gs = this.buildGrammarSymmolSet();
        LR1Table table = LR1Table.newInstance(gs, lr1set.size());
        String startSym = this.grammar.getBnf().get(0).getReduceTo();
        
        for(int i = 0; i < lr1set.size(); i++) {
            Set<Lr1Item> from = lr1set.get(i);
            Map<String, Set<Lr1Item>> groupByPoint = new HashMap<>();

            for(Lr1Item every : from) {
                if(null == every.getPoint()) {
                    if(startSym.equals(every.getReduceTo())) {
                        table.set("$",i,Trn.accept());
                    } else {
                        int prodIndex = this.grammar.indexOf(every.getReduceTo(),
                                                             every.getCore());
                        String translationName =  every.reduceTranslationName();
                        if(this.needGenerateReduceName(translationName)) {
                            translationName = this.replaceTranslationName(
                                translationName,
                                new StringBuilder("reduceN").append(prodIndex))
                                .toString();
                        }
                        table.set(every.getLookahead(), i, Trn.reduce(prodIndex, translationName));
                    }
                } else {
                    groupByPoint
                        .computeIfAbsent(every.getPoint(), x -> new HashSet<Lr1Item>())
                        .add(every);
                }
            }

            for(String key : groupByPoint.keySet()) {
                Set<Lr1Item> srcByPoint = groupByPoint.get(key);
                Set<Lr1Item> goal = this.goTo(srcByPoint, key);
                int j = lr1set.indexOf(goal);
                if(j < 0) {
                    Log.error(
                        String.format("Transition from %s:%d [%s]. Target not found for core [%s]",
                                      key,
                                      i,
                                      lrSetToStr(groupByPoint.get(key)),
                                      lrSetToStr(goal)));
                    return null;
                }
                Trn old = table.get(key, i);
                Trn tmp = null;
                if(this.grammar.getTerms().contains(key)) {
                    String translationName =  this.validateAndGetTranslation(srcByPoint);
                    if(this.needGenerateAnnotationName(translationName)) {
                        translationName = this.replaceTranslationName(
                            translationName,
                            new StringBuilder("atShift").append(i).append("to").append(j))
                            .toString();
                    }
                    tmp = Trn.shift(j, translationName, this.getPriority(srcByPoint));
                } else {
                    tmp = Trn.go(j);
                }
                if(this.validateTransitionConfilct(old, tmp, key, i)) {
                    table.set(key, i, tmp);
                }
            }
        }
        if(hasError) {
            return null;
        }
        return table;
    }
}    
    
