package com.panita.enriquecraft.core.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.panita.enriquecraft.compat.ServerCompat;
import com.panita.enriquecraft.core.framework.command.CommandPermissions;
import com.panita.enriquecraft.core.framework.command.CommandSpec;
import com.panita.enriquecraft.core.framework.command.CommandSuggestions;
import com.panita.enriquecraft.core.framework.command.ModCommand;
import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.message.StatTrackerView;
import com.panita.enriquecraft.core.service.StatCatalog;
import com.panita.enriquecraft.core.service.StatRanking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.stats.Stat;

import java.util.List;
import java.util.Optional;

/**
 * {@code /stattracker <statistic> <results> [page]}: the players with the most of a statistic, such as {@code play_time} or
 * {@code deaths}, listed in the chat ten to a page with links to the other pages. The statistic is the short name of a general one or
 * the name the scoreboard gives any statistic. It is clickable, since the links of the pages run it, so it checks the permission itself.
 */
@CommandSpec(name = "stattracker", description = Messages.StatTracker.DESCRIPTION, clickable = true)
public final class StatTrackerCommand implements ModCommand {

    private static final List<String> PATH = List.of("stattracker");
    private static final String STATISTIC = "statistic";
    private static final String RESULTS = "results";
    private static final String PAGE = "page";

    private final StatRanking ranking;
    private final StatTrackerView view;

    public StatTrackerCommand(StatRanking ranking, StatTrackerView view) {
        this.ranking = ranking;
        this.view = view;
    }

    @Override
    public void configure(LiteralArgumentBuilder<CommandSourceStack> builder) {
        builder.then(Commands.argument(STATISTIC, ServerCompat.get().stringArgument())
                .suggests(CommandSuggestions.custom((source, suggestions) -> CommandSuggestions.suggest(StatCatalog.shortNames(), suggestions)))
                .then(Commands.argument(RESULTS, ServerCompat.get().integerArgument(1, StatRanking.MAX_RESULTS))
                        .executes(context -> show(context, 1))
                        .then(Commands.argument(PAGE, ServerCompat.get().integerArgument(1))
                                .executes(context -> show(context, IntegerArgumentType.getInteger(context, PAGE))))));
    }

    private int show(CommandContext<CommandSourceStack> context, int page) {
        CommandSourceStack source = context.getSource();
        if (!CommandPermissions.canUse(source, PATH, PermissionLevel.ALL)) {
            view.notAllowed(source);
            return 0;
        }
        String typed = StringArgumentType.getString(context, STATISTIC);
        Optional<Stat<?>> stat = StatCatalog.find(typed);
        if (stat.isEmpty()) {
            view.unknown(source, typed);
            return 0;
        }
        int results = IntegerArgumentType.getInteger(context, RESULTS);
        List<StatRanking.Entry> top = ranking.top(source.getServer(), stat.get(), results);
        if (top.isEmpty()) {
            view.empty(source, typed);
            return 0;
        }
        int pages = StatTrackerView.pagesOf(top.size());
        if (page > pages) {
            view.noSuchPage(source, page, pages);
            return 0;
        }
        view.page(source, stat.get(), typed, results, top, page);
        return top.size();
    }
}
