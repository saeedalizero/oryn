package com.saeedalizero.oryn;

/** Compares the numeric components of ORYN's x.y.z release versions. */
public final class UpdateVersionPolicy {
    private UpdateVersionPolicy() {
        // Utility class.
    }

    public static boolean isValid(String version) {
        return parse(version) != null;
    }

    public static boolean isNewer(String availableVersion, String installedVersion) {
        int[] available = parse(availableVersion);
        int[] installed = parse(installedVersion);
        if (available == null || installed == null) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            if (available[i] > installed[i]) {
                return true;
            }
            if (available[i] < installed[i]) {
                return false;
            }
        }
        return false;
    }

    private static int[] parse(String version) {
        if (version == null) {
            return null;
        }

        String normalized = version.startsWith("v") ? version.substring(1) : version;
        String[] parts = normalized.split("\\.", -1);
        if (parts.length != 3) {
            return null;
        }

        int[] numbers = new int[3];
        try {
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].length() == 0) {
                    return null;
                }
                for (int j = 0; j < parts[i].length(); j++) {
                    if (!Character.isDigit(parts[i].charAt(j))) {
                        return null;
                    }
                }
                numbers[i] = Integer.parseInt(parts[i]);
            }
        } catch (NumberFormatException exception) {
            return null;
        }
        return numbers;
    }
}
