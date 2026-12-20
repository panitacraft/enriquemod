package com.panita.enriquecraft.discord.service;

import com.panita.enriquecraft.discord.protocol.EventKind;
import com.panita.enriquecraft.discord.protocol.OutFrame;
import com.panita.enriquecraft.discord.protocol.PlayerInfo;
import com.panita.enriquecraft.discord.protocol.Protocol;
import com.panita.enriquecraft.link.client.LinkedPlayer;
import com.panita.enriquecraft.link.data.LinkedSnapshot;
import com.panita.enriquecraft.link.service.LinkedPlayers;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameReporterTest {

    private static final PlayerInfo JAVI = new PlayerInfo(UUID.fromString("dd12be42-52a9-4a91-a8a1-11c01849e498"), "Javithor360", Optional.empty(), true, Optional.empty());

    private final List<OutFrame> sent = new ArrayList<>();
    private Set<String> bridged = Set.of("global");
    private Set<String> offered = Set.of();
    private final GameReporter reporter = new GameReporter(new FrameSink() {
        @Override
        public void send(OutFrame frame) {
            sent.add(frame);
        }

        @Override
        public boolean bridges(String channel) {
            return bridged.contains(channel);
        }

        @Override
        public boolean offers(String feature) {
            return offered.contains(feature);
        }
    }, new Mentions(new LinkedPlayers(() -> new LinkedSnapshot(List.of(
            new LinkedPlayer(2, "Tezzlar", Optional.empty(), "222222222222222222")), Optional.empty()))));

    private static OutFrame.Event event(EventKind kind, Optional<PlayerInfo> player, Optional<String> text, Optional<String> key) {
        return new OutFrame.Event(kind, player, text, key);
    }

    @Test
    void passesAChatLineOfABridgedChannel() {
        reporter.chat("global", JAVI, "hola", false, false);

        assertEquals(List.of(new OutFrame.Chat("global", JAVI, "hola", false, List.of())), sent);
    }

    @Test
    void passesAnEmoteAsAnEmote() {
        reporter.chat("global", JAVI, "saluda", true, false);

        assertEquals(List.of(new OutFrame.Chat("global", JAVI, "saluda", true, List.of())), sent);
    }

    @Test
    void leavesOutAChannelTheBotDoesNotBridge() {
        reporter.chat("staff", JAVI, "secreto", false, false);

        assertTrue(sent.isEmpty());
    }

    @Test
    void sendsTheMentionsOfAPlayerWhoMayMentionToABotThatOffersThem() {
        offered = Set.of(Protocol.FEATURE_MENTIONS);

        reporter.chat("global", JAVI, "hola @Tezzlar", false, true);

        assertEquals(List.of(new OutFrame.Chat("global", JAVI, "hola @Tezzlar", false,
                List.of(new OutFrame.Mention("Tezzlar", "222222222222222222")))), sent);
    }

    @Test
    void sendsNoMentionsForAPlayerWhoMayNot() {
        offered = Set.of(Protocol.FEATURE_MENTIONS);

        reporter.chat("global", JAVI, "hola @Tezzlar", false, false);

        assertEquals(List.of(new OutFrame.Chat("global", JAVI, "hola @Tezzlar", false, List.of())), sent);
    }

    @Test
    void sendsNoMentionsToABotThatDoesNotOfferThem() {
        reporter.chat("global", JAVI, "hola @Tezzlar", false, true);

        assertEquals(List.of(new OutFrame.Chat("global", JAVI, "hola @Tezzlar", false, List.of())), sent);
    }

    @Test
    void doesNotSendAMentionTheSizeLimitCutOff() {
        offered = Set.of(Protocol.FEATURE_MENTIONS);

        reporter.chat("global", JAVI, "x".repeat(250) + " @Tezzlar", false, true);

        assertEquals(List.of(), ((OutFrame.Chat) sent.get(0)).mentions());
    }

    @Test
    void namesTheChannelInLowercase() {
        reporter.chat("Global", JAVI, "hola", false, false);

        assertEquals(List.of(new OutFrame.Chat("global", JAVI, "hola", false, List.of())), sent);
    }

    @Test
    void sendsNoLineThatIsEmptyOnceItIsCleaned() {
        reporter.chat("global", JAVI, "  \u0007 ", false, false);

        assertTrue(sent.isEmpty());
    }

    @Test
    void cutsAChatLineToWhatTheProtocolAllows() {
        reporter.chat("global", JAVI, "x".repeat(400), false, false);

        assertEquals(256, ((OutFrame.Chat) sent.get(0)).text().length());
    }

    @Test
    void reportsAJoinWhenThePlayerIsReadyNotWhenTheyConnect() {
        reporter.arrived(JAVI.uuid(), false);
        assertTrue(sent.isEmpty());

        reporter.ready(JAVI, 1);

        assertEquals(List.of(event(EventKind.JOIN, Optional.of(JAVI), Optional.empty(), Optional.empty())), sent);
    }

    @Test
    void reportsAFirstJoinOnlyOnceAndAsTheFirstTime() {
        reporter.arrived(JAVI.uuid(), true);
        reporter.ready(JAVI, 1);
        reporter.left(JAVI, 1);
        reporter.arrived(JAVI.uuid(), false);
        reporter.ready(JAVI, 1);

        assertEquals(List.of(EventKind.FIRST_JOIN, EventKind.LEAVE, EventKind.JOIN),
                sent.stream().map(frame -> ((OutFrame.Event) frame).kind()).toList());
    }

    @Test
    void reportsALeaveOnlyForAPlayerWhoWasReady() {
        reporter.arrived(JAVI.uuid(), true);
        reporter.left(JAVI, 1);

        assertTrue(sent.isEmpty());

        reporter.ready(JAVI, 1);
        reporter.left(JAVI, 1);
        reporter.left(JAVI, 1);

        assertEquals(List.of(EventKind.JOIN, EventKind.LEAVE), sent.stream().map(frame -> ((OutFrame.Event) frame).kind()).toList());
    }

    @Test
    void aPlayerWhoLeftBeforeBeingReadyIsNotRememberedAsNew() {
        reporter.arrived(JAVI.uuid(), true);
        reporter.left(JAVI, 1);

        reporter.ready(JAVI, 1);

        assertEquals(EventKind.JOIN, ((OutFrame.Event) sent.get(0)).kind());
    }

    @Test
    void aBotThatTakesThePlaceOfAPlayerReportsThePlayerAsGoneFirst() {
        PlayerInfo bot = JAVI.withNickname("[BOT] Javithor360");
        reporter.ready(JAVI, 1);
        sent.clear();

        // Unplugged-AFK puts a bot of the same UUID in, and the game announces the leave of the player only afterwards
        reporter.ready(bot, 2);
        reporter.left(JAVI, 1);

        assertEquals(List.of(event(EventKind.LEAVE, Optional.of(JAVI), Optional.empty(), Optional.empty()),
                event(EventKind.JOIN, Optional.of(bot), Optional.empty(), Optional.empty())), sent);
    }

    @Test
    void thePlayerWhoComesBackReportsTheBotAsGone() {
        PlayerInfo bot = JAVI.withNickname("[BOT] Javithor360");
        reporter.ready(bot, 2);
        sent.clear();

        reporter.ready(JAVI, 3);
        reporter.left(bot, 2);

        assertEquals(List.of(event(EventKind.LEAVE, Optional.of(bot), Optional.empty(), Optional.empty()),
                event(EventKind.JOIN, Optional.of(JAVI), Optional.empty(), Optional.empty())), sent);
    }

    @Test
    void reportsDeathsAndAdvancementsWithTheirTextAndKey() {
        reporter.died(JAVI, "Javithor360 was slain by Zombie", Optional.of("death.attack.mob"));
        reporter.advanced(JAVI, "Stone Age", Optional.of("chat.type.advancement.task"));

        assertEquals(List.of(
                event(EventKind.DEATH, Optional.of(JAVI), Optional.of("Javithor360 was slain by Zombie"), Optional.of("death.attack.mob")),
                event(EventKind.ADVANCEMENT, Optional.of(JAVI), Optional.of("Stone Age"), Optional.of("chat.type.advancement.task"))), sent);
    }

    @Test
    void reportsABroadcastWithoutItsMarkup() {
        reporter.broadcast("<red>&lReinicio</red> en 5 minutos");

        assertEquals(List.of(event(EventKind.BROADCAST, Optional.empty(), Optional.of("Reinicio en 5 minutos"), Optional.empty())), sent);
    }

    @Test
    void doesNotReportABroadcastThatIsNothingButMarkup() {
        reporter.broadcast("<red></red>");

        assertTrue(sent.isEmpty());
    }

    @Test
    void reportsAfkAndBackToABotThatOffersIt() {
        offered = Set.of("afk");
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.afk(JAVI, true);
        reporter.afk(JAVI, false);

        assertEquals(List.of(event(EventKind.AFK, Optional.of(JAVI), Optional.empty(), Optional.empty()),
                event(EventKind.BACK, Optional.of(JAVI), Optional.empty(), Optional.empty())), sent);
    }

    @Test
    void tellsNothingAboutAfkToABotThatDoesNotOfferIt() {
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.afk(JAVI, true);

        assertTrue(sent.isEmpty());
    }

    @Test
    void tellsNothingAboutAfkOfAPlayerWhoWasNeverReady() {
        offered = Set.of("afk");

        reporter.afk(JAVI, true);

        assertTrue(sent.isEmpty());
    }

    @Test
    void aPlayerWhoAppearsAfterBeingHiddenIsReportedAsJoining() {
        reporter.revealed(JAVI, 1);

        assertEquals(List.of(event(EventKind.JOIN, Optional.of(JAVI), Optional.empty(), Optional.empty())), sent);
    }

    @Test
    void aPlayerWhoVanishesIsReportedAsLeavingAndAppearsAgainAsJoining() {
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.left(JAVI, 1);
        reporter.revealed(JAVI, 1);

        assertEquals(List.of(event(EventKind.LEAVE, Optional.of(JAVI), Optional.empty(), Optional.empty()),
                event(EventKind.JOIN, Optional.of(JAVI), Optional.empty(), Optional.empty())), sent);
    }

    @Test
    void aVanishThatTheGameAlreadyAnnouncedAsALeaveIsNotReportedTwice() {
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.left(JAVI, 1);
        reporter.left(JAVI, 1);

        assertEquals(1, sent.size());
    }

    @Test
    void aPlayerWhoIsAlreadyReportedAsInIsNotReportedAsJoiningAgain() {
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.revealed(JAVI, 1);

        assertTrue(sent.isEmpty());
    }

    @Test
    void reportsSharedCoordinatesToABotThatOffersThem() {
        offered = Set.of("coordinates");
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.coordinates(JAVI, "X: 10 Y: 64 Z: -20 (Overworld)");

        assertEquals(List.of(event(EventKind.COORDINATES, Optional.of(JAVI), Optional.of("X: 10 Y: 64 Z: -20 (Overworld)"), Optional.empty())), sent);
    }

    @Test
    void tellsNothingAboutSharedCoordinatesToABotThatDoesNotOfferThem() {
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.coordinates(JAVI, "X: 10 Y: 64 Z: -20 (Overworld)");

        assertTrue(sent.isEmpty());
    }

    @Test
    void tellsNothingAboutSharedCoordinatesOfAPlayerWhoWasNeverReady() {
        offered = Set.of("coordinates");

        reporter.coordinates(JAVI, "X: 10 Y: 64 Z: -20 (Overworld)");

        assertTrue(sent.isEmpty());
    }

    @Test
    void reportsAWaypointOnlyToABotThatOffersItAndSaysWhetherItDid() {
        reporter.ready(JAVI, 1);
        sent.clear();

        assertFalse(reporter.waypoint(JAVI, "Base - X: 1 Z: 2 (Nether)"));
        assertTrue(sent.isEmpty());

        offered = Set.of("waypoint");
        assertTrue(reporter.waypoint(JAVI, "Base - X: 1 Z: 2 (Nether)"));
        assertEquals(List.of(event(EventKind.WAYPOINT, Optional.of(JAVI), Optional.of("Base - X: 1 Z: 2 (Nether)"), Optional.empty())), sent);
    }

    @Test
    void aWaypointOfAPlayerWhoWasNeverReadyIsNotReported() {
        offered = Set.of("waypoint");

        assertFalse(reporter.waypoint(JAVI, "Base - X: 1 Z: 2"));
        assertTrue(sent.isEmpty());
    }

    @Test
    void reportsATotemToABotThatOffersItAndNothingToOneThatDoesNot() {
        reporter.ready(JAVI, 1);
        sent.clear();

        reporter.totem(JAVI, "X: 1 Y: 2 Z: 3 (Nether)");
        assertTrue(sent.isEmpty());

        offered = Set.of("totem");
        reporter.totem(JAVI, "X: 1 Y: 2 Z: 3 (Nether)");
        assertEquals(List.of(event(EventKind.TOTEM, Optional.of(JAVI), Optional.of("X: 1 Y: 2 Z: 3 (Nether)"), Optional.empty())), sent);
    }

    @Test
    void reportsTheStartAndTheStopOfTheServer() {
        reporter.started();
        reporter.stopping();

        assertEquals(List.of(EventKind.STARTED, EventKind.STOPPING), sent.stream().map(frame -> ((OutFrame.Event) frame).kind()).toList());
    }
}
