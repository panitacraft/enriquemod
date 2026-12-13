package com.panita.enriquecraft.profile.gui;

import com.panita.enriquecraft.core.dialog.DialogButton;
import com.panita.enriquecraft.core.gui.MenuFactory;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.network.ButtonRole;
import com.panita.enriquecraft.core.network.UiElement;
import com.panita.enriquecraft.core.ui.ClickHints;
import com.panita.enriquecraft.core.ui.CopyText;
import com.panita.enriquecraft.core.ui.UiBuilder;
import com.panita.enriquecraft.core.service.ClipboardCopier;
import com.panita.enriquecraft.profile.data.ProfileDetails;
import com.panita.enriquecraft.profile.message.BaseDisplay;
import com.panita.enriquecraft.profile.message.ProfileMessages;
import com.panita.enriquecraft.staff.data.Dimensions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * A base on a screen, which swaps between the Overworld and its equivalent in the Nether when it is clicked, and back. A screen of the
 * client companion draws it as plain text that can be pressed (left click swaps, right click copies what is shown); a dialog, which a click on text cannot
 * answer, has a button beside it. Whether the Nether is shown is the state of the screen that holds the base. Shared by the profile of a
 * player and the screen of a team.
 */
public final class BaseSwapView {

    private final MenuFactory factory;
    private final ClipboardCopier clipboard;
    private final Messenger messenger;

    public BaseSwapView(MenuFactory factory, ClipboardCopier clipboard, Messenger messenger) {
        this.factory = factory;
        this.clipboard = clipboard;
        this.messenger = messenger;
    }

    /** The base as text: its coordinates, which a click copies where the game allows it, and its dimension. */
    public Component value(ProfileDetails.Base base, boolean swapped, int color) {
        BaseDisplay.Shown shown = BaseDisplay.shown(base, swapped);
        return factory.text(Message.plain(ProfileMessages.Menu.BASE_VALUE)
                .with("position", CopyText.of(Component.literal(shown.text()), shown.copy()).copy().withColor(color))
                .with("dimension", CopyText.of(Dimensions.coloredName(shown.dimension()), shown.dimension().identifier().toString())));
    }

    /**
     * The base as a button: left click runs {@code swap}, which the screen answers by flipping its state and drawing again; right click
     * copies the coordinates shown, for a client that can.
     */
    public UiElement.Button button(UiBuilder builder, ProfileDetails.Base base, boolean swapped, int color, Runnable swap) {
        String target = BaseDisplay.next(base, swapped).equals(Level.NETHER) ? ProfileMessages.Menu.BASE_TO_NETHER : ProfileMessages.Menu.BASE_TO_OVERWORLD;
        return builder.button(ButtonRole.TEXT, ItemStack.EMPTY, value(base, swapped, color),
                List.of(ClickHints.left(factory, target), ClickHints.right(factory, ProfileMessages.Menu.BASE_COPY)), click -> {
                    if (click.isLeft()) {
                        swap.run();
                    } else if (clipboard.copy(click.player(), BaseDisplay.shown(base, swapped).copy())) {
                        messenger.sendActionBar(click.player(), Message.info(ProfileMessages.Menu.BASE_COPIED));
                    }
                });
    }

    /** The button of a dialog that shows the other dimension; it is only meant for a base that can be swapped. */
    public DialogButton dialogButton(String key, ProfileDetails.Base base, boolean swapped) {
        return new DialogButton(key, factory.text(BaseDisplay.next(base, swapped).equals(Level.NETHER)
                ? ProfileMessages.Dialogs.BASE_TO_NETHER : ProfileMessages.Dialogs.BASE_TO_OVERWORLD));
    }
}
