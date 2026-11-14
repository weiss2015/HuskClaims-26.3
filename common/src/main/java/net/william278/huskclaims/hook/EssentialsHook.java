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

import net.kyori.adventure.key.Key;
import net.william278.cloplib.operation.Operation;
import net.william278.cloplib.operation.OperationType;
import net.william278.huskclaims.HuskClaims;
import net.william278.huskclaims.claim.Claim;
import net.william278.huskclaims.position.Position;
import net.william278.huskclaims.user.OnlineUser;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public abstract class EssentialsHook extends Hook {

    private static final Key OPERATION_TYPE_KEY = Key.key("essentials", "set_location");

    @Nullable
    private OperationType setLocationOperation;

    protected EssentialsHook(@NotNull HuskClaims plugin) {
        super(plugin);
    }

    @Override
    public void load() {
        // Register operation type
        setLocationOperation = plugin.getOperationListener().createOperationType(OPERATION_TYPE_KEY);
        plugin.getOperationListener().registerOperationType(setLocationOperation);
    }

    @Override
    public void unload() {
        // No resources to release
    }

    /**
     * Check whether a chat message is a command that sets a location at the sender's position (e.g. {@code /sethome})
     *
     * @param message the raw command message, including the leading slash
     * @return {@code true} if the command is configured as a location-setting command
     */
    public boolean isLocationCommand(@NotNull String message) {
        if (!message.startsWith("/")) {
            return false;
        }

        // Strip arguments and any plugin namespace (e.g. essentials:sethome)
        String label = message.substring(1).split("\\s+", 2)[0].toLowerCase(Locale.ENGLISH);
        final int namespaceSeparator = label.lastIndexOf(':');
        if (namespaceSeparator >= 0) {
            label = label.substring(namespaceSeparator + 1);
        }

        final String finalLabel = label;
        return plugin.getSettings().getHooks().getEssentials().getLocationCommands().stream()
                .anyMatch(command -> command.toLowerCase(Locale.ENGLISH).equals(finalLabel));
    }

    /**
     * Cancel setting a location at the given position if the user is not permitted to do so.
     * Claim owners are always permitted to set locations within their own claims.
     *
     * @param user     the user setting the location
     * @param position the position the location is set at
     * @return {@code true} if the operation should be cancelled
     */
    protected boolean cancelSetLocationAt(@NotNull OnlineUser user, @NotNull Position position) {
        if (setLocationOperation == null) {
            return false;
        }
        final boolean ownsClaim = plugin.getClaimWorld(position.getWorld())
                .flatMap(world -> world.getClaimAt(position))
                .flatMap(Claim::getOwner)
                .map(owner -> owner.equals(user.getUuid()))
                .orElse(false);
        return !ownsClaim && plugin.cancelOperation(Operation.of(user, setLocationOperation, position));
    }

}
