package org.rdx.lrpg;

import org.junit.Test;
import org.junit.Assert;

import java.util.*;

public class Lr1ItemTest {

    @Test
    public void translationTest2_1() {
        Map<String, List<String>> sdt = new HashMap<>();
        sdt.put("{", Arrays.asList("first", "second"));
        Lr1Item item = Lr1Item.of(new BnfItem("A", Arrays.asList("{", "{", "value", "}", "}"), sdt));
        Assert.assertEquals("first", item.nextTranslationName());
        item = item.goTo();
        Assert.assertEquals("second", item.nextTranslationName());
        item = item.goTo();
        Assert.assertNull(item.nextTranslationName());
    }
}
