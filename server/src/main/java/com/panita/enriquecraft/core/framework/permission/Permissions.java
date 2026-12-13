package com.panita.enriquecraft.core.framework.permission;

import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Permission nodes, checked through Fabric API's own permission API, which every permission mod (LuckPerms) answers and which 26.4
 * requires for the requirements of commands. A node is written as always, {@code enriquecraft.command.staff.coords}: Fabric API names a
 * permission with an identifier and the permission mods write it as the namespace, a dot and the path with its slashes turned into dots,
 * so the node is cut at its first dot, the rest has its dots turned into slashes, and the mods give back the node it was made of.
 * A node that cannot be an identifier (capital letters, spaces) cannot be asked of a permission mod and only the fallback decides.
 */
public final class Permissions {

    private static final String DEFAULT_NAMESPACE = "enriquecraft";

    private Permissions() {
    }

    /** The identifier a node is asked as, or empty when the node cannot be one. */
    public static Optional<Identifier> identifierOf(String node) {
        int dot = node.indexOf('.');
        String namespace = dot < 0 ? DEFAULT_NAMESPACE : node.substring(0, dot);
        String path = (dot < 0 ? node : node.substring(dot + 1)).replace('.', '/');
        return Optional.ofNullable(Identifier.tryBuild(namespace, path));
    }

    /** Whether the player or source has the permission, or is allowed by the fallback when no permission mod says. */
    public static boolean check(PermissionContextOwner owner, String node, boolean fallback) {
        return identifierOf(node).map(id -> owner.checkPermission(id, fallback)).orElse(fallback);
    }

    /** The same, where the fallback is the permission level of the game that allows it. */
    public static boolean check(PermissionContextOwner owner, String node, PermissionLevel fallback) {
        return identifierOf(node).map(id -> owner.checkPermission(id, fallback)).orElseGet(() -> owner.getPermissionContext().permissionLevel().isEqualOrHigherThan(fallback));
    }

    /** A requirement of a command that the game and the permission mods recognize; a node that cannot be asked is left to the level. */
    public static <T extends PermissionContextOwner> Predicate<T> require(String node, PermissionLevel fallback) {
        return identifierOf(node).<Predicate<T>>map(id -> PermissionPredicates.require(id, fallback))
                .orElseGet(() -> owner -> owner.getPermissionContext().permissionLevel().isEqualOrHigherThan(fallback));
    }
}
