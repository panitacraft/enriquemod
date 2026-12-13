package com.panita.enriquecraft.core.service;

import com.panita.enriquecraft.MinecraftTestSupport;
import net.minecraft.stats.Stat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatCatalogTest {

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void aGeneralStatisticIsFoundByItsShortName() {
        Optional<Stat<?>> stat = StatCatalog.find("deaths");

        assertEquals("minecraft.custom:minecraft.deaths", stat.orElseThrow().getName());
    }

    @Test
    void theScoreboardNameFindsTheSameStatistic() {
        assertEquals(StatCatalog.find("deaths").orElseThrow(), StatCatalog.find("minecraft.custom:minecraft.deaths").orElseThrow());
    }

    @Test
    void anyOtherStatisticIsFoundByItsScoreboardName() {
        assertTrue(StatCatalog.find("minecraft.mined:minecraft.stone").isPresent());
    }

    @Test
    void aNameThatIsNoStatisticIsNotFound() {
        assertTrue(StatCatalog.find("nope").isEmpty());
        assertTrue(StatCatalog.find("minecraft.custom:minecraft.nope").isEmpty());
        assertTrue(StatCatalog.find("Not A Stat").isEmpty());
    }

    @Test
    void theShortNamesIncludeTheOnesPlayersAskFor() {
        assertTrue(StatCatalog.shortNames().containsAll(java.util.List.of("deaths", "play_time")));
    }
}
