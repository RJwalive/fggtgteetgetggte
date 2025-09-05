package net.rj.client.bedrock.pojo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import net.rj.rjlib;

@Environment(EnvType.CLIENT)
public enum BedrockVersion {

    LEGACY("1.10.0"),

    NEW(">=1.12.0");

    private final VersionPredicate versionRange;

    BedrockVersion(String version) {
        this.versionRange = createFromVersionSpec(version);
    }

    public static boolean isNewVersion(BedrockModelPOJO bedrockModel) {
        Version inputVersion;
        try {
            inputVersion = Version.parse(bedrockModel.getFormatVersion());
        } catch (VersionParsingException e) {
            throw new RuntimeException(e);
        }
        return NEW.versionRange.test(inputVersion);
    }

    public static boolean isLegacyVersion(BedrockModelPOJO bedrockModel) {
        Version inputVersion;
        try {
            inputVersion = Version.parse(bedrockModel.getFormatVersion());
        } catch (VersionParsingException e) {
            throw new RuntimeException(e);
        }
        return LEGACY.versionRange.test(inputVersion);
    }

    private static VersionPredicate createFromVersionSpec(final String spec) {
        try {
            return VersionPredicate.parse(spec);
        } catch (VersionParsingException e) {
            rjlib.LOGGER.error("Failed to parse version spec {}", spec, e);
            throw new RuntimeException("Failed to parse spec", e);
        }
    }
}