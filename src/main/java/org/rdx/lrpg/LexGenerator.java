package org.rdx.lrpg;

import java.util.*;
import java.util.stream.Collectors;

// может показаться что это генерация регулярных выражений но нет.
// крайне ограниченно обрабытываются рекурсивные определения.
// буквально только один вариант - когда определение может начинаться как один токен
// а продолжаться по другому. и всего два квантификатора

public class LexGenerator {
    private static final String EOL = "\n";
    private static final String funcPrefix = "v";
    private static final String pairPrefix = "p";
    private static final String statePrefix = "s";
    private static final Set<String> prefixes = new HashSet<>(
        Arrays.asList(funcPrefix, pairPrefix, statePrefix));
    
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
        List<String> tmpCommentDef = builder.getLexDef().remove("COMMENT");
        builder.getLexDefOrder().remove("COMMENT");
        if(tmpCommentDef != null && !tmpCommentDef.isEmpty()) {
            // TODO надо учитывать что оно может быть описано в нескольких строках
            this.commentDef = this.splitDefinition(
                tmpCommentDef.get(0).replaceAll("\\\\", ""));
        } else {
            this.commentDef = Collections.emptyList();
        }
        this.lexDef = Collections.unmodifiableMap(builder.getLexDef());
        this.lexDefOrder = Collections.unmodifiableList(builder.getLexDefOrder());
        this.kwSubset = builder.getKwSubset();
    }

    private boolean isValidVarName(String varName) {
        return null != varName && prefixes.contains(varName.charAt(0));
    }

    public List<String> getCommentDef() {
        return this.commentDef;
    }
    
    public boolean validate() {
        if(this.functions.contains(null)) {
            return false; // считаем что ошибка уже залогирована
        }

        Set<String> predefinedNames = new HashSet<>(
            Arrays.asList("space", "anySym", "zom"));
        Set<String> vars = this.functions.stream()
            .map(SSA::getVarName)
            .collect(Collectors.toSet());
        vars.addAll(predefinedNames);

        for(SSA item : this.sequence) {
            if(null == item) {
                return false; // считаем что ошибка уже залогирована
            }
            String generated = item.gen();
            if(null == item.getVarName()) {
                Log.error(String.format("Variable name not generated at %s", generated));
                this.total = false;
            }
            if(this.isValidVarName(item.getArg1())
               && !vars.contains(item.getArg1())
               && !this.sClass.contains(item.getArg1())) {
                Log.error(String.format("Variable %s not found in %s", item.getArg1(), generated));
                this.total = false;
            }
            if(this.isValidVarName(item.getArg2())
               && !vars.contains(item.getArg2())
               && !this.sClass.contains(item.getArg2())) {
                Log.error(String.format("Variable %s not found in %s", item.getArg2(), generated));
                this.total = false;
            }
            if(generated.contains("null")) {
                Log.error(String.format("%s was generated improperly", generated));
                this.total = false;
            }
            vars.add(item.getVarName());
        }

        vars.removeAll(predefinedNames);
        for(SSA item : this.sequence) {
            if(vars.isEmpty()) {
                break;
            }

            // + в некоторых случаях надо проверять varName
            
            if(vars.contains(item.getArg1())) {
                vars.remove(item.getArg1());
            }
            if(vars.contains(item.getArg2())) {
                vars.remove(item.getArg2());
            }
        }

        if(!vars.isEmpty()) {
            // TODO ну учитывается использование переменных в стартовом сотоянии. добавить
            for(String s : vars) {
                Log.warn(String.format("Variable %s generated but not used", s));
            }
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
        if(null != startSSA) {
            String lastState = this.findStartState(stack);
            if(null == lastState) {
                Log.error(String.format("Incorrect start state for %s", this.tname));
                this.total = false;
            }
            this.simVarTable.put(this.tname, lastState);
        }

        // если в утверждении последний символ - квантификатор
        // то ограничением служит следующий не попадающий под условия символ.
        // и его читать не надо. соотв. изменим последний переход на эпсилон.
        // иначе - добаляем переход в начальное состояние с чтением символа
        if(isQuantifier(namei[namei.length - 1])) {
            stack.peek().setPattern(Code.nrPattern);
        } else {
            stack.peek().setArg2(Code.startState);
        }
        
        while(!stack.isEmpty()) {
            SSA newSsa = stack.pop();
            if(!this.sequence.contains(newSsa)) {
                this.sequence.add(newSsa);
            } else {
                Log.warn("Ignore duplicate code " + newSsa.gen());
            }
        }
    }

    private boolean isSymClassDefinition(String n) {
        return this.lexDef.containsKey(n)
            && this.simVarTable.containsKey(n);
    }

    private static boolean isQuantifier(String x) {
        return x.length() == 1 && (x.charAt(0) == '*' || x.charAt(0) == '+');
    }
    private static boolean isNextQuantifier(String[] arr, int index) {
        if(index + 1 >= arr.length) {
            return false;
        }
        return isQuantifier(arr[index + 1]);
    }
        
    private void scanTokenDefinitionParts(int i,String[] namei,LinkedList<SSA> stack) {
        String n = namei[i];
        Log.debug("Def " + n);
        boolean isDefinition = this.isSymClassDefinition(n);
        String nxt = EOL;
        
        if("+".equals(n)) {
            if(i + 1 < namei.length) {
                nxt = namei[i + 1];
            }
            this.pushOneOrMore(namei[i - 1], nxt, stack);
            
        } else if("*".equals(n)) {
            if(i + 1 < namei.length) {
                nxt = namei[i + 1];
            }
            this.pushZeroOrMore(namei[i - 1], nxt, stack);
            
        } else if(n.charAt(0) == '[' && n.charAt(n.length() - 1) == ']') {
            String fg = this.buildGroup(n);
            if(!isNextQuantifier(namei, i)) {
                this.addStep(fg, stack, fg);
            }
            
        } else if(".".equals(n)) {
            if(!isNextQuantifier(namei, i)) {
                this.addStep("anySym", stack, "any symbol");
            }
            
        } else if(this.lexDef.containsKey(n) && this.simVarTable.containsKey(n)) {
            if(!isNextQuantifier(namei, i)) {
                this.addStep(n, stack, n + " predefined");
            } 
            
        } else if(!this.lexDef.containsKey(n) && !this.classVarTable.containsKey(n)) {
            if(!isNextQuantifier(namei, i)) {
                this.addStep(n, stack, n + " not def");
            }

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
    // TODO добавить возможность экранирования символов
    private String buildGroup(String group) {
        if(this.simVarTable.containsKey(group)) {
            return this.simVarTable.get(group);
        }

        String content = group.substring(1, group.length() - 1);
        int mode = 0;
        String pro = null; // символы входящие в группу. ? или ? итд
        String cons = null; // символы невходящие в группу !? и !? итд
        LinkedList<String> tmp = new LinkedList<>();

        for(int i = 0; i < content.length(); i++) {
            char n = content.charAt(i);
            String strN = String.valueOf(n);
            
            if('^' == n) {
                mode = 1;
                pro = tmp.pop();
                continue;
            }
            if(0 == mode) {
                tmp.push(
                    this.functionGetOrNew(n, Code.ofSym(null, strN).comment(group)));
                if(tmp.size() > 1) {
                    tmp.push(
                        this.newFunction(
                            Code.or(null, tmp.pop(), tmp.pop()).comment(group)));
                }
            } else {
                tmp.push(
                    this.notFunctionGetOrNew(strN, Code.ofSym(null, strN).comment(group)));
                if(tmp.size() > 1) {
                    tmp.push(
                        this.newFunction(
                            Code.and(null,tmp.pop(),tmp.pop()).comment(group)));
                }
            }
        }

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
        return groupFunctionName;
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

    // квантификаторы трактовать как:
    // описываемое количество символов до ограничителя
    // ограничителем является:
    // либо символ не описываемый опорным символом
    // либо символ идущий следующим после квантификатора(можетт быть концом строки)
    // подобное поведение лучше всего описывает ситуации когда квантификатор в середине выражения
    // и в конце.
    // т.е. надо учитывать и конец строки как конец сканирования и следующий символ явно заданный
    // так и условие вида - не описывается опорным символом или выражением

    private void pushOneOrMore(String src, String nxt, LinkedList<SSA> stack) {
        String one = this.vState.newName();
        SSA oneSsa = Code.ofState(one, this.tname).comment("+").addComment("oneSsa");
        SSA start = this.stepTo(src, one).comment("+").addComment("start");

        this.modifyTop(start.getVarName(), stack); // прицепимся к последнему состоянию

        stack.push(start);
        stack.push(oneSsa);
        this.pushZeroOrMore(src, nxt, stack, "+");
    }

    private void pushZeroOrMore(String src, String nxt, LinkedList<SSA> stack) {
        this.pushZeroOrMore(src, nxt, stack, "*");
    }
    private void pushZeroOrMore(String src, String nxt, LinkedList<SSA> stack, String cmt) {
        String sName = this.vState.newName();
        String doneStateName = this.vState.newName();
        SSA onePlus = Code.ofStateSelf(sName).comment(cmt).addComment("onePlus");
        SSA doneState = Code.epsilon(doneStateName, this.tname).comment(cmt).addComment("done");
        SSA repeat = this.stepTo(src, onePlus).comment(cmt).addComment("repeat");
        //ограничитель
        SSA done = this.stepTo(nxt, doneState).comment(cmt).addComment("done on next");
        SSA restrict = this.stepToNot(src, doneState).comment(cmt).addComment("done on prev");

        String lpName = this.vPair.newName();
        SSA lst = Code.ofList(lpName,
                              String.join(",",
                                          done.getVarName(),
                                          restrict.getVarName(),
                                          repeat.getVarName())).comment(cmt);
        this.modifyTop(lpName, stack); // прицепимся к последнему состоянию

        stack.push(lst);
        stack.push(repeat);
        stack.push(onePlus);
        stack.push(done);
        stack.push(restrict);
        stack.push(doneState);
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

    private void addStep(String on, LinkedList<SSA> stack, String cmt) {
        String newStateName = this.vState.newName();
        SSA state = Code.ofState(newStateName, this.tname).comment(cmt);
        SSA step = this.stepTo(on, newStateName).comment(cmt);
        this.modifyTop(step.getVarName(), stack);
        stack.push(step);
        stack.push(state);
    }

    private SSA stepTo(String on, SSA state) {
        return this.stepTo(on, state.getVarName());
    }
    private SSA stepTo(String on, String stateName) {
        String onFunc = this.functionGetOrNew(on, Code.ofSym(null, on));
        String pName = this.vPair.newName();
        return Code.ofPair(pName, onFunc, stateName);
    }
    private SSA stepToNot(String on, SSA state) {
        return this.stepToNot(on, state.getVarName());
    }
    private SSA stepToNot(String on, String stateName) {
        String notOnFunc = this.notFunctionGetOrNew(on, Code.not(null, on));
        String pName = this.vPair.newName();
        return Code.ofPair(pName, notOnFunc, stateName);
    }

    private String functionGetOrNew(char n, SSA definition) {
        if('.' == n) {
            return "anySym";
        }
        return this._functionGetOrNew(String.valueOf(n), definition);
    }
    private String functionGetOrNew(String name, SSA definition) {
        if(name.length() == 1 && '.' == name.charAt(0)) {
            return "anySym";
        }
        return this._functionGetOrNew(name, definition);
    }

    private String _functionGetOrNew(String name, SSA definition) {
        String fName = this.simVarTable.get(name);
        if(null != fName) {
            return fName;
        }
        
        if(null == definition.getVarName()) {
            fName = this.vFunc.newName();
            definition.setVarName(fName);
        } else {
            fName = definition.getVarName();
        }
        this.functions.add(definition);
        this.simVarTable.put(name, fName);

        return fName;
    }
    // inverse
    private String notFunctionGetOrNew(String name, SSA definition) {
        String onFunc = this.functionGetOrNew(name, definition);
        return this.functionGetOrNew("!" + onFunc, Code.not(null, onFunc));
    }

    private String newFunction(SSA f) {
        String vn = this.vFunc.newName();
        f.setVarName(vn);
        this.functions.add(f);
        return vn;
    }
    
    public String getKwSubset() {
        return this.kwSubset;
    }
    
    private static class Code {
        public static final String startState = "startState";
        public static final String nrPattern = "LexState %s = stateBuilder.acceptNr(Type.%s, startState);";
            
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
        static SSA unmodifiable(SSA src, String varName) {
            if(null != varName) {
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
            } else if(arg1.equals("\n")) {
                arg1 = "\\n";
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
                } else if(arg1.equals("\n")) {
                    arg1 = "\\n";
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
        static SSA ofPair(String varName, SSA arg1, SSA arg2) {
            return Code.ofPair(varName, arg1.getVarName(), arg2.getVarName());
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
        static SSA ofList(String varName, SSA arg1, SSA arg2) {
            return Code.ofList(varName, arg1.getVarName(), arg2.getVarName());
        }
        static SSA ofList(String varName, String arg1, String arg2) {
            return unmodifiable(
                SSA.of("List<LexPair> %s = LexPair.ofList(%s, %s);", varName, arg1, arg2),
                varName,
                arg1,
                arg2);
        }
        static SSA addList(SSA var, SSA arg1) {
            return addList(var.getVarName(), arg1.getVarName());
        }
        static SSA addList(String varName, String arg1) {
            return unmodifiable(
                SSA.of("%s.add(%s);", varName, arg1),
                varName,
                arg1);
        }
        static SSA ofList(String varName, String listArg) {
            // в этом случае проверка на использование провалится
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
        static SSA epsilon(String varName, String arg1) {
            return SSA.of("LexState %s = stateBuilder.acceptNr(Type.%s, %s);", varName, arg1);
        }

        static SSA ofStateSelf(String varName) {
            return unmodifiable(
                SSA.of("LexState %s = LexState.self();", varName),
                varName);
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
