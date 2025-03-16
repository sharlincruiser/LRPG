package org.rdx.lrpg;

import java.util.*;
import java.util.stream.Collectors;

// может показаться что это генерация регулярных выражений но нет.
// крайне ограниченно обрабытываются рекурсивные определения.
// буквально только один вариант - когда определение может начинаться как один токен
// а продолжаться по другому. и всего два квантификатора

public class LexGenerator {
    private static final String funcPrefix = "v";
    private static final String pairPrefix = "p";
    private static final String statePrefix = "s";
    
    private final Set<String> kws;
    private final Set<String> singleSign;
    private final Set<String> sClass;
    private final List<String> lexDefOrder;
    private final Map<String, List<String>> lexDef;
    private final String kwSubset;
    private final List<String> commentDef;
    
    private final VarName vFunc = new VarName(funcPrefix);
    private final VarName vPair = new VarName(pairPrefix);
    private final VarName vState = new VarName(statePrefix);
    private final Map<String, String> simVarTable = new HashMap<>();
    private final Map<String, String> classVarTable = new HashMap<>();
    private final LinkedList<String> varStack = new LinkedList<>();

    private boolean total = true;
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

    // TODO необходдима проверка корректности формирования SSA 
    public boolean validate() {
        if(this.functions.contains(null)) {
            return false; // считаем что ошибка уже залогирована
        }
        
        Set<String> vars = this.functions.stream()
            .map(SSA::getVarName)
            .collect(Collectors.toSet());
        vars.add("space");
        vars.add("anySym");
        vars.add("zom");
        
        for(SSA item : this.sequence) {
            if(null == item) {
                return false; // считаем что ошибка уже залогирована
            }
            if(item.getArg1() != null
               && !vars.contains(item.getArg1())
               && !this.sClass.contains(item.getArg1())) {
                Log.error(String.format("Variable %s not found in %s", item.getArg1(), item.gen()));
                this.total = false;
            }
            if(item.getArg2() != null
               && !vars.contains(item.getArg2())
               && !this.sClass.contains(item.getArg2())) {
                Log.error(String.format("Variable %s not found in %s", item.getArg2(), item.gen()));
                this.total = false;
            }
            vars.add(item.getVarName());
        }
        return this.total;
    }
    
    // претенедент на основной метод. возвращает последовательность строк
    public LexGenerator generate() {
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
                    Log.error(String.format("Function '%s' build fail", key));
                    this.total = false;
                    return this;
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
        return this;
    }
    
    public List<SSA> getCodeSequence() {
        if(!this.total) {
            return Collections.emptyList();
        }
        List<SSA> result = new ArrayList<SSA>();
        result.addAll(this.functions);
        result.addAll(this.sequence);
        this.functions.clear();
        this.sequence.clear();
        return result;
    }

    // не проработан вопрос генерации начала выражения.
    // в зависимости от того как оно начинается или продолжается
    // так же есть некая неоднозначность в продолжении ... потому как, что генерируется на каждом шаге - не всегда согласовано
    // т.е. важный вопрос - согласованность генерации.
    
    // процесс генерации подразумевает постепенную сборку SSA на верхушке стека.
    private void handleTokenDefinition(String def) {
        LinkedList<SSA> stack = new LinkedList<>();

        String[] namei = def.split(" ");
        int start = 0;
        SSA startSSA = null;
        if(this.sClass.contains(namei[0])) {
            if(!this.simVarTable.containsKey(namei[0])) {
                Log.error(String.format("Use undefined token in '%s'", def));
                this.total = false;
                return;
            }
            stack.push(Code.newTr(this.simVarTable.get(namei[0]), null));
            start = 1;
        } else {
            startSSA = Code.start(null);
            stack.push(startSSA);
        }

        this.scanTokenDefinitionParts(start, namei, stack);
        // и вот по окончании сборки ветки - надо добавить финальное состояни. оно же первое в новом
        // токене. и опять проблемы с односимвольными токенами.
        if(null != startSSA) {
            String lastState = this.findStartState(stack);
            if(null == lastState) {
                Log.error(String.format("Incorrect start state for %s", this.tname));
                this.total = false;
            }
            this.simVarTable.put(this.tname, lastState);
        }
        // при чтении последовательности символов, конец токена определяется как первый не подходящий символ.
        // но если например кавычки то последний подходящий.
        // в первом случае не надо читать последний не подходящий символ
        // во втором случае читать надо...
        // т.е. читать надо только в случае сохранения состояния. т.е. на переходе в себя. нет так нельзя потому что в этом случае токен из единственного символа не прочитается
        
        // но на переходе в другое состояние... этот переход должен быть эпсилон.
        // почему нельзя сделать это при переходе? он же осуществляется? - потому что решение об окончании токена принимается не внутри состояния.
        // переход в принятие должен быть эпсилон?
        
        String endState = this.vState.newName();
        this.modifyTop(endState, stack);
        sequence.add(Code.end(endState, this.tname));
        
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
        return this.lexDef.containsKey(n)
            && this.simVarTable.containsKey(n);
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

        } else if(this.lexDef.containsKey(n) && this.simVarTable.containsKey(n)) {
            this.pushPredefined(n, stack);
            
        } else if(!this.lexDef.containsKey(n) && !this.classVarTable.containsKey(n)) {
            this.pushNotDefined(n, stack);

        } else if(this.classVarTable.containsKey(n)) {
            String sn = this.classVarTable.get(n);
            this.modifyTop(sn, stack);
            
        } else {
            Log.error("Shit happens");
            this.total = false;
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
        String pro = null; // символы входящие в группу. ? или ? итд
        String cons = null; // символы невходящие в группу !? и !? итд
        LinkedList<String> tmp = new LinkedList<>();

        for(int i = 0; i < content.length(); i++) {
            char n = content.charAt(i);
            if('^' == n) {
                mode = 1;
                pro = tmp.pop();
                continue;
            }
            if(0 == mode) {
                String name = this.orSpecial(n, Code.ofSym(null, String.valueOf(n)).comment(group));
                tmp.push(name);
                if(tmp.size() > 1) {
                    String vn = this.vFunc.newName();
                    this.functions.add(Code.or(vn, tmp.pop(), tmp.pop()).comment(group));
                    tmp.push(vn);
                }
            } else {
                String element = String.valueOf(n);
                String name = this.functionGetOrNew("!"+element,
                                                    Code.not(null, element).comment(group));
                tmp.push(name);
                if(tmp.size() > 1) {
                    String vn = this.vFunc.newName();
                    this.functions.add(Code.and(vn,tmp.pop(),tmp.pop()).comment(group));
                    tmp.push(vn);
                }
            }
        }
        // нужна проверка что стек содержит только один элемент
        // в ином случае мы собираем что то не то
        if(0 == mode) {
            pro = tmp.pop();
        }
        if(1 == mode) {
            cons = tmp.pop();
        }
        String groupFunctionName = null;
        if(null != cons && null != pro) {
            groupFunctionName = this.vFunc.newName();
            this.functions.add(
                Code
                .and(groupFunctionName, pro, cons)
                .comment(group));
            
        } else if(null != cons) {
            groupFunctionName = cons;
            
        } else {
            groupFunctionName = pro;
        }
        this.simVarTable.put(group, groupFunctionName);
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
            Log.error("Unsupported operation in '" + item + "'");
            this.total = false;
            return;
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
        String itemName = this.functionGetOrNew(src, Code.ofSym(null, src).comment("+"));
        String pName = this.vPair.newName();
        String pName2 = this.vPair.newName();
        String pName3 = this.vPair.newName();
        String fName = this.functionGetOrNew("!"+itemName, Code.not(null, itemName).comment("+"));
            
        this.newStateOrExists(stack, pName, "+");

        stack.push(Code.ofList(pName, pName2, pName3).comment("+"));
        stack.push(Code.ofPair(pName3, fName, null).comment("+")); 
        stack.push(Code.self(pName2, itemName).comment("+"));
    }

    private void pushZeroOrMore(String src, LinkedList<SSA> stack) {
        String itemName = this.functionGetOrNew(src, Code.ofSym(null, src).comment("*"));
        String pName = this.vPair.newName();
        String pName2 = this.vPair.newName();
        String pName3 = this.vPair.newName();
        String fName = this.functionGetOrNew("!"+itemName, Code.not(null, itemName).comment("*"));
        
        this.newStateOrExists(stack, pName, "*");

        stack.push(Code.ofList(pName, pName2, pName3).comment("*"));
        stack.push(Code.self(pName2, itemName).comment("*"));        
        stack.push(Code.ofPair(pName3, fName, null).comment("*"));
    }

    private void pushPredefined(String src, LinkedList<SSA> stack) {
        String cmt = src + " predefined";
        String itemName = this.simVarTable.get(src);
        this.pushStateOnPair(stack, cmt);
        String pName = this.vPair.newName();
        this.modifyTop(pName, stack);
        stack.push(Code.ofPair(pName, itemName).comment(cmt));
    }

    private void pushStateOnPair(LinkedList<SSA> stack, String cmt) {
        if(stack.peek().getPattern().startsWith("LexPair")) {
            String sName = this.vState.newName();
            this.modifyTop(sName, stack);
            stack.push(Code.ofState(sName, this.tname).comment(cmt));
        }
    }

    private void newStateOrExists(LinkedList<SSA> stack, String link, String cmt) {
        String sName = null;
        
        if(stack.peek().getPattern().startsWith("LexState")) {
            sName = stack.peek().getVarName();
        } else {
            sName = this.vState.newName();
            stack.push(Code.ofState(sName, this.tname, link).comment(cmt));
        }
        
        this.modifyTop(sName, stack);
    }

    // обработка единичного символа
    private void pushNotDefined(String src, LinkedList<SSA> stack) {
        String cmt = src + " not def";
        if(stack.peek().getPattern().startsWith("startState")) {
            cmt += " at start";
            String pName = this.vPair.newName();
            this.modifyTop(pName, stack);
            stack.push(Code.ofPair(pName, null).comment(cmt));
            String itemName = this.functionGetOrNew(src, Code.ofSym(null, src).comment(cmt));
            this.modifyTop(itemName, stack);            
        } else {
            String pName = this.vPair.newName();
            this.newStateOrExists(stack, pName, cmt);
            String itemName = this.functionGetOrNew(src, Code.ofSym(null, src).comment(cmt));
            stack.push(Code.ofPair(pName, itemName).comment(cmt));
        }
    }

    private void modifyTop(String var, LinkedList<SSA> stack) {
        SSA top = stack.peek();
        if(top.isModifiable()) {
            if(top.getVarName() == null) {
                top.setVarName(var);
            } else if(top.getArg1() == null) {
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

    private String findStartState(LinkedList<SSA> stack) {
        for(SSA src : stack) {
            String tmp = src.getVarName();
            if(null != tmp && tmp.startsWith(this.vState.getPrefix())) {
                return tmp;
            }
        }
        return null;
    }

    // private String findLastState(LinkedList<SSA> stack) {
    //     for(SSA src : stack) {
    //         String tmp = src.getVarName();
    //         if(null != tmp && tmp.startsWith(this.vState.getPrefix())) {
    //             return tmp;
    //         }
    //     }
    //     return null;
    // }

    //выбор между специальными символами и просттыми
    private String orSpecial(char n, SSA newSsa) {
        if('.' == n) {
            return "anySym";
        }

        return this.functionGetOrNew(String.valueOf(n), newSsa);
    }

    // на самом деле name это символ или набор символов описывающий функцию распознавания
    private String functionGetOrNew(String name, SSA definition) {
        String fName = this.simVarTable.get(name);
        if(null == fName) {
            if(null == definition.getVarName()) {
                fName = this.vFunc.newName();
                definition.setVarName(fName);
            } else {
                fName = definition.getVarName();
            }
            this.functions.add(definition);
            this.simVarTable.put(name, fName);
        }
        return fName;
    }
    
    public String getKwSubset() {
        return this.kwSubset;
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
            if(arg1.length() == 1) {
                if(arg1.equals("'")) {
                    arg1 = "\\'";
                }
                return unmodifiable(
                    SSA.of("LexFunction %s = LexFunction.notSym('%s');", varName, arg1),
                    varName,
                    arg1);
            }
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
            if(null != varName && !varName.startsWith(funcPrefix)) {
                Log.error(
                    String.format("Impossible init start state with %s. Only pair possible",
                                  varName));
                return null;
            }
            return SSA.of("startState.add(%s);", varName).unmodifiable();
        }
        static SSA newTr(String varName) {
            if(null != varName && !varName.startsWith(funcPrefix)) {
                Log.error(
                    String.format("Impossible init new transition with %s. Only state possible",
                                  varName));
                return null;
            }
            return SSA.of("%s.addTr(%s);", varName);
        }
        static SSA newTr(String varName, String arg1) {
            if(null != varName && !varName.startsWith(statePrefix)) {
                Log.error(
                    String.format("Impossible init new transition with %s. Only state possible",
                                  varName));
                return null;
            }
            if(null != arg1 && !varName.startsWith(pairPrefix)) {
                Log.error(
                    String.format("Impossible init new transition with %s. Only pair possible",
                                  arg1));
                return null;
            }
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
        
        static SSA end(String varName, String arg1) {
            if(null == varName) {
                return SSA.of("startState.add(%s);", varName);
            }
            return unmodifiable(
                SSA.of("LexState %s = stateBuilder.acceptNr(Type.%s, startState);",varName, arg1),
                varName,
                arg1);
        }
        
    }
}
