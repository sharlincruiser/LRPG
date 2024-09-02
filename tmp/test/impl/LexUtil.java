package test;
import ru.fzlab.afd.mapping.parser.Type;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

final class LexUtil {
    private static final Logger LOG = LoggerFactory.getLogger(LexUtil.class);

    public static final String COMMENT = "#";
    public static final Set<Character> single = new HashSet<>(
        Arrays.asList('@', '(', ')', '{', '[', ',', '}', '=', ']', '.'));

    
    public static boolean isIdSym(char sym) {
        return '_' == sym 
            || (sym >= 'a' && sym <= 'z')
            || (sym >= 'A' && sym <= 'Z')
            || (sym >= 'А' && sym <= 'я') // кирилица
            || (sym >= '0' && sym <= '9');
    }

    public static boolean isLetter(char sym) {
        return (sym >= 'a' && sym <= 'z') || (sym >= 'A' && sym <= 'Z');
    }

    public static boolean isNum(char sym) {
        return sym >= '0' && sym <= '9';
    }
    
    public static boolean isIgnore(char sym) {
        return ' ' == sym || '\t' == sym || '\n' == sym;
    }

    public static Type tokenType(char cSym) {
        if(isNum(cSym)){
            return Type.NUM;
        } else if(isIdSym(cSym)){
            return Type.ID;
        } else if('\'' == cSym) {
            return Type.STR;
        } else if('<' == cSym) {
            return Type.CID;
        } else if(single.contains(cSym)) {
            return Type.SIGN;
        }
        return null;
    }

    static Set<String> buildKeywords() {
        return new HashSet<>(Arrays.asList(        
        "or", "in", "false", "body", "done", "each", "exit", "not", "eval", "java", "answer", "null", "else", "and", "merge", "true", "row", "if", "send", "case", "append"));
    }
}
