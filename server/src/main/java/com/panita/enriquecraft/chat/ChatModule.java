package com.panita.enriquecraft.chat;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.channel.ChannelRegistry;
import com.panita.enriquecraft.chat.channel.ChannelSelection;
import com.panita.enriquecraft.chat.channel.RoutedChannels;
import com.panita.enriquecraft.chat.config.ChatConfig;
import com.panita.enriquecraft.chat.data.KnownSkins;
import com.panita.enriquecraft.chat.message.AfkView;
import com.panita.enriquecraft.chat.message.ChatMessages;
import com.panita.enriquecraft.chat.message.ChatView;
import com.panita.enriquecraft.chat.message.CoordinateShareView;
import com.panita.enriquecraft.chat.message.CoordinateToolsView;
import com.panita.enriquecraft.chat.message.HeadTooltip;
import com.panita.enriquecraft.chat.message.IgnoreView;
import com.panita.enriquecraft.chat.message.NicknameView;
import com.panita.enriquecraft.chat.message.PrivateMessageView;
import com.panita.enriquecraft.chat.message.RankTooltip;
import com.panita.enriquecraft.chat.message.SenderNameView;
import com.panita.enriquecraft.chat.message.SudoView;
import com.panita.enriquecraft.chat.message.SystemMessageView;
import com.panita.enriquecraft.chat.message.TotemAlertView;
import com.panita.enriquecraft.chat.message.UpdateNoticeView;
import com.panita.enriquecraft.chat.message.WelcomeView;
import com.panita.enriquecraft.chat.service.AfkService;
import com.panita.enriquecraft.chat.service.ChatHeads;
import com.panita.enriquecraft.chat.service.ClientNames;
import com.panita.enriquecraft.chat.service.CoordinateSharing;
import com.panita.enriquecraft.chat.service.CoordinateTools;
import com.panita.enriquecraft.chat.service.ChatPlaceholders;
import com.panita.enriquecraft.chat.service.ChatService;
import com.panita.enriquecraft.chat.service.NameChanges;
import com.panita.enriquecraft.chat.service.NicknameService;
import com.panita.enriquecraft.chat.service.NameTags;
import com.panita.enriquecraft.chat.service.TabNames;
import com.panita.enriquecraft.link.service.LinkedPlayers;
import com.panita.enriquecraft.chat.service.TotemAlerts;
import com.panita.enriquecraft.chat.service.UpdateNotices;
import com.panita.enriquecraft.chat.service.Mentions;
import com.panita.enriquecraft.chat.service.MotdService;
import com.panita.enriquecraft.chat.service.PingSounds;
import com.panita.enriquecraft.chat.service.PrivateMessagePings;
import com.panita.enriquecraft.chat.service.PrivateMessages;
import com.panita.enriquecraft.chat.service.ReplyTracker;
import com.panita.enriquecraft.core.service.ClipboardCopier;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.chat.service.SkinMemory;
import com.panita.enriquecraft.chat.service.SudoService;
import com.panita.enriquecraft.chat.service.SystemMessageClassifier;
import com.panita.enriquecraft.chat.service.SystemMessages;
import com.panita.enriquecraft.chat.service.DiscordDirectory;
import com.panita.enriquecraft.chat.service.ExternalEmojis;
import com.panita.enriquecraft.chat.service.IgnoreActions;
import com.panita.enriquecraft.chat.service.IgnoreResolver;
import com.panita.enriquecraft.chat.service.IgnoreService;
import com.panita.enriquecraft.chat.service.KnownPlayers;
import com.panita.enriquecraft.chat.text.ChatTextParser;
import com.panita.enriquecraft.chat.text.EmojiCatalog;
import com.panita.enriquecraft.chat.text.LinkDetector;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.framework.message.MessageCatalog;
import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.core.framework.inject.ServiceRegistry;
import com.panita.enriquecraft.core.framework.module.EnriquecraftModule;
import com.panita.enriquecraft.core.message.Message;
import com.panita.enriquecraft.core.message.MessageFormatter;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.network.ClientUpdates;
import com.panita.enriquecraft.moderation.service.MuteService;

import java.time.Instant;
import java.util.Optional;

/**
 * Everything the server says in chat: how lines look, channels, nicknames, private messages, shared coordinates and the messages about
 * players coming and going. It decides how things are shown and never what players may do in the world.
 */
public final class ChatModule implements EnriquecraftModule {

    private static final String SKINS_FILE = "known_skins.snbt";

    @Override
    public Optional<Class<?>> messages() {
        return Optional.of(ChatMessages.class);
    }

    @Override
    public void registerServices(ServiceRegistry services) {
        ChatConfig config = services.get(ChatConfig.class);
        MessageFormatter formatter = services.get(MessageFormatter.class);

        EmojiCatalog emojis = new EmojiCatalog(config.emojis::get, text -> formatter.format(Message.plain(text)));
        LinkDetector links = new LinkDetector(() -> formatter.format(Message.plain(ChatMessages.Format.LINK_TOOLTIP)));
        ChatTextParser parser = new ChatTextParser(emojis, links);
        ChannelRegistry channels = new ChannelRegistry(config.channels::get);

        RoutedChannels routedChannels = new RoutedChannels();
        services.register(RoutedChannels.class, routedChannels);
        ChannelSelection selection = new ChannelSelection(channels, routedChannels);
        NicknameService nicknames = new NicknameService(services.get(WorldData.class), parser, config, Instant::now);
        Messenger messenger = services.get(Messenger.class);
        AfkService afk = new AfkService(System::currentTimeMillis, config.afkEnabled::get, config.afkTimeoutSeconds::get, config.afkColor::get);
        var knownSkins = services.get(WorldData.class).register(SKINS_FILE, KnownSkins.CODEC, KnownSkins.EMPTY);
        SkinMemory skins = new SkinMemory(knownSkins::get, knownSkins::set);
        ChatHeads heads = new ChatHeads(config.heads::get, skins, new HeadTooltip(formatter));
        ChatPlaceholders placeholders = new ChatPlaceholders(nicknames, selection, services.get(InlineArts.class), config,
                new RankTooltip(config.tooltipWidth::get), afk, formatter, heads);
        SenderNameView names = new SenderNameView(messenger, nicknames, afk, placeholders::hasRank, channels);
        ChatView view = new ChatView(messenger, names, heads, services.get(InlineArts.class));
        HeldPlayers held = services.get(HeldPlayers.class);
        MuteService mutes = services.get(MuteService.class);
        ConfiguredSounds sounds = new ConfiguredSounds();
        PingSounds pingSounds = new PingSounds();
        IgnoreService ignores = new IgnoreService(services.get(WorldData.class));
        ExternalEmojis externalEmojis = new ExternalEmojis();
        services.register(ExternalEmojis.class, externalEmojis);
        // The link module loads after chat, so the Discord side of a name is asked for only when a player ignores someone
        DiscordDirectory discordMembers = name -> services.get(LinkedPlayers.class).byName(name)
                .map(linked -> new DiscordDirectory.Member(linked.ign(), linked.discordId()));
        ChatService chat = new ChatService(parser, view, held, selection, mutes, new Mentions(config, nicknames, sounds, pingSounds), ignores, externalEmojis);
        ReplyTracker replies = new ReplyTracker();
        PrivateMessages privateMessages = new PrivateMessages(parser, externalEmojis,
                new PrivateMessageView(messenger, names, services.get(InlineArts.class)), replies, held, mutes,
                new PrivateMessagePings(config, sounds, pingSounds), ignores);

        services.register(ChatTextParser.class, parser);
        services.register(ChannelRegistry.class, channels);
        services.register(ChannelSelection.class, selection);
        services.register(SkinMemory.class, skins);
        services.register(ChatHeads.class, heads);
        services.register(SenderNameView.class, names);
        services.register(ChatView.class, view);
        services.register(ChatService.class, chat);
        services.register(ReplyTracker.class, replies);
        services.register(PrivateMessages.class, privateMessages);
        services.register(NicknameService.class, nicknames);
        services.register(NicknameView.class, new NicknameView(messenger, config));
        services.register(ClientNames.class, new ClientNames(nicknames));
        services.register(KnownPlayers.class, new KnownPlayers());
        services.register(AfkService.class, afk);
        placeholders.register();
        SystemMessages systemMessages = new SystemMessages(new SystemMessageClassifier(), new SystemMessageView(messenger, heads, names), config, held);
        services.register(WelcomeView.class, new WelcomeView(messenger));
        services.register(UpdateNotices.class, new UpdateNotices(config, services.get(ClientUpdates.class), new UpdateNoticeView(messenger)));
        services.register(SudoService.class, new SudoService(chat, selection, held, new SudoView(messenger)));
        TabNames tabNames = new TabNames(messenger, services.get(InlineArts.class), config, held, new NameChanges());
        services.register(TabNames.class, tabNames);
        services.register(NameTags.class, new NameTags(messenger, services.get(InlineArts.class), config, held, services.get(ClientNames.class),
                services.get(MessageCatalog.class)));
        services.register(CoordinateSharing.class, new CoordinateSharing(config, held, mutes, new CoordinateShareView(messenger), sounds, ignores));
        services.register(CoordinateTools.class, new CoordinateTools(services.get(ClipboardCopier.class), new CoordinateToolsView(messenger)));
        services.register(PingSounds.class, pingSounds);
        services.register(AfkView.class, new AfkView(messenger, names));
        services.register(TotemAlerts.class, new TotemAlerts(config, held, new TotemAlertView(messenger, heads, names), sounds));
        services.register(IgnoreService.class, ignores);
        services.register(IgnoreActions.class, new IgnoreActions(new IgnoreResolver(services.get(KnownPlayers.class), nicknames, discordMembers), ignores, config));
        services.register(IgnoreView.class, new IgnoreView(messenger));
        MotdService motd = new MotdService(formatter, config);
        services.register(MotdService.class, motd);
        ChatHooks.install(nicknames, systemMessages, privateMessages, chat, motd, tabNames);
    }
}
