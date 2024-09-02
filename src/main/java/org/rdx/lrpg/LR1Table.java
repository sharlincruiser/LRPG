package org.rdx.lrpg;

import java.util.*;

public class LR1Table {
    private static List<Trn> fillList(int size) {
        List<Trn> lst = new ArrayList<Trn>(size);
        for(int i = 0; i < size; i++) {
            lst.add(null);
        }
        return lst;
    }
    
    public static LR1Table newInstance(List<String> gs, int size) {
        if(0 == size) {
            Log.error("Inapropriate size");
        }
        final Map<String, List<Trn>> tmp = new HashMap<>();
        gs.forEach(x -> tmp.put(x, fillList(size)));
        return new LR1Table(tmp, gs, size);
    }
    
    private final Map<String, List<Trn>> table;
    private final List<String> order;
    private final int size;

    public int getSize() {
        return this.size;
    }
    
    private LR1Table(Map<String, List<Trn>> table, List<String> order, int size) {
        this.table = table;
        this.order = order;
        this.size  = size;
	}

    public void set(String token, int state, Trn value) {
        Log.debug(String.format("Setup %s:%d = %s %s",
                                token,
                                state,
                                value.toString(),
                                value.getSdtName()));
        this.table.get(token).set(state, value);
    }

    public Trn get(String token, int state) {
        return this.table.get(token).get(state);
    }

    public Map<String, List<Trn>> getTable() {
        return this.table;
    }

    public List<String> getOrder() {
        return this.order;
    }
}
