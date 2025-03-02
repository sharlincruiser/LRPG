package org.rdx.lrpg;

import java.util.*;
import java.util.stream.Collectors;

// может показаться что это генерация регулярных выражений но нет.
// крайне ограниченно обрабытываются рекурсивные определения.
// буквально только один вариант - когда определение может начинаться как один токен
// а продолжаться по другому

public class LexGenerator {
    private final Set<String> kws;
    private final Set<String> singleSign;
    private final Set<String> sClass;
    private final List<String> lexDefOrder;
    private final Map<String, List<String>> lexDef;
    private final String kwSubset;
    private final List<String> commentDef;
    
    private final VarName vFunc = new VarName("v");
    private final VarName vPair = new VarName("p");
    private final VarName vState = new VarName("s");
    private final Map<String, String> simVarTable = new HashMap<>();
    private final Map<String, String> classVarTable = new HashMap<>();
    private final LinkedList<String> varStack = new LinkedList<>();

    private String tname;
    private List<SSA> sequence = new ArrayList<>();
    private List<SSA> functions = new ArrayList<>();
    
    public LexGenerator(Builder builder) {
        this.kws = Collections.unmodifiableSet(builder.getKws());
        this.singleSign = Collections.unmodifiableSet(builder.getSingleSign());
        this.sClass = Collections.unmodifiableSet(builder.getSClass());
        this.commentDef = builder.getLexDef().remove("COMMENT");
        builder.getLexDefOrder().remove("COMMENT");
        this.lexDef = Collections.unmodifiableMap(builder.getLexDef());
        this.lexDefOrder = Collections.unmodifiableList(builder.getLexDefOrder());
        this.kwSubset = builder.getKwSubset();
    }
    
    // претенедент на основной метод. возвращает последовательность строк
    public List<SSA> generate() {
        for(String key : this.lexDefOrder) {
            if(!this.sClass.contains(key)) { // функции определения символов и групп символов.
                for(String defItem : this.lexDef.get(key)) {
                    for(String item : this.splitDefinition(defItem)) {
                        this.handleDefinition(item);
                        if(this.varStack.size() > 1) {
                            String vn = this.vFunc.newName();
                            this.functions.add(Code
                                               .or(vn,this.varStack.pop(),this.varStack.pop())
                                               .comment(key));
                            this.varStack.push(vn);
                        }
                    }
                }
                this.simVarTable.put(key, this.varStack.pop());
                if(!this.varStack.isEmpty()) {
                    return null;
                }
            } else {
                for(String defItem : this.lexDef.get(key)) {
                    this.sequence.add(Code.comment(key));
                    for(String item : this.splitDefinition(defItem)) {
                        this.tname = key;
                        this.handleTokenDefinition(item);
                    }
                }
            }
        }

        List<SSA> result = new ArrayList<SSA>();
        result.addAll(this.functions);
        result.addAll(this.sequence);
        return result;
    }

    // процесс генерации подразумевает постепенную сборку SSA на верхушке стека.
    private void handleTokenDefinition(String def) {
        LinkedList<SSA> stack = new LinkedList<>();

        String[] namei = def.split(" ");
        String step0 = this.vPair.newName();
        if(this.classVarTable.containsKey(namei[0])) {
            stack.push(Code.newTr(null, step0));
        } else {
            stack.push(Code.start(step0));
        }

        stack.push(Code.ofPair(step0, null, null));
        this.scanTokenDefinitionParts(0, namei, stack);
        
        while(!stack.isEmpty()) {
            SSA newSsa = stack.pop();
            if(!this.sequence.contains(newSsa)) {
                this.sequence.add(newSsa);
            } else {
                Log.warn("Ignore duplicate string " + newSsa.gen());
            }
        }
    }

    private boolean isSymClassDefinition(String n) {
        return !this.sClass.contains(n)
            && this.lexDef.containsKey(n)
            && this.simVarTable.containsKey(n);
    }
    private boolean isModifierNext(int i, String[] namei) {
        if(i + 1 >= namei.length) {
            return false;
        }

        return "*".equals(namei[i + 1]) || "+".equals(namei[i + 1]);
    }
    private void scanTokenDefinitionParts(int i,String[] namei,LinkedList<SSA> stack) {
        String n = namei[i];
        Log.debug("Def " + n);
        boolean isDefinition = this.isSymClassDefinition(n);
        if("+".equals(n)) {
            this.pushOneOrMore(namei[i - 1], stack);
            
        } else if("*".equals(n)) {
            this.pushZeroOrMore(namei[i - 1], stack);
            
        } else if(".".equals(n)) {
            String pName = this.vPair.newName();
            this.modifyTop(pName, stack);
            stack.push(Code.ofPair(pName, "anySym").comment("any symbol"));
            
        } else if(n.charAt(0) == '[' && n.charAt(n.length() - 1) == ']') {
            this.scanGroup(n, stack);
            
        } else if(isDefinition) {
            this.pushPredefined(n, stack);
            
        } else if(this.sClass.contains(n)) {
            String sn = this.classVarTable.get(n);
            stack.push(Code.newTr(sn).comment(n));
            
        } else if(!isDefinition) {
            String itemName = this.functionGetOrNew(n, Code.ofSym(null, n));
            this.modifyTop(itemName, stack);

        } else if(this.classVarTable.containsKey(n)) {
            String sn = this.classVarTable.get(n);
            this.modifyTop(sn, stack);
            
        } else {
            Log.error("Shit happens");
            return;
        }
        i++;
        if(i >= namei.length) {
            return;
        }
        this.scanTokenDefinitionParts(i, namei, stack);
    }

    // TODO добавить диапазон - 
    private void scanGroup(String group,LinkedList<SSA> stack) {
        if(this.simVarTable.containsKey(group)) {
            this.modifyTop(this.simVarTable.get(group), stack);
            return;
        }

        String content = group.substring(1, group.length() - 1);
        int mode = 0;
        SSA pro = null; // символы входящие в группу. ? или ? итд
        SSA cons = null; // символы невходящие в группу !? и !? итд
        LinkedList<SSA> tmp = new LinkedList<>();

        for(int i = 0; i < content.length(); i++) {
            char n = content.charAt(i);
            if('^' == n) {
                mode = 1;
                pro = tmp.pop();
                continue;
            }
            String vn = this.vFunc.newName();
            SSA nssa = null;
            if(0 == mode) {
                nssa = Code.ofSym(vn, String.valueOf(n)).comment(group);
                tmp.push(nssa);
                this.functions.add(nssa);
                if(tmp.size() > 1) {
                    vn = this.vFunc.newName();
                    nssa = Code.or(vn,tmp.pop().getVarName(),tmp.pop().getVarName()).comment(group);
                    this.functions.add(nssa);
                    tmp.push(nssa);
                }
            } else {
                nssa = Code.not(vn, String.valueOf(n)).comment(group);
                tmp.push(nssa);
                this.functions.add(nssa);
                if(tmp.size() > 1) {
                    vn = this.vFunc.newName();
                    nssa = Code.and(vn,tmp.pop().getVarName(),tmp.pop().getVarName()).comment(group);
                    this.functions.add(nssa);
                    tmp.push(nssa);
                }
            }
        }
        if(0 == mode) {
            pro = tmp.pop();
        }
        if(1 == mode) {
            cons = tmp.pop();
        }
        
        if(null != cons && null != pro) {
            String groupFunctionName = this.vFunc.newName();
            this.modifyTop(groupFunctionName, stack);
            SSA ssa = Code
                .and(groupFunctionName, pro.getVarName(), cons.getVarName())
                .comment(group); 
            this.functions.add(ssa);
            this.simVarTable.put(group, groupFunctionName);
            
        } else if(null != cons) {
            this.modifyTop(cons.getVarName(), stack);
            this.simVarTable.put(group, cons.getVarName());
            
        } else {
            this.modifyTop(pro.getVarName(), stack);
            this.simVarTable.put(group, pro.getVarName());
        }
    }

    private void handleDefinition(String item) {
        // возможные комманды описания последовательности симвлов всегда идут слитно
        
        String vn = null;
        if(item.length() == 1) {
            vn = this.vFunc.newName();
            this.functions.add(Code.ofSym(vn, item));
            this.simVarTable.put(item, vn);
            
        } else if(item.length() == 2 && item.charAt(0) == '!') {
            vn = this.vFunc.newName();
            this.functions.add(Code.not(vn, String.valueOf(item.charAt(1))));
            
        } else if(this.simVarTable.containsKey(item)) {
            vn = this.simVarTable.get(item);
            
        } else if(item.length() == 3 && item.charAt(1) == '-'){
            String a = String.valueOf(item.charAt(0));
            String b = String.valueOf(item.charAt(2));
            vn = this.vFunc.newName();
            this.functions.add(Code.ofRange(vn, a, b));
            
        } else {
            throw new RuntimeException("Unsupported operation in '" + item + "'");
        }
        this.varStack.push(vn);
    }

    private List<String> splitDefinition(String definition) {
        int from = 0;

        List<String> result = new ArrayList<>();
        int step = 0;
        int stepOver = 1;
        
        int state = step;
        int i = 0;
        for(; i < definition.length(); i++) {
            char sym = definition.charAt(i);
            
            switch(state) {
            case 0: {
                if('\\' == sym) {
                    state = stepOver;
                    break;
                }
                if('|' == sym) {
                    result.add(definition.substring(from, i).trim());
                    from = i + 1;
                    break;
                }
            }
            case 1: state = step;
            }
        }
        result.add(definition.substring(from, i).trim());
        return result;
    }

    private String functionGetOrNew(String name, SSA definition) {
        String fName = this.simVarTable.get(name);
        if(null == fName) {
            fName = this.vFunc.newName();
            definition.setVarName(fName);
            this.functions.add(definition);
            this.simVarTable.put(name, fName);
        }
        return fName;
    }

    private void pushOneOrMore(String src, LinkedList<SSA> stack) {
        String itemName = this.functionGetOrNew(src, Code.ofSym(null, src));
        String pName = this.vPair.newName();
        String pName2 = this.vPair.newName();
        String pName3 = this.vPair.newName();
        String pName4 = this.vPair.newName();
        String fName = this.functionGetOrNew("!"+itemName, Code.not(null, itemName));
        String sName = this.vState.newName();
        
        this.modifyTop(pName4, stack);

        stack.push(Code.ofPair(pName3, fName, "bAccept").comment("+"));
        stack.push(Code.self(pName2, itemName).comment("+"));
        stack.push(Code.ofList(pName, pName2, pName3).comment("+"));
        
        stack.push(Code.ofState(sName, this.tname, pName));
        stack.push(Code.ofPair(pName4, itemName, sName).comment("+"));
        
    }

    private void pushZeroOrMore(String src, LinkedList<SSA> stack) {
        String itemName = this.functionGetOrNew(src, Code.ofSym(null, src));
        String pName = this.vPair.newName();
        String pName2 = this.vPair.newName();
        String pName3 = this.vPair.newName();
        String fName = this.functionGetOrNew("!"+itemName, Code.not(null, itemName));
        String sName = this.vState.newName();
        
        this.modifyTop(pName, stack);

        stack.push(Code.ofPair(pName3, fName, "bAccept").comment("*"));
        stack.push(Code.self(pName2, itemName).comment("*"));
        stack.push(Code.ofList(pName, pName2, pName3).comment("*"));
        stack.push(Code.ofState(sName, this.tname, pName));
    }

    private void pushPredefined(String src, LinkedList<SSA> stack) {
        String itemName = this.simVarTable.get(src);
        String pName = this.vPair.newName();
        this.modifyTop(pName, stack);
        stack.push(Code.ofPair(pName, itemName).comment(src + " predefined"));
    }

    private void pushNewTr(String cameFrom, LinkedList<SSA> stack) {
        String sn = this.classVarTable.get(cameFrom);
        //String nt = this.vPair.newName();
        
        stack.push(Code.newTr(sn, null).comment(cameFrom));
        //stack.push(Code.ofPair(nt, null, null).comment(cameFrom));
    }

    private void modifyTop(String var, LinkedList<SSA> stack) {
        SSA top = stack.peek();
        if(top.isModifiable()) {
            if(top.getArg1() == null) {
                top.setArg1(var);
            } else if(top.getArg2() == null) {
                top.setArg2(var);
            } // else ??
            return;
        }
        top = stack.pop();
        this.modifyTop(var, stack);
        stack.push(top);
    }

    private static class Code {
        static SSA unmodifiable(SSA src, String varName, String arg1, String arg2) {
            if(null != varName && null != arg1 && null != arg2) {
                src.unmodifiable();
            }
            return src;
        }
        static SSA unmodifiable(SSA src, String varName, String arg1) {
            if(null != varName && null != arg1) {
                src.unmodifiable();
            }
            return src;
        }
        static SSA comment(String cc) {
            return SSA.of("// %S;", cc, null, null).unmodifiable();
        }
        //function
        static SSA ofSym(String varName, String arg1) {
            if(arg1.equals("'")) {
                arg1 = "\\'";
            }
            return unmodifiable(
                SSA.of("LexFunction %s = LexFunction.ofSym('%s');", varName, arg1),
                varName,
                arg1);
        }
        static SSA not(String varName, String arg1) {
            return unmodifiable(
                SSA.of("LexFunction %s = LexFunction.not(%s);", varName, arg1),
                varName,
                arg1);
        }
       
        static SSA ofRange(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("LexFunction %s = LexFunction.ofRange('%s', '%s');", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
        static SSA or(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("LexFunction %s = LexFunction.or(%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
        static SSA and(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("LexFunction %s = LexFunction.and(%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }

        // pair
        static SSA self(String varName, String arg1) {
            return unmodifiable(
                SSA.of("LexPair %s = LexPair.self(%s);", varName, arg1),
                varName,
                arg1);
        }
        static SSA ofPair(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("LexPair %s = LexPair.of(%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
        static SSA ofPair(String varName, String arg1) {
            return SSA.of("LexPair %s = LexPair.of(%s, %s);", varName, arg1);
        }
        static SSA ofList(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("List<LexPair> %s = LexPair.ofList(%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
        static SSA ofList(String varName, String listArg) {
            return SSA.of("List<LexPair> %s = LexPair.ofList(%s);", varName, listArg).unmodifiable();
        }
        
        //state
        static SSA start(String varName) {
            if(null == varName) {
                return SSA.of("startState.add(%s);", varName);
            }
            return SSA.of("startState.add(%s);", varName).unmodifiable();
        }
        static SSA newTr(String varName) {
            return SSA.of("%s.addTr(%s);", varName);
        }
        static SSA newTr(String varName, String arg1) {
            return unmodifiable(
                SSA.of("%s.addTr(%s);", varName, arg1),
                varName,
                arg1);
        }
      
        static SSA ofState(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("LexState %s = stateBuilder.of(Type.%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
        static SSA ofState(String varName, String arg1) {
            return SSA.of("LexState %s = stateBuilder.of(Type.%s, %s);", varName, arg1);
        }
        
    }
}
