package utils.dataGenerator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Random;

public class DataGenerator {
    public static void generateData(CoversConfig coversConfig, HolesConfig holesConfig) throws IOException {

        Random random = new Random();

        //generate covers
        try (BufferedWriter writer = Files.newBufferedWriter(coversConfig.filePath(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (int i = 0; i < coversConfig.count(); i++) {
                int height = random.nextInt(
                        (coversConfig.maxHeight() - coversConfig.minHeight() + 1)) + coversConfig.minHeight();
                int internalRadius = random.nextInt(
                        (coversConfig.maxInternalRadius() - coversConfig.minInternalRadius() + 1)) + coversConfig.minInternalRadius();
                int externalRadius = random.nextInt(
                        (coversConfig.maxExternalRadius() - coversConfig.minExternalRadius() + 1)) + coversConfig.minExternalRadius();

                if (i < coversConfig.minZeroInternalRadiusCoversCount()) {
                    internalRadius = 0;
                }

                if (internalRadius >= externalRadius) {
                    i--;
                    continue;
                }

                String coverData = String.format("%d, %d, %d, %d", i + 1, height, internalRadius, externalRadius);
                writer.write(coverData);
                writer.newLine();
            }
        }

        //generate holes
        try (BufferedWriter writer = Files.newBufferedWriter(holesConfig.filePath(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            for (int i = 0; i < holesConfig.count(); i++) {
                int radius = random.nextInt(
                        (holesConfig.maxHoleRadius() - holesConfig.minHoleRadius() + 1)) + holesConfig.minHoleRadius();

                String holeData = String.format("%d, %d", i + 1, radius);
                writer.write(holeData);
                writer.newLine();
            }
        }
    }
}
