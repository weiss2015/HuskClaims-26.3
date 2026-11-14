/*
 * This file is part of HuskClaims, licensed under the Apache License 2.0.
 *
 *  Copyright (c) William278 <will27528@gmail.com>
 *  Copyright (c) contributors
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package net.william278.huskclaims.hook;

import net.william278.huskclaims.BukkitHuskClaims;
import net.william278.huskclaims.HuskClaims;
import net.william278.huskclaims.user.OnlineUser;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.jetbrains.annotations.NotNull;

@PluginHook(
        name = "Essentials",
        register = PluginHook.Register.ON_ENABLE
)
public class BukkitEssentialsHook extends EssentialsHook {

    private CommandListener listener;

    public BukkitEssentialsHook(@NotNull HuskClaims plugin) {
        super(plugin);
    }

    @Override
    public void load() throws IllegalStateException {
        super.load();
        listener = new CommandListener(this);
        ((BukkitHuskClaims) plugin).getServer().getPluginManager().registerEvents(listener, (BukkitHuskClaims) plugin);
    }

    @Override
    public void unload() {
        super.unload();
        if (listener != null) {
            HandlerList.unregisterAll(listener);
            listener = null;
        }
    }

    public static class CommandListener implements Listener {
        private final BukkitEssentialsHook hook;

        public CommandListener(@NotNull BukkitEssentialsHook hook) {
            this.hook = hook;
        }

        @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
        public void onLocationCommand(@NotNull PlayerCommandPreprocessEvent event) {
            if (!hook.isLocationCommand(event.getMessage())) {
                return;
            }
            final OnlineUser user = ((BukkitHuskClaims) hook.getPlugin()).getOnlineUser(event.getPlayer());
            if (hook.cancelSetLocationAt(user, BukkitHuskClaims.Adapter.adapt(event.getPlayer().getLocation()))) {
                event.setCancelled(true);
            }
        }
    }

}
