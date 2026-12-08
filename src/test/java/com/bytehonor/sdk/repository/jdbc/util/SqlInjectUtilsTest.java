package com.bytehonor.sdk.repository.jdbc.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SqlInjectUtilsTest {

    private static final Logger LOG = LoggerFactory.getLogger(SqlInjectUtilsTest.class);

    @Test
    public void testLike() {
        String src = "boy";
        String like = SqlInjectUtils.like(src, true, true);
        boolean l1 = "%boy%".equals(like);
        LOG.info("like:{}", like);

        String likeLeft = SqlInjectUtils.like(src, true, false);
        boolean l2 = "%boy".equals(likeLeft);
        LOG.info("likeLeft:{}", likeLeft);

        String likeRight = SqlInjectUtils.like(src, false, true);
        boolean l3 = "boy%".equals(likeRight);
        LOG.info("likeRight:{}", likeRight);

        assertTrue(l1 && l2 && l3, "testLike");
    }

    @Test
    public void testLike2() {
        String src = "%boy%";
        String like = SqlInjectUtils.like(src, true, true);
        boolean l1 = src.equals(like);
        LOG.info("testLike2 like:{}", like);

        String likeLeft = SqlInjectUtils.like(src, true, false);
        boolean l2 = src.equals(likeLeft);
        LOG.info("testLike2 likeLeft:{}", likeLeft);

        String likeRight = SqlInjectUtils.like(src, false, true);
        boolean l3 = src.equals(likeRight);
        LOG.info("testLike2 likeRight:{}", likeRight);

        assertTrue(l1 && l2 && l3, "testLike2");
    }
}
