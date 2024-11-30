package org.rdx.lrpg;

import org.junit.Test;
import org.junit.Assert;

import java.util.Arrays;
    
public class IntegratedTests {
    @Test
    public void trnames0() {
        AnnotatedProduction ap = AnnotatedProduction.of("ID `{idListBegin}` , ID `{idListAppend}`");
        BnfItem bnf = BnfItem.of("value", ap);
        Lr1Item item = Lr1Item.of(bnf);
        
        Assert.assertEquals("idListBegin", item.nextTranslationName());
        item = item.goTo();
        Assert.assertNull(item.nextTranslationName());
        item = item.goTo();
        Assert.assertNull(item.nextTranslationName());
        Assert.assertEquals("idListAppend", item.reduceTranslationName());
    }

    //id_list `{loadScopes}` eval_block `{idListBlockAsEbList}`
}
