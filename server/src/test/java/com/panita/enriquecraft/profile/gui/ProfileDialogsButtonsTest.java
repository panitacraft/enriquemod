package com.panita.enriquecraft.profile.gui;

import com.panita.enriquecraft.core.dialog.DialogButton;
import com.panita.enriquecraft.core.dialog.DialogSpec;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileDialogsButtonsTest {

    private static final DialogButton EDIT = new DialogButton("edit", Component.literal("Editar"));
    private static final DialogButton CLOSE = new DialogButton("close", Component.literal("Cerrar"));
    private static final DialogButton TEAM = new DialogButton("team", Component.literal("Ver equipo"));

    private static DialogSpec build(boolean self, boolean others) {
        DialogSpec.Builder spec = DialogSpec.builder(Component.literal("Perfil"));
        if (others) {
            spec.button(TEAM);
        }
        ProfileDialogs.endButtons(spec, self, others, EDIT, CLOSE);
        return spec.build();
    }

    @Test
    void yourOwnProfileWithNothingElseKeepsEditAndClosePinned() {
        DialogSpec spec = build(true, false);

        assertTrue(spec.pinned());
        assertEquals(List.of(EDIT, CLOSE), spec.buttons());
    }

    @Test
    void yourOwnProfileWithTheTeamButtonCannotPinThemAndStillBuilds() {
        DialogSpec spec = assertDoesNotThrow(() -> build(true, true));

        assertFalse(spec.pinned());
        assertEquals(List.of(TEAM, EDIT), spec.buttons());
        assertEquals(CLOSE, spec.cancel().orElseThrow());
    }

    @Test
    void anotherPlayersProfileOnlyHasClose() {
        DialogSpec spec = assertDoesNotThrow(() -> build(false, true));

        assertEquals(List.of(TEAM), spec.buttons());
        assertEquals(CLOSE, spec.cancel().orElseThrow());
    }
}
