package com.panita.enriquecraft.chat.message;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class SenderNameViewTest {

    @Test
    void profileLinkPointsToTheWebProfileOfTheRealName() {
        assertEquals(URI.create("https://www.panitacraft.com/profile/Javithor360"), SenderNameView.profileUri("Javithor360"));
    }

    @Test
    void clickingTheNameShowsTheProfileInTheGame() {
        Style style = SenderNameView.linkStyle("Alex");

        assertEquals("/profile view Alex", assertInstanceOf(ClickEvent.RunCommand.class, style.getClickEvent()).command());
    }

    @Test
    void shiftClickingTheNameStartsAPrivateMessageToTheRealName() {
        assertEquals("/tell Alex ", SenderNameView.linkStyle("Alex").getInsertion());
    }

    @Test
    void profileLinkEncodesNamesThatAreNotPlain() {
        assertEquals("https://www.panitacraft.com/profile/a%20b%2Fc", SenderNameView.profileUri("a b/c").toString());
    }
}
