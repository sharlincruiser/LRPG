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
    private final VarName vFunc = new VarName("v");
    private final VarName vPair = new VarName("p");
    private final VarName vState = new VarName("s");
    private final Map<String, String> simVarTable = new HashMap<>();
    private final Map<String, String> classVarTable = new HashMap<>();
    private final LinkedList<String> varStack = new LinkedList<>();
    
    public LexGenerator(Builder builder) {
        this.kws = Collections.unmodifiableSet(builder.getKws());
        this.singleSign = Collections.unmodifiableSet(builder.getSingleSign());
        this.sClass = Collections.unmodifiableSet(builder.getSClass());
        this.lexDef = Collections.unmodifiableMap(builder.getLexDef());
        this.lexDefOrder = Collections.unmodifiableList(builder.getLexDefOrder());
        this.kwSubset = builder.getKwSubset();
    }
    
    // претенедент на основной метод. возвращает последовательность строк
    public List<SSA> generate() {
        List<SSA> sequence = new ArrayList<>();

        // преопределенные
        sequence.add(Code.ofSym(this.vFunc.newName(), "."));
        
        //functions
        for(String key : this.lexDefOrder) {
            if(!this.sClass.contains(key)) {
                for(String defItem : this.lexDef.get(key)) {
                    for(String item : this.splitDefinition(defItem)) {
                        this.handleDefinition(item, sequence);
                        if(this.varStack.size() > 1) {
                            String vn = this.vFunc.newName();
                            sequence.add(Code.or(vn,this.varStack.pop(),this.varStack.pop()));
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
                    sequence.add(Code.comment(key));
                    for(String item : this.splitDefinition(defItem)) {
                        sequence.addAll(this.handleTokenDefinition(key, item));
                    }
                }
            }
        }

        return sequence;
    }

    // процесс генерации подразумевает постепенную сборку SSA на верхушке стека.
    private List<SSA> handleTokenDefinition(String tname, String def) {
        //тут возможны последовательно наборы символов, символы, управляющие символы
        List<SSA> sequence = new ArrayList<>();
        LinkedList<SSA> stack = new LinkedList<>();
        
        String[] namei = def.split(" ");
        if(this.classVarTable.containsKey(namei[0])) {
            this.handleRecursiveTokenDefinition(tname, namei, stack);
        } else {
            this.handleNonRecursiveTokenDefinition(tname, namei, stack);
        }
        
        // тут видимо надо сгенерировать допуск
        while(!stack.isEmpty()) {
            SSA newSsa = stack.pop();
            if(!sequence.contains(newSsa)) {
                sequence.add(newSsa);
            } else {
                Log.warn("Ignore duplicate string " + newSsa.gen());
            }
        }
        return sequence;
    }

    private void handleNonRecursiveTokenDefinition(String tname,
                                                   String[] namei,
                                                   LinkedList<SSA> stack) {
        this.pushSymThanState(tname, namei[0], stack);
        for(int i = 1; i < namei.length; i++) {
            this.handleTokenDefinitionPart(i, namei, stack);
        }
    }

    private void handleRecursiveTokenDefinition(String tname,
                                                String[] namei,
                                                LinkedList<SSA> stack) {
        // тут смысл в том чтобы немного извернуться и не оставить на стеке не однозначного состояния
        // когда будут две не дополненные инструкции
        // надо отдельно обработать символ переходна в новое состояние из другого.
        // т.е. символ во второй позиции.
        // это конечно изврат. потому что возможно крайне ограниченное использование определений
        // но для практических целей на первое время должно хватить
        
        this.pushNewTr(namei[0], stack);
        this.handleTokenDefinitionPart(1, namei, stack);
        String sn = this.vState.newName();
        this.modifyTop(sn, stack);
        stack.push(Code.ofState(sn, tname));
        for(int i = 2; i < namei.length; i++) {
            this.handleTokenDefinitionPart(i, namei, stack);
        }
    }
    
    private void handleTokenDefinitionPart(int i, String[] namei,LinkedList<SSA> stack) {
        String n = namei[i];
        if("+".equals(n)) {
            this.pushOneOrMore(namei[i - 1], stack);
        } else if("*".equals(n)) {
            this.pushZeroOrMore(namei[i - 1], stack);
        } else if(".".equals(n)) {
            // будет учтен на следующем шаге...
        } else if(n.length() > 1 && !this.sClass.contains(n) && this.simVarTable.containsKey(n)) {
            this.pushPredefined(n, stack);
        } else if(this.sClass.contains(n)) {
            String sn = this.classVarTable.get(n);
            stack.push(Code.newTr(sn));
        } else {
            this.pushCertainSym(n, stack);
        }
    }
    
    
    private void handleDefinition(String item, List<SSA> sequence) {
        String vn = null;
        if(item.length() == 1) {
            vn = this.vFunc.newName();
            sequence.add(Code.ofSym(vn, item));
            this.simVarTable.put(item, vn);
            
        } else if(this.simVarTable.containsKey(item)) {
            vn = this.simVarTable.get(item);
            
        } else {
            //исходим из того что кроме диапазона символов пока что других операций не предусмотрено
            if(item.charAt(1) != '-') {
                throw new RuntimeException("Unsupported operation in " + item);
            }
            String a = String.valueOf(item.charAt(0));
            String b = String.valueOf(item.charAt(2));
            vn = this.vFunc.newName();
            sequence.add(Code.ofRange(vn, a, b));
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

    private void pushOneOrMore(String src, LinkedList<SSA> stack) {
        String itemName = this.simVarTable.get(src);
        SSA tmp = null;
        if(null == itemName) {
            itemName = this.vFunc.newName();
            this.simVarTable.put(src, itemName);
            tmp = Code.ofSym(itemName, src);
        }
        
        String pName = this.vPair.newName();
        String pName2 = this.vPair.newName();
        String pName3 = this.vPair.newName();
        String fName = this.vFunc.newName();
        
        this.modifyTop(pName, stack);
        stack.push(Code.ofList(pName, pName2, pName3));
        stack.push(Code.ofPair(pName3, fName, "bAccept"));
        stack.push(Code.not(fName, itemName));
        stack.push(Code.self(pName2, itemName));

        if(null != tmp) {
            stack.push(tmp);
        }
    }

    private void pushZeroOrMore(String src, LinkedList<SSA> stack) {
        String itemName = this.simVarTable.get(src);
        SSA tmp = null;
        if(null == itemName) {
            itemName = this.vFunc.newName();
            this.simVarTable.put(src, itemName);
            tmp = Code.ofSym(itemName, src);
        }

        String pName = this.vPair.newName();
        String pName2 = this.vPair.newName();
        
        this.modifyTop(pName, stack);
        stack.push(Code.ofList(pName, pName2, "zom"));
        stack.push(Code.ofPair(pName2, itemName, "accept"));
        if(null != tmp) {
            stack.push(tmp);
        }
    }

    
    private void pushCertainSym(String src, LinkedList<SSA> stack) {
        if(src.startsWith("\\")) {
            src = src.substring(1);
        }
        String itemName = this.simVarTable.get(src);
        if(null == itemName) {
            itemName = this.vFunc.newName();
            this.simVarTable.put(src, itemName);
        }
        this.modifyTop(itemName, stack);
        stack.push(Code.ofSym(itemName, src));
    }
    private void pushSymThanState(String sName, String in, LinkedList<SSA> stack) {
        String itemName = this.simVarTable.get(in);
        SSA tmp = null;
        if(null == itemName) {
            itemName = this.vFunc.newName();
            this.simVarTable.put(in, itemName);
            tmp = Code.ofSym(itemName, in);
        }
        
        String pName = this.vPair.newName();
        String sVar = this.vState.newName();
        
        stack.push(Code.start(pName));
        //this.modifyTop(sVar, stack);
        stack.push(Code.ofPair(pName, itemName, sVar));
        if(null != tmp) {
            stack.push(tmp);
        }
        this.classVarTable.put(sName, sVar);
        stack.push(Code.ofState(sVar, sName));
    }

    private void pushPredefined(String src, LinkedList<SSA> stack) {
        String itemName = this.simVarTable.get(src);
        String pName = this.vPair.newName();
        this.modifyTop(pName, stack);
        stack.push(Code.ofPair(pName, itemName));
    }

    private void pushNewTr(String cameFrom, LinkedList<SSA> stack) {
        String sn = this.classVarTable.get(cameFrom);
        String nt = this.vPair.newName();
        
        stack.push(Code.newTr(sn, nt));
        stack.push(Code.ofPair(nt, null, null));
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
        static SSA self(String varName, String arg1) {
            return unmodifiable(
                SSA.of("LexPair %s = LexPair.self(%s);", varName, arg1),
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
        static SSA ofList(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("List<LexPair> %s = LexPair.ofList(%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
    }
}
