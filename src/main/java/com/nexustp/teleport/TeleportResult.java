package com.nexustp.teleport;

public record TeleportResult(
        TeleportResultType type,
        String targetName,
        String subjectName,
        String serverName,
        boolean sameServer,
        boolean exactLocationTeleport) {

    public static TeleportResult failure(TeleportResultType type, String targetName, String subjectName) {
        return new TeleportResult(type, targetName, subjectName, "", false, false);
    }

    public static TeleportResult success(
            String targetName,
            String subjectName,
            String serverName,
            boolean sameServer,
            boolean exactLocationTeleport) {
        return new TeleportResult(TeleportResultType.SUCCESS, targetName, subjectName, serverName, sameServer, exactLocationTeleport);
    }

    public boolean successful() {
        return type == TeleportResultType.SUCCESS;
    }
}
