package com.panita.enriquecraft.core.message;

import com.panita.enriquecraft.core.service.StatRanking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.stats.Stat;

import java.util.List;

/** Shows a ranking of players by a statistic, ten to a page, with links to the other pages. Presentation only. */
public final class StatTrackerView {

    /** How many players a page lists. */
    public static final int PAGE_SIZE = 10;

    private final Messenger messenger;

    public StatTrackerView(Messenger messenger) {
        this.messenger = messenger;
    }

    /** The number of pages a ranking of this many players takes. */
    public static int pagesOf(int players) {
        return Math.max(1, (players + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    /**
     * @param typed  the statistic as the player wrote it, which the links to the other pages repeat
     * @param amount the number of players the ranking was asked for
     * @param page   the page to show, from 1; it must exist
     */
    public void page(CommandSourceStack source, Stat<?> stat, String typed, int amount, List<StatRanking.Entry> ranking, int page) {
        int pages = pagesOf(ranking.size());
        messenger.send(source, Message.plain(Messages.StatTracker.HEADER)
                .with("amount", ranking.size()).with("stat", typed).with("page", page).with("pages", pages));
        int first = (page - 1) * PAGE_SIZE;
        for (int index = first; index < Math.min(ranking.size(), first + PAGE_SIZE); index++) {
            StatRanking.Entry entry = ranking.get(index);
            messenger.send(source, Message.plain(Messages.StatTracker.ROW)
                    .with("rank", index + 1).with("player", entry.name()).with("value", stat.format(entry.value())));
        }
        if (pages > 1) {
            messenger.send(source, navigation(typed, amount, page, pages));
        }
    }

    public void unknown(CommandSourceStack source, String typed) {
        messenger.send(source, Message.plain(Messages.StatTracker.UNKNOWN).prefixed().with("stat", typed));
    }

    public void empty(CommandSourceStack source, String typed) {
        messenger.send(source, Message.plain(Messages.StatTracker.EMPTY).prefixed().with("stat", typed));
    }

    public void noSuchPage(CommandSourceStack source, int page, int pages) {
        messenger.send(source, Message.plain(Messages.StatTracker.BAD_PAGE).prefixed().with("page", page).with("pages", pages));
    }

    public void notAllowed(CommandSourceStack source) {
        messenger.send(source, Message.plain(Messages.StatTracker.NOT_ALLOWED).prefixed());
    }

    /** The links to the previous and the next page, which run the same command with another page. */
    private Message navigation(String typed, int amount, int page, int pages) {
        Component previous = page > 1 ? link(Messages.StatTracker.PREVIOUS, typed, amount, page - 1) : Component.empty();
        Component next = page < pages ? link(Messages.StatTracker.NEXT, typed, amount, page + 1) : Component.empty();
        String template = page > 1 && page < pages ? "{previous} <dark_gray>|</dark_gray> {next}" : "{previous}{next}";
        return Message.plain(template).with("previous", previous).with("next", next);
    }

    private Component link(String label, String typed, int amount, int page) {
        String command = "/stattracker " + typed + " " + amount + " " + page;
        Component hover = messenger.format(Message.plain(Messages.StatTracker.GO_TO_PAGE).with("page", page));
        return messenger.format(Message.plain(label)).copy().withStyle(style -> style
                .withClickEvent(new ClickEvent.RunCommand(command)).withHoverEvent(new HoverEvent.ShowText(hover)));
    }
}
