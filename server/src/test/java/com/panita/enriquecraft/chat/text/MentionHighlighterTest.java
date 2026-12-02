package com.panita.enriquecraft.chat.text;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.PlainTextContents;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MentionHighlighterTest {

    private static final TextColor GOLD = TextColor.fromLegacyFormat(ChatFormatting.GOLD);
    private static final UUID JAVI = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID ANA = UUID.fromString("66666666-7777-8888-9999-000000000000");
    private static final Map<String, UUID> NAMES = Map.of("javithor360", JAVI, "ana", ANA, "ana_b", UUID.randomUUID());

    private static MentionHighlighter.Highlighted run(Component text, Predicate<UUID> allowed) {
        return MentionHighlighter.highlight(text, NAMES, allowed, GOLD);
    }

    /** The pieces of text that carry the mention color, in order. */
    private static List<String> colored(Component component) {
        List<String> found = new ArrayList<>();
        for (Component part : ComponentProbe.flatten(component)) {
            if (GOLD.equals(part.getStyle().getColor()) && part.getContents() instanceof PlainTextContents.LiteralContents literal) {
                found.add(literal.text());
            }
        }
        return found;
    }

    @Test
    void aNameIsColoredWhateverItsCaseAndKeepsTheCaseItWasWrittenWith() {
        var result = run(Component.literal("hola jAVITHOR360, como estas"), id -> true);

        assertEquals(List.of("jAVITHOR360"), colored(result.text()));
        assertEquals("hola jAVITHOR360, como estas", result.text().getString());
        assertEquals(Set.of(JAVI), result.mentioned());
    }

    @Test
    void aNameInsideAnotherWordIsLeftAlone() {
        for (String text : List.of("xJavithor360", "Javithor3600", "Javithor360_", "banana", "ana1")) {
            var result = run(Component.literal(text), id -> true);

            assertEquals(List.of(), colored(result.text()), text);
            assertEquals(Set.of(), result.mentioned(), text);
        }
    }

    @Test
    void theLongerNameWinsWhenOneStartsLikeAnother() {
        var result = run(Component.literal("hey ana_b y ana"), id -> true);

        assertEquals(List.of("ana_b", "ana"), colored(result.text()));
    }

    @Test
    void aNameWrittenTwiceIsDecidedOnceAndColoredBothTimes() {
        int[] asked = {0};

        var result = run(Component.literal("Ana, ana, ANA"), id -> {
            asked[0]++;
            return true;
        });

        assertEquals(List.of("Ana", "ana", "ANA"), colored(result.text()));
        assertEquals(1, asked[0]);
        assertEquals(Set.of(ANA), result.mentioned());
    }

    @Test
    void aNameThatIsNotAllowedStaysPlainAndIsNotMentioned() {
        var result = run(Component.literal("javithor360 y ana"), id -> id.equals(ANA));

        assertEquals(List.of("ana"), colored(result.text()));
        assertEquals("javithor360 y ana", result.text().getString());
        assertEquals(Set.of(ANA), result.mentioned());
    }

    @Test
    void aNameInsideAClickablePartIsLeftAlone() {
        Component link = Component.literal("https://ana.example").setStyle(Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(URI.create("https://ana.example"))));
        Component text = Component.literal("mira ").append(link);

        var result = run(text, id -> true);

        assertEquals(List.of(), colored(result.text()));
        assertEquals(Set.of(), result.mentioned());
    }

    @Test
    void theStyleAroundANameIsKept() {
        Component text = Component.literal("hola ana").withStyle(ChatFormatting.BOLD);

        var result = run(text, id -> true);

        Component name = ComponentProbe.flatten(result.text()).stream().filter(part -> GOLD.equals(part.getStyle().getColor())).findFirst().orElseThrow();
        assertTrue(result.text().getStyle().isBold());
        assertEquals("ana", name.getString());
    }

    @Test
    void withNoNamesTheTextIsReturnedAsItWas() {
        Component text = Component.literal("hola");

        var result = MentionHighlighter.highlight(text, Map.of(), id -> true, GOLD);

        assertSame(text, result.text());
        assertEquals(Set.of(), result.mentioned());
    }
}
