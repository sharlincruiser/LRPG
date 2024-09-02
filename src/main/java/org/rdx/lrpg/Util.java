package org.rdx.lrpg;

import java.util.Set;
import java.util.HashSet;

public class Util{
    public static Set<Lr1Item> setOf(Lr1Item first, Lr1Item ... other) {
        Set<Lr1Item> rst = new HashSet<>();
        rst.add(first);
        for(Lr1Item i : other) {
            rst.add(i);
        }
        return rst;
    }
}
