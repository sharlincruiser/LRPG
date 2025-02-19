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
        b.addLexDef("NUM", "digit +");
        b.addLexDef("FLOAT", "NUM \\. digit +");
        b.addLexDef("ID", "letter alpha * | ` . * `");
        b.addLexDef("STR", "' . * '");
        
        return b;
    }
    
    @Test
    public void basic0() {
        Builder b = this.defaultBuilder();
        LexGenerator lg = b.buildLex();
        List<String> part0 = lg.generate();
        Assert.assertNotNull(part0);
        Set<String> leftPart = new HashSet<>();
        for(String item : part0) {
            Assert.assertFalse(item, item.contains("null"));
            int lpp = item.indexOf("=");
            if(lpp > 0) {
                String lp = item.substring(0, lpp);
                Assert.assertFalse(lp,leftPart.contains(lp));
                leftPart.add(lp);
            }
        }
    }
}

