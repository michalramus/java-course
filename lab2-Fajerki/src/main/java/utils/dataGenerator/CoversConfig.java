package utils.dataGenerator;

import java.nio.file.Path;

public record CoversConfig(int count, int minHeight, int maxHeight, int minInternalRadius, int maxInternalRadius,
                           int minExternalRadius, int maxExternalRadius, int minZeroInternalRadiusCoversCount,
                           Path filePath) {
    /**
     * @throws IllegalArgumentException
     */
    public CoversConfig {
        if (maxHeight < minHeight) {
            throw new IllegalArgumentException("maxHeight must be greater than minHeight");
        }

        if (maxInternalRadius < minInternalRadius) {
            throw new IllegalArgumentException("maxInternalRadius must be greater than minInternalRadius");
        }
        if (maxExternalRadius < minExternalRadius) {
            throw new IllegalArgumentException("maxExternalRadius must be greater than minExternalRadius");
        }

        if (minInternalRadius >= minExternalRadius) {
            throw new IllegalArgumentException("minInternalRadius must be less than minExternalRadius");
        }

        if (maxInternalRadius >= maxExternalRadius) {
            throw new IllegalArgumentException("maxInternalRadius must be less than maxExternalRadius");
        }

        if (count <= 0) {
            throw new IllegalArgumentException("count must be greater than 0");
        }

        if (minZeroInternalRadiusCoversCount < 0 || minZeroInternalRadiusCoversCount > count) {
            throw new IllegalArgumentException("minZeroInternalRadiusCoversCount must be between 0 and count");
        }

    }
}
