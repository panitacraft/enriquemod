package com.panita.enriquecraft.team.listeners;

import com.panita.enriquecraft.core.framework.listener.ModListener;
import com.panita.enriquecraft.core.framework.reload.ReloadHooks;
import com.panita.enriquecraft.team.service.TeamEmblemSync;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/** The moments the emblems of the teams are read without anyone looking at a team: the server started and a reload. */
public final class TeamEmblemListener implements ModListener {

    private final TeamEmblemSync sync;
    private final ReloadHooks reloads;

    public TeamEmblemListener(TeamEmblemSync sync, ReloadHooks reloads) {
        this.sync = sync;
        this.reloads = reloads;
    }

    @Override
    public void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(sync::refresh);
        reloads.onReload(source -> sync.refresh(source.getServer()));
    }
}
