package test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class Translator extends BaseSynImpl {
    private static final Logger LOG = LoggerFactory.getLogger(Translator.class);

    private final LrState[] tmp = new LrState[1];
    private final Map<String, SDTFunc> sdtList;
    
    public Translator() {
        super();
        this.sdtList = buildSDT();
    }

    @Override
    protected boolean atShift(LrState prev, String translationName) {
        if(!this.sdtList.containsKey(translationName)) {
            return false;
        }
        this.tmp[0] = prev;
        return this.sdtList.get(translationName).call(this.tmp);
    }

    @Override
    protected boolean atReduce(LrState[] body, String translationName) {
       if(!this.sdtList.containsKey(translationName)) {
            return false;
        }
       return this.sdtList.get(translationName).call(body);
    }
    
    private Map<String, SDTFunc> buildSDT() {
        Map<String, SDTFunc> tmp = new HashMap<>(126);
        tmp.put("reduceN1", this::reduceN1);  // [ S -> S full_sentence ]
        tmp.put("reduceN10", this::reduceN10);  // [ case_sentence -> case bool_block ]
        tmp.put("reduceN100", this::reduceN100);  // [ Val -> access ]
        tmp.put("reduceN101", this::reduceN101);  // [ Val -> tuple ]
        tmp.put("reduceN102", this::reduceN102);  // [ Val -> null ]
        tmp.put("reduceN103", this::reduceN103);  // [ Val -> const ]
        tmp.put("reduceN104", this::reduceN104);  // [ call -> ID ( arglist ) ]
        tmp.put("reduceN105", this::reduceN105);  // [ call -> ID ( ) ]
        tmp.put("reduceN106", this::reduceN106);  // [ arglist -> Val ]
        tmp.put("reduceN107", this::reduceN107);  // [ arglist -> arglist , Val ]
        tmp.put("reduceN108", this::reduceN108);  // [ tuple -> [ arglist ] ]
        tmp.put("reduceN109", this::reduceN109);  // [ eval_block -> { local_eval_list } ]
        tmp.put("reduceN110", this::reduceN110);  // [ build_block -> { build_assign_list } ]
        tmp.put("reduceN111", this::reduceN111);  // [ bool_block -> { bool_sentence } ]
        tmp.put("reduceN112", this::reduceN112);  // [ eb_list -> id_list eval_block ]
        tmp.put("reduceN113", this::reduceN113);  // [ eb_list -> eval_block ]
        tmp.put("reduceN114", this::reduceN114);  // [ eb_list -> id_list ]
        tmp.put("reduceN115", this::reduceN115);  // [ id_list -> ID ]
        tmp.put("reduceN116", this::reduceN116);  // [ id_list -> id_list , ID ]
        tmp.put("reduceN117", this::reduceN117);  // [ access -> @ . set_access ]
        tmp.put("reduceN118", this::reduceN118);  // [ access -> ID @ . set_access ]
        tmp.put("reduceN119", this::reduceN119);  // [ set_access -> ID ]
        tmp.put("reduceN11", this::reduceN11);  // [ case_sentence -> case ID ]
        tmp.put("reduceN120", this::reduceN120);  // [ set_access -> set_access . ID ]
        tmp.put("reduceN121", this::reduceN121);  // [ if_eval_sentence -> if_eval ]
        tmp.put("reduceN122", this::reduceN122);  // [ if_eval_sentence -> if_eval eval_sentence ]
        tmp.put("reduceN123", this::reduceN123);  // [ if_eval -> Val ]
        tmp.put("reduceN124", this::reduceN124);  // [ if_eval -> local_assign ]
        tmp.put("reduceN125", this::reduceN125);  // [ if_eval_block -> { if_eval_sentence } ]
        tmp.put("reduceN12", this::reduceN12);  // [ each_sentence -> each eval_block ]
        tmp.put("reduceN13", this::reduceN13);  // [ each_sentence -> each ID ]
        tmp.put("reduceN14", this::reduceN14);  // [ send_sentence -> build_sentence send id_list ]
        tmp.put("reduceN15", this::reduceN15);  // [ pipe_sentence -> main_sentence main_sentence ]
        tmp.put("reduceN16", this::reduceN16);  // [ pipe_sentence -> main_sentence pipe_sentence ]
        tmp.put("reduceN17", this::reduceN17);  // [ row_sentence -> row eb_list ]
        tmp.put("reduceN18", this::reduceN18);  // [ do_sentence -> send_sentence ]
        tmp.put("reduceN19", this::reduceN19);  // [ do_sentence -> eval_sentence send_sentence ]
        tmp.put("reduceN2", this::reduceN2);  // [ S -> full_sentence ]
        tmp.put("reduceN20", this::reduceN20);  // [ case_do_sentence -> case_sentence do_sentence ]
        tmp.put("reduceN21", this::reduceN21);  // [ elt_sentence -> each_sentence case_sentence ]
        tmp.put("reduceN22", this::reduceN22);  // [ elt_sentence -> case_sentence each_sentence ]
        tmp.put("reduceN23", this::reduceN23);  // [ elt_sentence -> each_sentence ]
        tmp.put("reduceN24", this::reduceN24);  // [ chain_sentence -> elt_sentence ]
        tmp.put("reduceN25", this::reduceN25);  // [ chain_sentence -> elt_sentence chain_sentence ]
        tmp.put("reduceN26", this::reduceN26);  // [ each_do_sentence -> chain_sentence do_sentence ]
        tmp.put("reduceN27", this::reduceN27);  // [ r_row_sequence -> row_sentence ]
        tmp.put("reduceN28", this::reduceN28);  // [ r_row_sequence -> row_sentence r_row_sequence ]
        tmp.put("reduceN29", this::reduceN29);  // [ table_core_sentence -> r_row_sequence ]
        tmp.put("reduceN30", this::reduceN30);  // [ table_core_sentence -> chain_sentence r_row_sequence ]
        tmp.put("reduceN31", this::reduceN31);  // [ table_sentence -> table_core_sentence append ]
        tmp.put("reduceN32", this::reduceN32);  // [ table_sentence -> table_core_sentence merge table_sentence ]
        tmp.put("reduceN33", this::reduceN33);  // [ main_sentence -> each_do_sentence ]
        tmp.put("reduceN34", this::reduceN34);  // [ main_sentence -> case_do_sentence ]
        tmp.put("reduceN35", this::reduceN35);  // [ main_sentence -> do_sentence ]
        tmp.put("reduceN36", this::reduceN36);  // [ exit_sentence -> main_sentence exit ]
        tmp.put("reduceN37", this::reduceN37);  // [ exit_sentence -> case_sentence exit ]
        tmp.put("reduceN38", this::reduceN38);  // [ answer_tail -> eval_sentence build_sentence answer ]
        tmp.put("reduceN39", this::reduceN39);  // [ answer_tail -> build_sentence answer ]
        tmp.put("reduceN3", this::reduceN3);  // [ full_sentence -> exit_sentence ]
        tmp.put("reduceN40", this::reduceN40);  // [ answer_sentence -> main_sentence answer_tail ]
        tmp.put("reduceN41", this::reduceN41);  // [ answer_sentence -> main_sentence answer ]
        tmp.put("reduceN42", this::reduceN42);  // [ answer_sentence -> pipe_sentence answer_tail ]
        tmp.put("reduceN43", this::reduceN43);  // [ answer_sentence -> pipe_sentence answer ]
        tmp.put("reduceN44", this::reduceN44);  // [ answer_sentence -> case_sentence answer_tail ]
        tmp.put("reduceN45", this::reduceN45);  // [ answer_sentence -> chain_sentence answer ]
        tmp.put("reduceN46", this::reduceN46);  // [ answer_sentence -> chain_sentence answer_tail ]
        tmp.put("reduceN47", this::reduceN47);  // [ answer_sentence -> answer_tail ]
        tmp.put("reduceN48", this::reduceN48);  // [ done_sentence -> main_sentence done ]
        tmp.put("reduceN49", this::reduceN49);  // [ done_sentence -> pipe_sentence done ]
        tmp.put("reduceN4", this::reduceN4);  // [ full_sentence -> done_sentence ]
        tmp.put("reduceN5", this::reduceN5);  // [ full_sentence -> answer_sentence ]
        tmp.put("reduceN50", this::reduceN50);  // [ java_sentence -> java JBLOCK ]
        tmp.put("reduceN51", this::reduceN51);  // [ right_part -> eval eval_block ]
        tmp.put("reduceN52", this::reduceN52);  // [ right_part -> case bool_block ]
        tmp.put("reduceN53", this::reduceN53);  // [ global_assign -> ID = right_part ]
        tmp.put("reduceN54", this::reduceN54);  // [ global_assign -> ID = table_sentence ]
        tmp.put("reduceN55", this::reduceN55);  // [ global_assign -> ID = java_sentence ]
        tmp.put("reduceN56", this::reduceN56);  // [ global_assign -> ID = build_sentence ]
        tmp.put("reduceN57", this::reduceN57);  // [ local_assign -> ID = eval_sentence done ]
        tmp.put("reduceN58", this::reduceN58);  // [ local_assign -> ID = Val ]
        tmp.put("reduceN59", this::reduceN59);  // [ local_assign -> ID = ifBlock ]
        tmp.put("reduceN6", this::reduceN6);  // [ full_sentence -> global_assign ]
        tmp.put("reduceN60", this::reduceN60);  // [ local_assign -> ID = table_sentence ]
        tmp.put("reduceN61", this::reduceN61);  // [ local_eval -> local_assign ]
        tmp.put("reduceN62", this::reduceN62);  // [ local_eval -> ifBlock ]
        tmp.put("reduceN63", this::reduceN63);  // [ local_eval -> call ]
        tmp.put("reduceN64", this::reduceN64);  // [ local_eval -> Val ]
        tmp.put("reduceN65", this::reduceN65);  // [ local_eval_list -> local_eval_list local_eval ]
        tmp.put("reduceN66", this::reduceN66);  // [ local_eval_list -> local_eval ]
        tmp.put("reduceN67", this::reduceN67);  // [ build_assign -> set_access = Val ]
        tmp.put("reduceN68", this::reduceN68);  // [ build_assign -> set_access = ifBlock ]
        tmp.put("reduceN69", this::reduceN69);  // [ build_assign -> set_access = table_sentence ]
        tmp.put("reduceN70", this::reduceN70);  // [ build_assign -> ID set_access ]
        tmp.put("reduceN71", this::reduceN71);  // [ build_assign_list -> build_assign_list build_assign ]
        tmp.put("reduceN72", this::reduceN72);  // [ build_assign_list -> build_assign ]
        tmp.put("reduceN73", this::reduceN73);  // [ ifBlock -> if ( bool_sentence ) thenBlock ]
        tmp.put("reduceN74", this::reduceN74);  // [ bool_sentence_a -> bool_value ]
        tmp.put("reduceN75", this::reduceN75);  // [ bool_sentence_a -> bool_value logic bool_value ]
        tmp.put("reduceN76", this::reduceN76);  // [ bool_sentence_a -> ulogic bool_value ]
        tmp.put("reduceN77", this::reduceN77);  // [ bool_sentence_a -> ( bool_sentence_a ) ]
        tmp.put("reduceN78", this::reduceN78);  // [ bool_sentence -> bool_sentence_a ]
        tmp.put("reduceN79", this::reduceN79);  // [ bool_sentence -> bool_sentence logic bool_sentence ]
        tmp.put("reduceN7", this::reduceN7);  // [ build_sentence -> body ID build_block ]
        tmp.put("reduceN80", this::reduceN80);  // [ bool_sentence -> ulogic bool_sentence ]
        tmp.put("reduceN81", this::reduceN81);  // [ bool_sentence -> ( bool_sentence ) ]
        tmp.put("reduceN82", this::reduceN82);  // [ bool_value -> call ]
        tmp.put("reduceN83", this::reduceN83);  // [ bool_value -> const ]
        tmp.put("reduceN84", this::reduceN84);  // [ const -> true ]
        tmp.put("reduceN85", this::reduceN85);  // [ const -> false ]
        tmp.put("reduceN86", this::reduceN86);  // [ logic -> and ]
        tmp.put("reduceN87", this::reduceN87);  // [ logic -> or ]
        tmp.put("reduceN88", this::reduceN88);  // [ logic -> = ]
        tmp.put("reduceN89", this::reduceN89);  // [ logic -> in ]
        tmp.put("reduceN8", this::reduceN8);  // [ build_sentence -> body ID ]
        tmp.put("reduceN9", this::reduceN9);  // [ eval_sentence -> eval eb_list ]
        tmp.put("reduceN90", this::reduceN90);  // [ ulogic -> not ]
        tmp.put("reduceN91", this::reduceN91);  // [ thenBlock -> if_eval_block ]
        tmp.put("reduceN92", this::reduceN92);  // [ thenBlock -> if_eval_block elseBlock ]
        tmp.put("reduceN93", this::reduceN93);  // [ elseBlock -> else if_eval_block ]
        tmp.put("reduceN94", this::reduceN94);  // [ elseBlock -> else ifBlock ]
        tmp.put("reduceN95", this::reduceN95);  // [ Val -> ID ]
        tmp.put("reduceN96", this::reduceN96);  // [ Val -> STR ]
        tmp.put("reduceN97", this::reduceN97);  // [ Val -> FLOAT ]
        tmp.put("reduceN98", this::reduceN98);  // [ Val -> NUM ]
        tmp.put("reduceN99", this::reduceN99);  // [ Val -> call ]
        tmp.put("zBlockBegin", this::zBlockBegin);  // {
        tmp.put("zMarkElseBlock", this::zMarkElseBlock);  // else
        tmp.put("zSetBodyGen", this::zSetBodyGen);  // ID
        return tmp;
 }
    
    private boolean reduceN1(LrState[] body) { // [ S -> S full_sentence ]  
        return true;
    }
    private boolean reduceN10(LrState[] body) { // [ case_sentence -> case bool_block ]  
        return true;
    }
    private boolean reduceN100(LrState[] body) { // [ Val -> access ]  
        return true;
    }
    private boolean reduceN101(LrState[] body) { // [ Val -> tuple ]  
        return true;
    }
    private boolean reduceN102(LrState[] body) { // [ Val -> null ]  
        return true;
    }
    private boolean reduceN103(LrState[] body) { // [ Val -> const ]  
        return true;
    }
    private boolean reduceN104(LrState[] body) { // [ call -> ID ( arglist ) ]   ##reduceFuncCall
        String funcName = body[0].getSymbol();
        if(!FRep.has(funcName)) {
            this.addMessage("Function '" + funcName + "' not defined");
            this.dumpEnStack();
            return false;
        }
        List<EvalNode> args = new ArrayList<>(5);
        String auxSym = this.auxStack.pop();
        while(!"&&".equals(auxSym)) {
            args.add(this.enStack.pop());
            auxSym = this.auxStack.pop();
        }
        Collections.reverse(args);
        EvalNode call = FRep.build(funcName, args);
        if(null == call) {
            this.addMessage(new StringBuilder("Parse error: Function '")
                            .append(funcName)
                            .append("' call with wrong argument amount ")
                            .append(args.toString())
                            .toString());
            return false;
        }
        if(!call.checkTypes()) {
            this.addMessage(new StringBuilder("Parse error: Function '")
                            .append(funcName)
                            .append("' call with wrong argument types")
                            .toString());
            this.dumpEnStack();
            return false;
        }
        this.enStack.push(call);
        return true;
    }
    private boolean reduceN105(LrState[] body) { // [ call -> ID ( ) ]   ##reduceProcCall
        String funcName = body[0].getSymbol();
        if(!FRep.has(funcName)) {
            this.addMessage("Function '" + funcName + "' not defined");
            this.dumpEnStack();
            return false;
        }
        // EvalNode call = FRep.build(funcName, args);
        return true;
    }
    private boolean reduceN106(LrState[] body) { // [ arglist -> Val ]   ##argListBegin
        this.idListBegin(body);
        return true;
    }
    private boolean reduceN107(LrState[] body) { // [ arglist -> arglist , Val ]   ##argListAppend
        this.auxStack.push(body[0].getSymbol());
        return true;
    }
    private boolean reduceN108(LrState[] body) { // [ tuple -> [ arglist ] ]   ##reduceTuple
        List<EvalNode> args = new ArrayList<>(5);
        String auxSym = this.auxStack.pop();
        while(!"&&".equals(auxSym)) {
            EvalNode item = this.enStack.pop();
            if(item.returnType() == Collection.class) {
                this.addMessage("Tuple cannot contain tuple");
                return false;
            }
            args.add(item);
            auxSym = this.auxStack.pop();
        }
        Collections.reverse(args);
        this.enStack.push(TupleEvalNodeImpl.instanceOf(args));
        return true;
    }
    private boolean reduceN109(LrState[] body) { // [ eval_block -> { local_eval_list } ]   ##reduceToBlockEvalRet
        this.reduceToBlockEval();
        this.compileTimeContext.dropScope();
        return true;
    }
    private boolean reduceN110(LrState[] body) { // [ build_block -> { build_assign_list } ]   ##reduceToBlockEvalRet
        this.reduceToBlockEval();
        this.compileTimeContext.dropScope();
        return true;
    }
    private boolean reduceN111(LrState[] body) { // [ bool_block -> { bool_sentence } ]   ##reduceToBoolBlock
        this.reduceToBlockEval();
        if(Boolean.class != this.enStack.peekFirst().returnType()) {
            this.addMessage("Evaluation block must return a boolean value");
            this.dumpEnStack();
            return false;
        }
        this.compileTimeContext.dropScope();
        return true;
    }
    private boolean reduceN112(LrState[] body) { // [ eb_list -> id_list eval_block ]  
        return true;
    }
    private boolean reduceN113(LrState[] body) { // [ eb_list -> eval_block ]  
        return true;
    }
    private boolean reduceN114(LrState[] body) { // [ eb_list -> id_list ]   ##rIdListAsEbList
        List<String> eBlockNames = this.popAuxIdList();
        List<EvalNode> steps = this.loadNodesByName(eBlockNames);
        if(null == steps) {
            return false;
        }
        this.enStack.push(BlockEvalNodeImpl.instanceOf(steps));
        return true;
    }
    private boolean reduceN115(LrState[] body) { // [ id_list -> ID ]   ##idListBegin
        this.auxStack.push("&&");
        this.auxStack.push(body[0].getSymbol());
        return true;
    }
    private boolean reduceN116(LrState[] body) { // [ id_list -> id_list , ID ]   ##idListAppend
        this.auxStack.push(body[0].getSymbol());
        return true;
    }
    private boolean reduceN117(LrState[] body) { // [ access -> @ . set_access ]   ##pushAccReferenceRet
        this.pushAccess();
        return true;
    }
    private boolean reduceN118(LrState[] body) { // [ access -> ID @ . set_access ]   ##pushAccessSpecialCall
        String funcName = body[0].getSymbol();
        if("listOf".equals(funcName)) {
            this.enStack.push(
                 AccessListEvalNodeImpl.instanceOf(
                     this.popAuxIdList()));
            return true;
        }
        this.addMessage("Action '" + funcName + "' not defined");
        this.dumpEnStack();
        return false;
    }
    private boolean reduceN119(LrState[] body) { // [ set_access -> ID ]   ##setAccessBegin
        this.auxStack.push("&&");
        this.auxStack.push(body[0].getSymbol());
        return true;
    }
    private boolean reduceN11(LrState[] body) { // [ case_sentence -> case ID ]   ##reduceCaseId
        EvalNode expression = NodeRepo.get(body[1].getSymbol());
        if(null == expression) {
            this.addMessage("Case block '" + body[1] + "' not found");
            return false;
        }
        if(Boolean.class != expression.returnType()) {
            this.addMessage("Incompatible types: Required 'Boolean' provided "
                            + expression.returnType().getSimpleName());
            this.dumpEnStack();
            return false;
        }
        //this.enStack.push(StackMark.INSTANCE);
        this.enStack.push(expression);
        return true;
    }
    private boolean reduceN120(LrState[] body) { // [ set_access -> set_access . ID ]   ##setAccessAppend
        this.auxStack.push(body[0].getSymbol());
        return true;
    }
    private boolean reduceN121(LrState[] body) { // [ if_eval_sentence -> if_eval ]  
        return true;
    }
    private boolean reduceN122(LrState[] body) { // [ if_eval_sentence -> if_eval eval_sentence ]  
        return true;
    }
    private boolean reduceN123(LrState[] body) { // [ if_eval -> Val ]  
        return true;
    }
    private boolean reduceN124(LrState[] body) { // [ if_eval -> local_assign ]  
        return true;
    }
    private boolean reduceN125(LrState[] body) { // [ if_eval_block -> { if_eval_sentence } ]   ##reduceToBlockEvalRet
        this.reduceToBlockEval();
        this.compileTimeContext.dropScope();
        return true;
    }
    private boolean reduceN12(LrState[] body) { // [ each_sentence -> each eval_block ]   ##checkThatReturnList
        EvalNode top = this.enStack.peekFirst();
        if(top.returnType() != List.class) {
            this.addMessage("Required 'List' provided "
                            + top.returnType().getSimpleName());
            this.dumpEnStack();
            return false;
        }
        this.markTop(1, StackMark.INSTANCE);
        return true;
    }
    private boolean reduceN13(LrState[] body) { // [ each_sentence -> each ID ]   ##eachIdAsSentence
        String id = body[0].getSymbol();
        EvalNode tmp = NodeRepo.get(id);
        if(null == tmp) {
            this.addMessage("Eval block '" + id + "'not defined");
            return false;
        }
        if(List.class != tmp.returnType()) {
            this.addMessage("Incompatible types: Required 'List' provided "
                            + tmp.returnType().getSimpleName());
            this.dumpEnStack();
            return false;
        }
        this.enStack.push(StackMark.INSTANCE);
        this.enStack.push(tmp);
        return true;
    }
    private boolean reduceN14(LrState[] body) { // [ send_sentence -> build_sentence send id_list ]   ##buildAndSend
        String name = body[0].getSymbol();
        // наличие соединений можно проверить тлько в рантайме
        this.enStack.push(
            AssignEvalNodeImpl.instanceOf(
                name,
                SendEvalNodeImpl.instanceOf(
                    this.enStack.pop(),
                    this.popAuxIdList())));
        return true;
    }
    private boolean reduceN15(LrState[] body) { // [ pipe_sentence -> main_sentence main_sentence ]  
        return true;
    }
    private boolean reduceN16(LrState[] body) { // [ pipe_sentence -> main_sentence pipe_sentence ]  
        return true;
    }
    private boolean reduceN17(LrState[] body) { // [ row_sentence -> row eb_list ]  
        return true;
    }
    private boolean reduceN18(LrState[] body) { // [ do_sentence -> send_sentence ]  
        return true;
    }
    private boolean reduceN19(LrState[] body) { // [ do_sentence -> eval_sentence send_sentence ]  
        return true;
    }
    private boolean reduceN2(LrState[] body) { // [ S -> full_sentence ]  
        return true;
    }
    private boolean reduceN20(LrState[] body) { // [ case_do_sentence -> case_sentence do_sentence ]   ##caseDoSentence
        EvalNode tmp = this.enStack.pop();
        this.enStack.push(IfEvalNodeImpl.instanceOf(this.enStack.pop(), tmp, null));
        return true;
    }
    private boolean reduceN21(LrState[] body) { // [ elt_sentence -> each_sentence case_sentence ]  
        return true;
    }
    private boolean reduceN22(LrState[] body) { // [ elt_sentence -> case_sentence each_sentence ]  
        return true;
    }
    private boolean reduceN23(LrState[] body) { // [ elt_sentence -> each_sentence ]  
        return true;
    }
    private boolean reduceN24(LrState[] body) { // [ chain_sentence -> elt_sentence ]  
        return true;
    }
    private boolean reduceN25(LrState[] body) { // [ chain_sentence -> elt_sentence chain_sentence ]  
        return true;
    }
    private boolean reduceN26(LrState[] body) { // [ each_do_sentence -> chain_sentence do_sentence ]  
        return true;
    }
    private boolean reduceN27(LrState[] body) { // [ r_row_sequence -> row_sentence ]  
        return true;
    }
    private boolean reduceN28(LrState[] body) { // [ r_row_sequence -> row_sentence r_row_sequence ]  
        return true;
    }
    private boolean reduceN29(LrState[] body) { // [ table_core_sentence -> r_row_sequence ]   ##rSeqAsTableCore
        List<EvalNode> tmp = this.popBlockEval().stream()
            .map(RowEvalNodeImpl::instanceOf)
            .collect(Collectors.toList());
        this.enStack.push(TableEvalNodeImpl.instanceOf(tmp));
        return true;
    }
    private boolean reduceN30(LrState[] body) { // [ table_core_sentence -> chain_sentence r_row_sequence ]   ##appendRSeqToTableCore
        List<EvalNode> tmp = this.popBlockEval().stream()
            .map(RowEvalNodeImpl::instanceOf)
            .collect(Collectors.toList());
        EvalNode condition = this.enStack.pop();
        this.enStack.push(
            TableJoinEvalNodeImpl.instanceOf(
                EachEvalNodeImpl.instanceOf(
                    condition,
                    TableEvalNodeImpl.instanceOf(tmp))));
        return true;
    }
    private boolean reduceN31(LrState[] body) { // [ table_sentence -> table_core_sentence append ]  
        return true;
    }
    private boolean reduceN32(LrState[] body) { // [ table_sentence -> table_core_sentence merge table_sentence ]   ##tableMerge
        this.enStack.push(
            TableMergeEvalNodeImpl.instanceOf(
                this.enStack.pop(),
                this.enStack.pop()));
        return true;
    }
    private boolean reduceN33(LrState[] body) { // [ main_sentence -> each_do_sentence ]  
        return true;
    }
    private boolean reduceN34(LrState[] body) { // [ main_sentence -> case_do_sentence ]  
        return true;
    }
    private boolean reduceN35(LrState[] body) { // [ main_sentence -> do_sentence ]  
        return true;
    }
    private boolean reduceN36(LrState[] body) { // [ exit_sentence -> main_sentence exit ]  
        return true;
    }
    private boolean reduceN37(LrState[] body) { // [ exit_sentence -> case_sentence exit ]  
        return true;
    }
    private boolean reduceN38(LrState[] body) { // [ answer_tail -> eval_sentence build_sentence answer ]  
        return true;
    }
    private boolean reduceN39(LrState[] body) { // [ answer_tail -> build_sentence answer ]  
        return true;
    }
    private boolean reduceN3(LrState[] body) { // [ full_sentence -> exit_sentence ]   ##fullAsExit
        List<EvalNode> block = this.popBlockEval();
        EvalNode condition = block.remove(0);
        block.add(ExitEvalNodeImpl.INSTANCE);
        this.enStack.push(
            IfEvalNodeImpl.instanceOf(
                condition,
                BlockEvalNodeImpl.instanceOf(block),
                null));
        return true;
    }
    private boolean reduceN40(LrState[] body) { // [ answer_sentence -> main_sentence answer_tail ]  
        return true;
    }
    private boolean reduceN41(LrState[] body) { // [ answer_sentence -> main_sentence answer ]  
        return true;
    }
    private boolean reduceN42(LrState[] body) { // [ answer_sentence -> pipe_sentence answer_tail ]  
        return true;
    }
    private boolean reduceN43(LrState[] body) { // [ answer_sentence -> pipe_sentence answer ]  
        return true;
    }
    private boolean reduceN44(LrState[] body) { // [ answer_sentence -> case_sentence answer_tail ]  
        return true;
    }
    private boolean reduceN45(LrState[] body) { // [ answer_sentence -> chain_sentence answer ]  
        return true;
    }
    private boolean reduceN46(LrState[] body) { // [ answer_sentence -> chain_sentence answer_tail ]  
        return true;
    }
    private boolean reduceN47(LrState[] body) { // [ answer_sentence -> answer_tail ]  
        return true;
    }
    private boolean reduceN48(LrState[] body) { // [ done_sentence -> main_sentence done ]  
        return true;
    }
    private boolean reduceN49(LrState[] body) { // [ done_sentence -> pipe_sentence done ]  
        return true;
    }
    private boolean reduceN4(LrState[] body) { // [ full_sentence -> done_sentence ]   ##fullAsDone
        return true;
    }
    private boolean reduceN5(LrState[] body) { // [ full_sentence -> answer_sentence ]  
        return true;
    }
    private boolean reduceN50(LrState[] body) { // [ java_sentence -> java JBLOCK ]   ##javaSentence
        //this.enStack.push(JavaNodeImpl.instanceOf(body[0].getSymbol()));
        return true;
    }
    private boolean reduceN51(LrState[] body) { // [ right_part -> eval eval_block ]  
        return true;
    }
    private boolean reduceN52(LrState[] body) { // [ right_part -> case bool_block ]  
        return true;
    }
    private boolean reduceN53(LrState[] body) { // [ global_assign -> ID = right_part ]   ##idAssignRigthPartFin
        EvalNode func = this.enStack.pop();
        String name = body[0].getSymbol();
        if("immediate".equals(this.auxStack.peekFirst())) {
            EvalNode tmp = AssignEvalNodeImpl.instanceOf(name, func);
            this.enStack.push(tmp);
            this.compileTimeContext.put(name, tmp);
            this.auxStack.pop();
        } else {
            NodeRepo.registerBlock(name, func);
            this.compileTimeContext.put(name, func);
        }
        return true;
    }
    private boolean reduceN54(LrState[] body) { // [ global_assign -> ID = table_sentence ]   ##pushAssignRet
        return this.pushAssign(body);
    }
    private boolean reduceN55(LrState[] body) { // [ global_assign -> ID = java_sentence ]   ##registerNamedBlock
        this.registerBlock(body);
        return true;
    }
    private boolean reduceN56(LrState[] body) { // [ global_assign -> ID = build_sentence ]   ##registerNamedBlock
        this.registerBlock(body);
        return true;
    }
    private boolean reduceN57(LrState[] body) { // [ local_assign -> ID = eval_sentence done ]   ##pushAssignRet
        return this.pushAssign(body);
    }
    private boolean reduceN58(LrState[] body) { // [ local_assign -> ID = Val ]   ##pushAssignRet
        return this.pushAssign(body);
    }
    private boolean reduceN59(LrState[] body) { // [ local_assign -> ID = ifBlock ]   ##pushAssignRet
        return this.pushAssign(body);
    }
    private boolean reduceN6(LrState[] body) { // [ full_sentence -> global_assign ]  
        return true;
    }
    private boolean reduceN60(LrState[] body) { // [ local_assign -> ID = table_sentence ]   ##pushAssignRet
        return this.pushAssign(body);
    }
    private boolean reduceN61(LrState[] body) { // [ local_eval -> local_assign ]  
        return true;
    }
    private boolean reduceN62(LrState[] body) { // [ local_eval -> ifBlock ]  
        return true;
    }
    private boolean reduceN63(LrState[] body) { // [ local_eval -> call ]  
        return true;
    }
    private boolean reduceN64(LrState[] body) { // [ local_eval -> Val ]  
        return true;
    }
    private boolean reduceN65(LrState[] body) { // [ local_eval_list -> local_eval_list local_eval ]  
        return true;
    }
    private boolean reduceN66(LrState[] body) { // [ local_eval_list -> local_eval ]  
        return true;
    }
    private boolean reduceN67(LrState[] body) { // [ build_assign -> set_access = Val ]   ##bodyAppendFieldRet
        return this.bodyAppendField();
    }
    private boolean reduceN68(LrState[] body) { // [ build_assign -> set_access = ifBlock ]   ##bodyAppendFieldRet
        return this.bodyAppendField();
    }
    private boolean reduceN69(LrState[] body) { // [ build_assign -> set_access = table_sentence ]   ##bodyAppendFieldRet
        return this.bodyAppendField();
    }
    private boolean reduceN70(LrState[] body) { // [ build_assign -> ID set_access ]   ##nextSpecialCall
        String funcName = body[0].getSymbol();
        if(!"next".equals(funcName)) {
            this.addMessage("Action '" + funcName + "' not defined");
            this.dumpEnStack();
            return false;
        }
        List<String> args = this.popAuxIdList();
        this.enStack.push(AddXmlBranchEvalNodeImpl.instanceOf(this.requestBuilder, args));
        return true;
    }
    private boolean reduceN71(LrState[] body) { // [ build_assign_list -> build_assign_list build_assign ]  
        return true;
    }
    private boolean reduceN72(LrState[] body) { // [ build_assign_list -> build_assign ]  
        return true;
    }
    private boolean reduceN73(LrState[] body) { // [ ifBlock -> if ( bool_sentence ) thenBlock ]   ##reduceIfBlock
        EvalNode then = null;
        EvalNode elseBlock = null;
        if(this.auxStack.peekFirst().equals("else")) {
            this.auxStack.pop();
            elseBlock = this.enStack.pop();
        }
        then = this.enStack.pop();
        EvalNode condition = this.enStack.pop();
        if(Boolean.class != condition.returnType()) {
            this.addMessage("Incompatible types: Required 'boolean' provided "
                            + condition.returnType().getSimpleName());
            this.dumpEnStack();
            return false;
        }
        if(null == elseBlock) {
            this.enStack.push(IfEvalNodeImpl.instanceOf(condition, then, null));
        } else {
            this.enStack.push(IfEvalNodeImpl.instanceOf(condition, then, elseBlock));
        }
        return true;
    }
    private boolean reduceN74(LrState[] body) { // [ bool_sentence_a -> bool_value ]  
        return true;
    }
    private boolean reduceN75(LrState[] body) { // [ bool_sentence_a -> bool_value logic bool_value ]  
        return true;
    }
    private boolean reduceN76(LrState[] body) { // [ bool_sentence_a -> ulogic bool_value ]  
        return true;
    }
    private boolean reduceN77(LrState[] body) { // [ bool_sentence_a -> ( bool_sentence_a ) ]  
        return true;
    }
    private boolean reduceN78(LrState[] body) { // [ bool_sentence -> bool_sentence_a ]  
        return true;
    }
    private boolean reduceN79(LrState[] body) { // [ bool_sentence -> bool_sentence logic bool_sentence ]  
        return true;
    }
    private boolean reduceN7(LrState[] body) { // [ build_sentence -> body ID build_block ]   ##reduceBuildBlock
        this.requestBuilder = null;
        return true;
    }
    private boolean reduceN80(LrState[] body) { // [ bool_sentence -> ulogic bool_sentence ]   ##reduceUnaryBool
        String aux = this.auxStack.pop();
        if("not".equals(aux)) {
            EvalNode top = this.enStack.pop();
            if(top.returnType() != Boolean.class) {
                this.addMessage(new StringBuilder("Unary logic operation '")
                                .append(aux)
                                .append("' require 'Boolean' operand but '")
                                .append(top.returnType().getSimpleName())
                                .append("' provided")
                                .toString());
                return false;
            }
            this.enStack.push(BoolNotEvalNodeImpl.instanceOf(top));
            return true;
        } else {
            this.addMessage("Unknown unary logic operation " + aux);
            return false;
        }
    }
    private boolean reduceN81(LrState[] body) { // [ bool_sentence -> ( bool_sentence ) ]  
        return true;
    }
    private boolean reduceN82(LrState[] body) { // [ bool_value -> call ]   ##checkThatBoolean
        //this.enStack.peekFirst.returnType() == Boolean.class
        return true;
    }
    private boolean reduceN83(LrState[] body) { // [ bool_value -> const ]  
        return true;
    }
    private boolean reduceN84(LrState[] body) { // [ const -> true ]   ##reduceBooleanTrue
        //push const true
        return true;
    }
    private boolean reduceN85(LrState[] body) { // [ const -> false ]   ##reduceBooleanFalse
        //push const false
        return true;
    }
    private boolean reduceN86(LrState[] body) { // [ logic -> and ]   ##pushAuxAndRet
        this.auxStack.push("and");
        return true;
    }
    private boolean reduceN87(LrState[] body) { // [ logic -> or ]   ##pushAuxOrRet
        this.auxStack.push("or");
        return true;
    }
    private boolean reduceN88(LrState[] body) { // [ logic -> = ]   ##pushAuxEqRet
        this.auxStack.push("eq");
        return true;
    }
    private boolean reduceN89(LrState[] body) { // [ logic -> in ]   ##pushAuxInRet
        this.auxStack.push("in");
        return true;
    }
    private boolean reduceN8(LrState[] body) { // [ build_sentence -> body ID ]   ##reduceBuildIDBlock
        this.pushNamedBlock(body);
        return true;
    }
    private boolean reduceN9(LrState[] body) { // [ eval_sentence -> eval eb_list ]  
        return true;
    }
    private boolean reduceN90(LrState[] body) { // [ ulogic -> not ]   ##pushAuxNotRet
        this.auxStack.push("not");
        return true;
    }
    private boolean reduceN91(LrState[] body) { // [ thenBlock -> if_eval_block ]  
        return true;
    }
    private boolean reduceN92(LrState[] body) { // [ thenBlock -> if_eval_block elseBlock ]  
        return true;
    }
    private boolean reduceN93(LrState[] body) { // [ elseBlock -> else if_eval_block ]  
        return true;
    }
    private boolean reduceN94(LrState[] body) { // [ elseBlock -> else ifBlock ]  
        return true;
    }
    private boolean reduceN95(LrState[] body) { // [ Val -> ID ]   ##pushObjReferenceRet
        this.enStack.push(ObjReferenceEvalNodeImpl.instanceOf(body[0].getSymbol()));
        return true;
    }
    private boolean reduceN96(LrState[] body) { // [ Val -> STR ]   ##pushStrReferenceRet
        this.enStack.push(StringConstEvalNodeImpl.instanceOf(body[0].getSymbol()));
        return true;
    }
    private boolean reduceN97(LrState[] body) { // [ Val -> FLOAT ]   ##pushFloatReferenceRet
        this.enStack.push(FloatConstEvalNodeImpl.instanceOf(body[0].getSymbol()));
        return true;
    }
    private boolean reduceN98(LrState[] body) { // [ Val -> NUM ]   ##pushNumReferenceRet
        this.enStack.push(LongConstEvalNodeImpl.instanceOf(body[0].getSymbol()));
        return true;
    }
    private boolean reduceN99(LrState[] body) { // [ Val -> call ]  
        return true;
    }
    private boolean zBlockBegin(LrState[] body) { // {   ##markBlockBegin
        this.compileTimeContext.addScope();
        this.enStack.push(StackMark.INSTANCE);
        return true;
    }
    private boolean zMarkElseBlock(LrState[] body) { // else   ##markElseBlock
        this.auxStack.push("else");
        return true;
    }
    private boolean zSetBodyGen(LrState[] body) { // ID   ##assignBodyGenerator
        String builderName = body[0].getSymbol();
        this.requestBuilder = RQBuilderRepo.get(builderName);
        return true;
    }
}
