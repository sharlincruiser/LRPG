package org.rdx.lrpg;

import org.junit.Test;
import org.junit.Assert;

public class JavaWriterTest {

    @Test
    public void ncc() {
        String[] rst = WriterUtil.extractNCC("x");
        Assert.assertEquals("x", rst[0]);
        Assert.assertNull(rst[1]);
        Assert.assertNull(rst[2]);
        rst = WriterUtil.extractNCC("n:c");
        Assert.assertEquals("n", rst[0]);
        Assert.assertEquals("c", rst[1]);
        Assert.assertNull(rst[2]);
        rst = WriterUtil.extractNCC("n:c:cm");
        Assert.assertEquals("n", rst[0]);
        Assert.assertEquals("c", rst[1]);
        Assert.assertEquals("cm", rst[2]);
        rst = WriterUtil.extractNCC("n::cm");
        Assert.assertEquals("n", rst[0]);
        Assert.assertNull(rst[1]);
        Assert.assertEquals("cm", rst[2]);
    }

    @Test
    public void nccBad() {
        String[] rst = WriterUtil.extractNCC(":x");
        Assert.assertNull(rst);
    }
}
