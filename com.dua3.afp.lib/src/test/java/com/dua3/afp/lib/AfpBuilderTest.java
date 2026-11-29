package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.Comment;
import com.dua3.afp.lib.afplib.NOP;
import org.junit.jupiter.api.Test;

public class AfpBuilderTest {

    @Test
    public void testCreate() {
        BAG bag = AfpBuilder.of(BAG::new).build();
        assertNotNull(bag);
    }

    @Test
    public void testCreateWithProperty() {
        BAG bag = AfpBuilder.of(BAG::new)
                .with(BAG::setAEGName, "BAGTEST0")
                .withMember(BAG::getTriplets, AfpBuilder.of(Comment::new)
                        .with(Comment::setComment, "Mein Kommentar")
                        .build())
                .withMember(BAG::getChildren, AfpBuilder.of(NOP::new)
                        .build())
                .build();

        assertNotNull(bag);
        assertEquals("BAGTEST0", bag.getAEGName());
        assertTrue(bag.getTriplets().getFirst() instanceof Comment);
        assertEquals("Mein Kommentar", ((Comment) bag.getTriplets().getFirst()).getComment());
        assertTrue(bag.getChildren().getFirst() instanceof NOP);
    }

}
