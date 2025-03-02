package org.rdx.lrpg;

import org.junit.Test;
import org.junit.Assert;

import java.util.*;
import java.util.Arrays;

public class LexGeneratorTest {
    private static String[] sin = new String[]{"(",")",",","{","}","=",".","[","]","@",":",">","<","!","-"};
    private static String[] kw = new String[]{"if", "else", "for", "while"};
    private static String[] tkns = new String[]{"STR", "FLOAT", "NUM", "ID"};
    private Builder defaultBuilder() {
        Builder b = new Builder();
        Arrays.stream(kw).forEach(b::keyword);
        Arrays.stream(sin).forEach(b::single);
        Arrays.stream(tkns).forEach(b::symClass);

        b.addLexDef("letter", "A-Z | a-z | _");
        b.addLexDef("digit", "0-9");
        b.addLexDef("alpha", "letter | digit");
        b.addLexDef("dot", ".");
        b.addLexDef("NUM", "digit +");
        b.addLexDef("FLOAT", "NUM dot digit +");
        b.addLexDef("ID", "letter alpha * | ` . * `");
        b.addLexDef("STR", "' . * '");
        
        return b;
    }
    
    @Test
    public void basic0() {
        Builder b = this.defaultBuilder();
        LexGenerator lg = b.buildLex();
        List<SSA> part0 = lg.generate();
        Assert.assertNotNull(part0);
        Set<String> leftPart = new HashSet<>();
        for(SSA item : part0) {
            String generated = item.gen();
            Assert.assertFalse(generated, generated.contains("null"));
            // надо переделать тест. 
            Assert.assertFalse(generated,leftPart.contains(item.getVarName()));
            leftPart.add(item.getVarName());
        }
    }
}

