package org.rdx.lrpg;

import org.rdx.lrpg.impl.*;

import java.util.*;

public interface Algo {
    List<Set<Lr1Item>> buildLrSet();
    LR1Table buildLrTable(List<Set<Lr1Item>> lr1set);
    LR1Table tableCompactify(LR1Table src);
    List<LR1Link> buildLrLinks(List<Set<Lr1Item>> lr1set);
        
    public static Algo lr1(Grammar g, LrFlags flags) {
        return new Lr1AlgoImpl(g, flags);
    }

    public static Algo lalr1(Grammar g, LrFlags flags) {
        return new Lalr1AlgoImpl(g, flags);
    }
}
