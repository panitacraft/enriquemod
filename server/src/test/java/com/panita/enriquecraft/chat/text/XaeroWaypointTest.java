package com.panita.enriquecraft.chat.text;

import com.panita.enriquecraft.MinecraftTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XaeroWaypointTest {

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void aSharedWaypointIsReadFieldByField() {
        XaeroWaypoint waypoint = XaeroWaypoint.parse("xaero-waypoint:Shared Location:S:-4226:65:-3056:7:false:0:Internal-overworld").orElseThrow();

        assertEquals("Shared Location", waypoint.name());
        assertEquals(-4226, waypoint.x());
        assertEquals(OptionalInt.of(65), waypoint.y());
        assertEquals(-3056, waypoint.z());
        assertEquals(Optional.of("Overworld"), waypoint.dimension());
        assertEquals("Shared Location - X: -4226 Y: 65 Z: -3056 (Overworld)", waypoint.describe());
    }

    @Test
    void theOtherDimensionsOfTheGameAreNamedAsStaffMenusNameThem() {
        assertEquals(Optional.of("Nether"), XaeroWaypoint.parse("xaero-waypoint:A:A:1:2:3:0:false:0:Internal-the-nether").orElseThrow().dimension());
        assertEquals(Optional.of("End"), XaeroWaypoint.parse("xaero-waypoint:A:A:1:2:3:0:false:0:Internal-the-end").orElseThrow().dimension());
    }

    @Test
    void aDimensionOfAnotherModIsKeptAsWritten() {
        assertEquals(Optional.of("dim%mod$moon"), XaeroWaypoint.parse("xaero-waypoint:A:A:1:2:3:0:false:0:Internal-dim%mod$moon").orElseThrow().dimension());
    }

    @Test
    void aWaypointWithoutHeightLeavesItOut() {
        XaeroWaypoint waypoint = XaeroWaypoint.parse("xaero-waypoint:Base:B:10:~:20:1:false:0:Internal-overworld").orElseThrow();

        assertEquals(OptionalInt.empty(), waypoint.y());
        assertEquals("Base - X: 10 Z: 20 (Overworld)", waypoint.describe());
    }

    @Test
    void theAddFormIsReadToo() {
        assertEquals("Casa - X: 1 Y: 2 Z: 3 (Overworld)",
                XaeroWaypoint.parse("xaero_waypoint_add:Casa:C:1:2:3:5:false:0:Internal-overworld").orElseThrow().describe());
    }

    @Test
    void aColonInTheNameIsWrittenAsItsEscape() {
        assertEquals("a:b", XaeroWaypoint.parse("xaero-waypoint:a^col^b:A:1:2:3:0:false:0:Internal-overworld").orElseThrow().name());
    }

    @Test
    void aWaypointWithoutDimensionOrMoreFieldsStillReads() {
        assertEquals("Casa - X: 1 Y: 2 Z: 3", XaeroWaypoint.parse("xaero-waypoint:Casa:C:1:2:3").orElseThrow().describe());
    }

    @Test
    void aLongNameIsCut() {
        assertEquals(48, XaeroWaypoint.parse("xaero-waypoint:" + "n".repeat(200) + ":N:1:2:3:0:false:0:Internal-overworld").orElseThrow().name().length());
    }

    @Test
    void textThatIsNotExactlyAWaypointIsNotOne() {
        assertEquals(Optional.empty(), XaeroWaypoint.parse("hola xaero-waypoint:A:A:1:2:3"));
        assertEquals(Optional.empty(), XaeroWaypoint.parse("xaero-waypoint:A:A:x:2:3"));
        assertEquals(Optional.empty(), XaeroWaypoint.parse("xaero-waypoint:A:A:1"));
        assertEquals(Optional.empty(), XaeroWaypoint.parse("xaero-waypoint:A:A:1:2:99999999999"));
        assertEquals(Optional.empty(), XaeroWaypoint.parse("hola"));
    }
}
