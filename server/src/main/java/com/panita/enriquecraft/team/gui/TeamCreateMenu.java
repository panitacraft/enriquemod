package com.panita.enriquecraft.team.gui;

import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ChestStyle;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.ui.UiMenu;
import com.panita.enriquecraft.team.message.TeamMessages;
import com.panita.enriquecraft.team.service.TeamRules;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The form that makes a team: its id and its name. A client with the companion confirms both fields with one button (the id is sent
 * first and kept, the name is last and makes the team); a chest applies each field as it is typed and has a button that makes the team.
 * When the team is made its screen opens in place of the form.
 */
final class TeamCreateMenu extends UiMenu {

    private static final int ROW_WIDTH = 9;
    private static final int CANCEL_SLOT = 0;
    private static final int CONFIRM_SLOT = 5;

    private final TeamStaffMenus menus;
    private String id = "";
    private String name = "";

    TeamCreateMenu(TeamStaffMenus menus, UiMenu list) {
        super(menus.ui(), list);
        this.menus = menus;
    }

    @Override
    protected Component title() {
        return factory().text(TeamMessages.Staff.CREATE_TITLE);
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(Items.EMERALD);
    }

    @Override
    protected ChestStyle chestStyle() {
        return ChestStyle.FILLED;
    }

    private void create(ServerPlayer player) {
        // The field of the id is sent first and the name last, so this runs once everything is in
        if (menus.edits().create(player.createCommandSourceStack(), id, name)) {
            new TeamDetailMenu(menus, previous(), id).open(player);
        }
    }

    /** Two labeled fields and the buttons that cancel and make the team. */
    @Override
    protected UiElement describe(UiBuilder builder) {
        UiElement.TextInput idInput = builder.input(factory().text(TeamMessages.Staff.CREATE_ID_HINT), id, TeamRules.ID_MAX,
                submit -> id = submit.text().strip());
        UiElement.TextInput nameInput = builder.input(factory().text(TeamMessages.Staff.CREATE_NAME_HINT), name, TeamRules.NAME_MAX, submit -> {
            name = submit.text();
            create(submit.player());
        });
        UiElement cancel = builder.button(ButtonRole.CANCEL, new ItemStack(Items.OAK_DOOR), factory().text(Messages.Gui.CANCEL), List.of(),
                click -> previous().open(click.player()));
        UiElement confirm = builder.submitButton(factory().text(TeamMessages.Staff.CREATE_CONFIRM), nameInput);
        List<UiElement> controls = new ArrayList<>(Collections.nCopies(ROW_WIDTH, new UiElement.Spacer()));
        controls.set(CANCEL_SLOT, cancel);
        controls.set(CONFIRM_SLOT, confirm);
        return new UiElement.Column(List.of(
                new UiElement.Column(List.of(new UiElement.Label(factory().text(TeamMessages.Staff.CREATE_ID_HINT)), idInput,
                        new UiElement.Label(factory().text(TeamMessages.Staff.CREATE_NAME_HINT)), nameInput)),
                new UiElement.Row(controls)));
    }

    /** A chest has the fields and the button that makes the team in the bottom row. */
    @Override
    protected UiElement describeChest(UiBuilder builder) {
        UiElement back = builder.button(ButtonRole.BACK, new ItemStack(Items.OAK_DOOR), factory().text(Messages.Gui.BACK), List.of(),
                click -> previous().open(click.player()));
        UiElement idInput = builder.input(factory().text(TeamMessages.Staff.CREATE_ID_HINT), id, TeamRules.ID_MAX, submit -> {
            id = submit.text().strip();
            refresh();
        });
        UiElement nameInput = builder.input(factory().text(TeamMessages.Staff.CREATE_NAME_HINT), name, TeamRules.NAME_MAX, submit -> {
            name = submit.text();
            refresh();
        });
        UiElement make = builder.button(ButtonRole.SUCCESS, new ItemStack(Items.EMERALD), factory().text(TeamMessages.Staff.CREATE_CONFIRM),
                List.of(factory().text(TeamMessages.Staff.CREATE_LORE)), click -> {
                    if (click.isLeft()) {
                        create(click.player());
                    }
                });
        UiElement none = new UiElement.Spacer();
        UiElement detail = new UiElement.Detail(new ItemStack(Items.BANNER.white()), Component.empty(),
                List.of(factory().text(TeamMessages.Staff.CREATE_LORE)));
        return new UiElement.Column(List.of(detail, new UiElement.Row(List.of(back, idInput, nameInput, none, make, none, none, none, none))));
    }
}
