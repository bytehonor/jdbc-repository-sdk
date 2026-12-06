package com.bytehonor.sdk.repository.jdbc.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.BaseType;

public class SqlAdaptUtilsTest {

    private static final Logger LOG = LoggerFactory.getLogger(SqlAdaptUtilsTest.class);

    @Test
    public void testJoinCollection() {
        Set<Integer> set = new HashSet<Integer>();
        set.add(1);
        set.add(2);
        set.add(3);

        String src = SqlAdaptUtils.joinCollection(BaseType.INTEGER, set);
        LOG.info("testJoinCollection:{}", src);

        assertTrue("1,2,3".equals(src), "testJoinCollection");
    }

    @Test
    public void testJoinCollection2() {
        Set<Long> set = new HashSet<Long>();
        set.add(1L);
        set.add(2L);
        set.add(3L);

        String src = SqlAdaptUtils.joinCollection(BaseType.LONG, set);
        LOG.info("testJoinCollection2:{}", src);

        assertTrue("1,2,3".equals(src), "testJoinCollection2");
    }

    @Test
    public void testJoinCollection21() {
        List<Long> set = new ArrayList<Long>();
        set.add(1L);
        set.add(2L);
        set.add(3L);

        String src = SqlAdaptUtils.joinCollection(BaseType.LONG, set);
        LOG.info("testJoinCollection21:{}", src);

        assertTrue("1,2,3".equals(src), "testJoinCollection21");
    }

    @Test
    public void testJoinCollection3() {
        Set<String> set = new HashSet<String>();
        set.add("1");
        set.add("2");
        set.add("3");

        String src = SqlAdaptUtils.joinCollection(BaseType.STRING, set);
        LOG.info("testJoinCollection3:{}", src);

        assertTrue("'1','2','3'".equals(src), "testJoinCollection3");
    }

    @Test
    public void testJoinCollection31() {
        List<String> set = new ArrayList<String>();
        set.add("1");
        set.add("2");
        set.add("3");

        String src = SqlAdaptUtils.joinCollection(BaseType.STRING, set);
        LOG.info("testJoinCollection31:{}", src);

        assertTrue("'1','2','3'".equals(src), "testJoinCollection31");
    }
}
