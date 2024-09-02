package org.rdx.lrpg;

import org.junit.Test;
import org.junit.Assert;

public class AnnotatedProductionTest {

    @Test
    public void annotationA() {
        AnnotatedProduction tmp = AnnotatedProduction.of("a b c");
        Assert.assertEquals(3, tmp.getProduction().length);
        for(String p : tmp.getProduction()) {
            Assert.assertEquals(1, p.length());
        }

        tmp = AnnotatedProduction.of("aaa bb ccccc");
        Assert.assertEquals(3, tmp.getProduction().length);
        Assert.assertNull(tmp.getAnnotation());

        tmp = AnnotatedProduction.of("a b c ");
        Assert.assertEquals(3, tmp.getProduction().length);
        for(String p : tmp.getProduction()) {
            Assert.assertEquals(1, p.length());
        }
        Assert.assertNull(tmp.getAnnotation());
    }

    @Test
    public void annotationB() {
        AnnotatedProduction tmp = AnnotatedProduction.of("a b `{call}` c");
        Assert.assertEquals(3, tmp.getProduction().length);
        for(String p : tmp.getProduction()) {
            Assert.assertEquals(1, p.length());
        }
        Assert.assertEquals("call", tmp.getAnnotation().get("b").get(0));
        Assert.assertNull(tmp.getReduceAnnotation());
        tmp = AnnotatedProduction.of("if ( bool ) { body }");
        Assert.assertNull(tmp.getAnnotation());
    }

    @Test
    public void annotationC() {
        AnnotatedProduction tmp = AnnotatedProduction.of("a b c `{call}`");
        Assert.assertEquals(3, tmp.getProduction().length);
        for(String p : tmp.getProduction()) {
            Assert.assertEquals(1, p.length());
        }
        Assert.assertNull(tmp.getAnnotation());
        Assert.assertEquals("call", tmp.getReduceAnnotation());
    }

    @Test
    public void annotationPrio() {
        AnnotatedProduction tmp = AnnotatedProduction.of("a `+` b");
        Assert.assertEquals(1, tmp.getPriority().size());
        Assert.assertEquals(OpPriority.S, tmp.getPriority().get("b"));
    }
}
