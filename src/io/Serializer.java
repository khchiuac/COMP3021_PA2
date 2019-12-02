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
            /*File file = path.toFile();
            if (file.exists()) file.delete();
            file.createNewFile();
            BufferedWriter writer = new BufferedWriter(new PrintWriter(file));*/

            // write the rows in GameProperty
            //writer.write("# rows\n");
            writer.write(String.valueOf(prop.rows));
            writer.newLine();

            // write the cols in GameProperty
            //writer.write("# cols\n");
            writer.write(String.valueOf(prop.cols));
            writer.newLine();

            // write the delays in GameProperty
            //writer.write("# delay before first flow\n");
            writer.write(String.valueOf(prop.delay));
            writer.newLine();

            // write the map in GameProperty
            //writer.write("# map\n");
            for (int i=0; i<prop.rows; ++i) { // write row by row
                for (int j=0; j<prop.cols; ++j) {
                    writer.write(prop.cells[i][j].toSingleChar());
                }
                writer.newLine();
            }
            writer.close();
            //writer.write("\n");

            /*// write the pipes list in GameProperty
            writer.write("# optional: list of pipes to start with\n");
            writer.write("# TR: Top-Right, TL: Top-Left, BL: Bottom-Left, BR: Bottom-Right, CR: Cross\n");
            for (int i=0; i<prop.pipes.size(); ++i) {
                writer.write(prop.pipes.get(i).toSerializedRep());
                if (i!=prop.pipes.size()) writer.write(", ");
            }*/
        }
        catch (IOException ex) { // throw IOException
            throw ex;
        }
    }
}
