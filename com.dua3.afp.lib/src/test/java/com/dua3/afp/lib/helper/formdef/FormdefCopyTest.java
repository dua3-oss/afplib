package com.dua3.afp.lib.helper.formdef;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dua3.afp.lib.afplib.BMM;
import com.dua3.afp.lib.afplib.Comment;
import com.dua3.afp.lib.afplib.EMM;
import com.dua3.afp.lib.base.SF;
import org.junit.jupiter.api.Test;

public class FormdefCopyTest {
    @Test
    public void renamingKeepsIndependentCopiesOfTheMediumMapEnvelope() {
        var begin = new BMM();
        begin.setMMName("ORIGINAL");
        begin.setRawData(new byte[]{1, 2, 3});
        var comment = new Comment();
        comment.setComment("Original comment");
        begin.getTriplets().add(comment);

        var end = new EMM();
        end.setMMName("ORIGINAL");

        Formdef formdef = new FormdefImpl();
        formdef.add("NEW-NAME", new SF[]{begin, end});

        SF[] copy = formdef.findByName("NEW-NAME").getSfs();
        var copiedBegin = (BMM) copy[0];
        var copiedComment = (Comment) copiedBegin.getTriplets().getFirst();

        assertEquals("ORIGINAL", begin.getMMName());
        assertEquals("NEW-NAME", copiedBegin.getMMName());
        assertEquals("NEW-NAME", ((EMM) copy[1]).getMMName());
        assertNotSame(comment, copiedComment);
        assertSame(begin, comment.parent());
        assertSame(copiedBegin, copiedComment.parent());

        copiedBegin.setMMName("ORIGINAL");
        assertTrue(begin.sameContent(copiedBegin));
        copiedBegin.getRawData()[0] = 9;
        assertFalse(begin.sameContent(copiedBegin));
        assertEquals(1, begin.getRawData()[0]);
    }

    @Test
    public void movingATripletRemovesItFromItsPreviousField() {
        var first = new BMM();
        var second = new BMM();
        var triplet = new Comment();

        first.getTriplets().add(triplet);
        second.getTriplets().addAll(first.getTriplets());

        assertTrue(first.getTriplets().isEmpty());
        assertSame(triplet, second.getTriplets().getFirst());
        assertSame(second, triplet.parent());
        second.getTriplets().clear();
        assertNull(triplet.parent());
    }
}
