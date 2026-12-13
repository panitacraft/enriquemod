package com.panita.enriquecraft.profile;

import com.panita.enriquecraft.auth.service.HeldPlayers;
import com.panita.enriquecraft.chat.service.PingSounds;
import com.panita.enriquecraft.chat.service.SkinMemory;
import com.panita.enriquecraft.core.art.InlineArts;
import com.panita.enriquecraft.core.dialog.DialogService;
import com.panita.enriquecraft.core.framework.data.WorldData;
import com.panita.enriquecraft.core.framework.inject.ServiceRegistry;
import com.panita.enriquecraft.core.framework.module.EnriquecraftModule;
import com.panita.enriquecraft.core.message.Messenger;
import com.panita.enriquecraft.core.ui.UiService;
import com.panita.enriquecraft.link.client.ApiAccess;
import com.panita.enriquecraft.link.config.LinkConfig;
import com.panita.enriquecraft.link.service.LinkedPlayers;
import com.panita.enriquecraft.profile.client.HttpEmblemApi;
import com.panita.enriquecraft.profile.config.ProfileConfig;
import com.panita.enriquecraft.profile.data.CachedProfiles;
import com.panita.enriquecraft.profile.data.EmblemSelections;
import com.panita.enriquecraft.profile.data.ProfileDetailsBook;
import com.panita.enriquecraft.core.service.ClipboardCopier;
import com.panita.enriquecraft.profile.gui.BaseSwapView;
import com.panita.enriquecraft.profile.gui.OpenMenus;
import com.panita.enriquecraft.profile.gui.ProfileMenus;
import com.panita.enriquecraft.profile.message.ProfileMessages;
import com.panita.enriquecraft.profile.message.ProfileView;
import com.panita.enriquecraft.profile.message.EmblemTooltip;
import com.panita.enriquecraft.profile.service.EmblemCatalog;
import com.panita.enriquecraft.profile.service.EmblemPlaceholders;
import com.panita.enriquecraft.profile.service.EmblemResolver;
import com.panita.enriquecraft.profile.service.LocatorBarService;
import com.panita.enriquecraft.profile.service.ProfileCache;
import com.panita.enriquecraft.profile.service.ProfileDetailsService;
import com.panita.enriquecraft.profile.service.ProfileLoader;
import com.panita.enriquecraft.profile.service.ProfileRefresher;
import com.panita.enriquecraft.profile.service.ProfileService;
import com.panita.enriquecraft.profile.service.ProfileSubjects;
import com.panita.enriquecraft.profile.service.RefreshCooldown;

import java.time.Instant;
import java.util.Optional;

/**
 * What a player shows of their Panita profile on this server: the emblems of the edition next to their name, and the menu where
 * they choose them. It only reads the Panita API; what a player chooses to show is kept by the mod.
 */
public final class ProfileModule implements EnriquecraftModule {

    private static final String SELECTIONS_FILE = "emblem_selections.snbt";
    private static final String CACHE_FILE = "profile_cache.snbt";
    private static final String DETAILS_FILE = "profile_details.snbt";

    @Override
    public Optional<Class<?>> messages() {
        return Optional.of(ProfileMessages.class);
    }

    @Override
    public void registerServices(ServiceRegistry services) {
        ProfileConfig config = services.get(ProfileConfig.class);
        var selections = services.get(WorldData.class).register(SELECTIONS_FILE, EmblemSelections.CODEC, EmblemSelections.EMPTY);

        var cached = services.get(WorldData.class).register(CACHE_FILE, CachedProfiles.CODEC, CachedProfiles.EMPTY);
        ProfileCache cache = new ProfileCache(Instant::now, cached::get, cached::set);
        EmblemResolver resolver = new EmblemResolver(config);
        HttpEmblemApi emblemApi = new HttpEmblemApi(services.get(ApiAccess.class));
        EmblemCatalog catalog = new EmblemCatalog(emblemApi, config.editionId::get, Instant::now);
        LinkedPlayers linked = services.get(LinkedPlayers.class);
        ProfileService profiles = new ProfileService(cache, resolver, catalog, linked, selections::get, selections::set, Instant::now,
                config.prankCooldownSeconds::get);
        var details = services.get(WorldData.class).register(DETAILS_FILE, ProfileDetailsBook.CODEC, ProfileDetailsBook.EMPTY);
        ProfileDetailsService detailsService = new ProfileDetailsService(linked, details::get, details::set);
        ProfileLoader loader = new ProfileLoader(emblemApi, linked, cache, config.editionId::get);
        RefreshCooldown cooldown = new RefreshCooldown(config.refreshCooldownSeconds::get, Instant::now);

        EmblemTooltip tooltip = new EmblemTooltip(config.tooltipWidth::get, services.get(InlineArts.class));
        EmblemPlaceholders placeholders = new EmblemPlaceholders(profiles, tooltip, services.get(InlineArts.class));
        placeholders.register();
        services.register(EmblemPlaceholders.class, placeholders);

        OpenMenus openMenus = new OpenMenus();
        profiles.onUpdated(player -> openMenus.refresh(player.getUUID()));

        services.register(EmblemTooltip.class, tooltip);
        services.register(EmblemResolver.class, resolver);
        services.register(ProfileService.class, profiles);
        services.register(ProfileDetailsService.class, detailsService);
        services.get(PingSounds.class).decideBy(player -> detailsService.detailsOf(player).pingSounds());
        LocatorBarService locatorBar = new LocatorBarService(player -> detailsService.detailsOf(player).shareLocation());
        services.register(LocatorBarService.class, locatorBar);
        services.register(RefreshCooldown.class, cooldown);
        ProfileRefresher refresher = new ProfileRefresher(loader, profiles, cooldown, config.cacheSeconds::get,
                services.get(LinkConfig.class).autoFetch::get);
        ProfileView view = new ProfileView(services.get(Messenger.class));

        services.register(ProfileView.class, view);
        services.register(ProfileRefresher.class, refresher);
        BaseSwapView baseSwap = new BaseSwapView(services.get(UiService.class).factory(), services.get(ClipboardCopier.class), services.get(Messenger.class));
        ProfileSubjects subjects = new ProfileSubjects(profiles, detailsService, services.get(HeldPlayers.class), services.get(SkinMemory.class));
        services.register(ProfileSubjects.class, subjects);
        services.register(BaseSwapView.class, baseSwap);
        services.register(ProfileMenus.class, new ProfileMenus(services.get(UiService.class), profiles, refresher, view, tooltip, config,
                services.get(Messenger.class), openMenus, subjects, detailsService, locatorBar, services.get(DialogService.class), baseSwap));
    }
}
