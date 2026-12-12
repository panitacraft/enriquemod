package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ChestStyle;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.team.message.TeamMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A form that asks for one value, such as the description or the color of a team. When the value is accepted the screen goes back to
 * the one it came from; when it is not, the action has told the player why and the form stays. A client with the companion confirms
 * with a button or Enter; a chest applies the value as soon as it is typed.
 */
final class TeamValueMenu extends UiMenu {

    private static final int ROW_WIDTH = 9;
    private static final int CANCEL_SLOT = 0;
    private static final int CONFIRM_SLOT = 5;

    /** What is done with the value. */
    @FunctionalInterface
    interface Apply {
        /** @return whether the value was accepted, which sends the player back */
        boolean apply(ServerPlayer player, String text);
    }

    private final String title;
    private final ItemStack icon;
    private final String hint;
    private final String current;
    private final int maxLength;
    private final Apply apply;

    /**
     * @param title the title of the screen, a template of the messages
     * @param hint  what the field asks for, a template of the messages
     */
    TeamValueMenu(TeamStaffMenus menus, UiMenu previous, String title, ItemStack icon, String hint, String current, int maxLength, Apply apply) {
        super(menus.ui(), previous);
        this.title = title;
        this.icon = icon;
        this.hint = hint;
        this.current = current;
        this.maxLength = maxLength;
        this.apply = apply;
    }

    @Override
    protected Component title() {
        return factory().text(title);
    }

    @Override
    protected ItemStack icon() {
        return icon;
    }

    @Override
    protected ChestStyle chestStyle() {
        return ChestStyle.FILLED;
    }

    private UiElement.TextInput input(UiBuilder builder) {
        return builder.input(factory().text(hint), current, maxLength, submit -> {
            if (apply.apply(submit.player(), submit.text())) {
                previous().open(submit.player());
            }
        });
    }

    /** The label, the field right below it, and the buttons that cancel and confirm. */
    @Override
    protected UiElement describe(UiBuilder builder) {
        UiElement.TextInput input = input(builder);
        UiElement cancel = builder.button(ButtonRole.CANCEL, new ItemStack(Items.OAK_DOOR), factory().text(Messages.Gui.CANCEL), List.of(),
                click -> previous().open(click.player()));
        UiElement confirm = builder.submitButton(factory().text(TeamMessages.Staff.SAVE), input);
        List<UiElement> controls = new ArrayList<>(Collections.nCopies(ROW_WIDTH, new UiElement.Spacer()));
        controls.set(CANCEL_SLOT, cancel);
        controls.set(CONFIRM_SLOT, confirm);
        return new UiElement.Column(List.of(new UiElement.Column(List.of(new UiElement.Label(factory().text(hint)), input)), new UiElement.Row(controls)));
    }

    /** A chest has the field in the bottom row beside the back door. */
    @Override
    protected UiElement describeChest(UiBuilder builder) {
        UiElement back = builder.button(ButtonRole.BACK, new ItemStack(Items.OAK_DOOR), factory().text(Messages.Gui.BACK), List.of(),
                click -> previous().open(click.player()));
        UiElement none = new UiElement.Spacer();
        UiElement detail = new UiElement.Detail(icon, Component.empty(), List.of(factory().text(hint)));
        return new UiElement.Column(List.of(detail, new UiElement.Row(List.of(back, input(builder), none, none, none, none, none, none, none))));
    }
}
