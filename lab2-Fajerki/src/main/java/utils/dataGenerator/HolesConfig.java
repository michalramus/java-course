package utils.dataGenerator;

import java.nio.file.Path;

public record HolesConfig(int count, int minHoleRadius, int maxHoleRadius, Path filePath) {
    /**
     * @throws IllegalArgumentException
     */
    public HolesConfig {

        if (maxHoleRadius < minHoleRadius) {
            throw new IllegalArgumentException("maxHoleSize must be greater than minHoleSize");

        }

        if (count <= 0) {
            throw new IllegalArgumentException("holesCount must be greater than 0");
        }

    }
}
