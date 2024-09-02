package test;

import java.util.*;
import java.util.stream.Collectors;

public abstract class BaseSynImpl implements Syn {

    protected abstract boolean atReduce(LrState[] body, String translationName);
    protected abstract boolean atShift(LrState prev, String translationName);
    protected abstract void cleanup();
    
    private final LinkedList<LrState> stack = new LinkedList<>();
    private final Map<String, String> parseErrors;
    private final Map<String, Integer> gsIndex;
    private final T[][] lrTable;
    private final int[] reduceSizeList; //sizes of reduce
    private final String[] reduceSymList; //symbol reduce to
    
    private List<String> message = new ArrayList<>();
    
    public BaseSynImpl() { 
        this.parseErrors = SynUtil.buildErrors();
        this.gsIndex = SynUtil.buildGsIndex();
        this.lrTable = SynUtil.buildLrTable();
        this.reduceSizeList = SynUtil.buildReduceSizeList();
        this.reduceSymList = SynUtil.buildReduceSymList();
    }
    
    @Override
    public List<String> getMessages() {
        return this.message;
    }

    @Override
    public void addMessage(String msg) {
        this.message.add(msg);
    }
    
    @Override
    public boolean parse(Lex lex) {
        //TODO
    }

    @Override
    public boolean compile(Lex lex) {
        //TODO
    }
}
