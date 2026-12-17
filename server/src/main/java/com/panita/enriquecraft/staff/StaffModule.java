package com.panita.enriquecraft.staff;

import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.core.framework.inject.ServiceRegistry;
import com.panita.enriquecraft.core.framework.module.EnriquecraftModule;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.service.ConfiguredSounds;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.moderation.service.VoiceChatService;
import com.panita.enriquecraft.staff.config.StaffConfig;
import com.panita.enriquecraft.staff.gui.StaffMenus;
import com.panita.enriquecraft.staff.message.CoordinateView;
import com.panita.enriquecraft.staff.message.CustomItemView;
import com.panita.enriquecraft.staff.message.DeathInventoryView;
import com.panita.enriquecraft.staff.message.StaffMessages;
import com.panita.enriquecraft.staff.message.StaffModeView;
import com.panita.enriquecraft.staff.message.WandView;
import com.panita.enriquecraft.staff.service.CoordinateService;
import com.panita.enriquecraft.staff.service.CustomItemService;
import com.panita.enriquecraft.staff.service.DeathInventoryService;
import com.panita.enriquecraft.staff.message.StatView;
import com.panita.enriquecraft.staff.service.PlayerStatistics;
import com.panita.enriquecraft.staff.service.PvpGuard;
import com.panita.enriquecraft.staff.service.StaffMode;
import com.panita.enriquecraft.staff.service.WandEffects;
import com.panita.enriquecraft.staff.service.WandItems;
import com.panita.enriquecraft.staff.service.WandReset;
import com.panita.enriquecraft.staff.service.WandService;

import java.util.Optional;

/**
 * Tools for the server staff: saved coordinates, saved custom items and death inventory
 * recovery, all under the {@code /staff} command, and the wands, which are custom items that act when they hit a player.
 * Registered after the moderation module, whose voice chat service the wands use.
 */
public final class StaffModule implements EnriquecraftModule {

    @Override
    public Optional<Class<?>> messages() {
        return Optional.of(StaffMessages.class);
    }

    @Override
    public void registerServices(ServiceRegistry services) {
        CoordinateService coordinates = new CoordinateService(services.get(WorldData.class));
        services.register(CoordinateService.class, coordinates);
        services.register(CoordinateView.class, new CoordinateView(services.get(Messenger.class), coordinates));

        WandItems wandItems = new WandItems(services.get(UiService.class).factory(), services.get(StaffConfig.class).wandLoreWidth::get);
        CustomItemService customItems = new CustomItemService(services.get(WorldData.class), wandItems::entries);
        services.register(CustomItemService.class, customItems);
        WandView wandView = new WandView(services.get(Messenger.class));
        WandEffects wandEffects = new WandEffects(services.get(WorldData.class));
        WandReset wandReset = new WandReset(wandEffects, services.get(VoiceChatService.class), wandView);
        services.register(WandReset.class, wandReset);
        services.register(PvpGuard.class, new PvpGuard(wandEffects, wandView));
        services.register(WandService.class, new WandService(services.get(StaffConfig.class),
                services.get(VoiceChatService.class), wandView, new ConfiguredSounds(), wandEffects, wandReset));
        services.register(CustomItemView.class, new CustomItemView(services.get(Messenger.class)));

        services.register(DeathInventoryService.class,
                new DeathInventoryService(services.get(WorldData.class), services.get(StaffConfig.class)));
        services.register(DeathInventoryView.class, new DeathInventoryView(services.get(Messenger.class)));

        services.register(PlayerStatistics.class, new PlayerStatistics());
        services.register(StatView.class, new StatView(services.get(Messenger.class)));

        services.register(StaffMode.class, new StaffMode());
        services.register(StaffModeView.class, new StaffModeView(services.get(Messenger.class)));

        services.register(StaffMenus.class, new StaffMenus(services.get(UiService.class),
                services.get(CoordinateService.class), services.get(CoordinateView.class),
                services.get(CustomItemService.class), services.get(CustomItemView.class),
                services.get(DeathInventoryService.class), services.get(DeathInventoryView.class)));
    }
}
