package com.panita.enriquecraft.core;

import com.panita.enriquecraft.Enriquecraft;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.dialog.DialogService;
import com.panita.enriquecraft.core.framework.command.CommandCatalog;
import com.panita.enriquecraft.core.framework.command.CommandRegistry;
import com.panita.enriquecraft.core.framework.inject.ServiceRegistry;
import com.panita.enriquecraft.core.framework.message.MessageCatalog;
import com.panita.enriquecraft.core.framework.module.EnriquecraftModule;
import com.panita.enriquecraft.core.gui.MenuFactory;
import com.panita.enriquecraft.core.message.ConfigReportView;
import com.panita.enriquecraft.core.message.HelpView;
import com.panita.enriquecraft.core.message.MessageFormatter;
import com.panita.enriquecraft.core.message.Messages;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.message.PlayerOnly;
import com.panita.enriquecraft.core.message.StatTrackerView;
import com.panita.enriquecraft.core.message.TpsView;
import com.panita.enriquecraft.core.message.channel.BossBarChannel;
import com.panita.enriquecraft.core.message.channel.TitleChannel;
import com.panita.enriquecraft.core.network.ClientCapabilities;
import com.panita.enriquecraft.core.network.ClientUpdates;
import com.panita.enriquecraft.core.network.ClientVersions;
import com.panita.enriquecraft.core.service.ClipboardCopier;
import com.panita.enriquecraft.core.service.HelpService;
import com.panita.enriquecraft.core.service.ServerInfoService;
import com.panita.enriquecraft.core.service.StatRanking;
import com.panita.enriquecraft.core.service.TpsMonitor;
import com.panita.enriquecraft.core.ui.ChatPrompts;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.core.ui.UiSessions;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Optional;

/**
 * The core module: messaging, help, and the general commands every other module relies on.
 */
public final class CoreModule implements EnriquecraftModule {

    @Override
    public Optional<Class<?>> messages() {
        return Optional.of(Messages.class);
    }

    @Override
    public void registerServices(ServiceRegistry services) {
        ClientCapabilities capabilities = new ClientCapabilities();
        BossBarChannel bossBars = new BossBarChannel();
        MessageFormatter formatter = new MessageFormatter(services.get(MessageCatalog.class));
        Messenger messenger = new Messenger(formatter, new TitleChannel(), bossBars);
        HelpService helpService = new HelpService(services.get(CommandCatalog.class));

        services.register(MessageFormatter.class, formatter);
        services.register(BossBarChannel.class, bossBars);
        services.register(Messenger.class, messenger);
        services.register(HelpService.class, helpService);
        services.register(HelpView.class, new HelpView(messenger, formatter, helpService));
        services.register(ConfigReportView.class, new ConfigReportView(messenger));
        MenuFactory menuFactory = new MenuFactory(formatter);
        services.register(MenuFactory.class, menuFactory);
        services.register(ClientCapabilities.class, capabilities);
        ClientVersions clientVersions = new ClientVersions();
        services.register(ClientVersions.class, clientVersions);
        services.register(ClientUpdates.class, new ClientUpdates(capabilities, clientVersions,
                FabricLoader.getInstance().getModContainer(Enriquecraft.MOD_ID).orElseThrow().getMetadata().getVersion()));
        services.register(ClipboardCopier.class, new ClipboardCopier(capabilities));
        services.register(InlineArts.class, new InlineArts(capabilities));
        ChatPrompts chatPrompts = new ChatPrompts(messenger);
        services.register(ChatPrompts.class, chatPrompts);
        UiSessions uiSessions = new UiSessions();
        services.register(UiSessions.class, uiSessions);
        services.register(UiService.class, new UiService(menuFactory, capabilities, uiSessions, chatPrompts));
        services.register(PlayerOnly.class, new PlayerOnly(messenger));
        services.register(ServerInfoService.class, new ServerInfoService());
        services.register(TpsMonitor.class, new TpsMonitor(System::nanoTime));
        services.register(TpsView.class, new TpsView(messenger));
        services.register(StatRanking.class, new StatRanking());
        services.register(StatTrackerView.class, new StatTrackerView(messenger));
        DialogService dialogs = new DialogService();
        services.register(DialogService.class, dialogs);
        CoreHooks.install(dialogs, services.get(CommandRegistry.class));
    }
}
