package com.nexustp.access;

@FunctionalInterface
public interface PermissionResolver {
    boolean hasPermission(String permission);
}
