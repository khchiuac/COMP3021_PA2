package io;

import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A serializer for converting {@link GameProperties} into a map file.
 */
public class Serializer {

    /**
     * Path to the map to serialize to.
     */
    @NotNull
    private Path path;

    public Serializer(@NotNull final Path path) {
        this.path = path;
    }

    /**
     * Serializes a {@link GameProperties} object and saves it into a file.
     *
     * @param prop {@link GameProperties} object to serialize and save.
     * @throws IOException if an I/O exception has occurred.
     */
    public void serializeGameProp(@NotNull final GameProperties prop) throws IOException {
        // TODO
        try {
            BufferedWriter writer = Files.newBufferedWriter(path); // create the BufferedWriter
            writer.write(String.valueOf(prop.rows));
            writer.newLine();
            writer.write(String.valueOf(prop.cols));
            writer.newLine();
            writer.write(String.valueOf(prop.delay));
            writer.newLine();
            for (int i=0; i<prop.rows; ++i) {
                for (int j=0; j<prop.cols; ++j) {
                    writer.write(prop.cells[i][j].toSerializedRep());
                }
                writer.newLine();
            }
            writer.close();
        }
        catch (IOException ex) { // throw IOException
            throw ex;
        }
    }
}
