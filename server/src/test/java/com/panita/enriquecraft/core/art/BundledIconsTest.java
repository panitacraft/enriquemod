package com.panita.enriquecraft.core.art;

import com.panita.enriquecraft.MinecraftTestSupport;
import com.panita.enriquecraft.team.gui.TeamMenus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BundledIconsTest {

    @BeforeAll
    static void bootstrap() {
        MinecraftTestSupport.bootstrap();
    }

    @Test
    void anItemNamesTheBundledPictureItAsksFor() {
        ItemStack marked = BundledIcons.mark(new ItemStack(Items.STICK), BundledIcons.TEAM);

        assertEquals(Optional.of(BundledIcons.TEAM), BundledIcons.idOf(marked));
        assertEquals(Items.STICK, marked.getItem());
    }

    @Test
    void anOrdinaryItemAsksForNoPicture() {
        assertEquals(Optional.empty(), BundledIcons.idOf(new ItemStack(Items.STICK)));
    }

    @Test
    void aTeamWithoutAnImageIsABannerThatAsksForTheTeamPicture() {
        ItemStack standIn = TeamMenus.standIn();

        assertEquals(Items.BANNER.lightGray(), standIn.getItem());
        assertEquals(Optional.of(BundledIcons.TEAM), BundledIcons.idOf(standIn));
    }
}
