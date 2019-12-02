package controllers;

import models.exceptions.ResourceNotFoundException;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Helper class for loading resources from the filesystem.
 */
public class ResourceLoader {

    /**
     * Path to the resources directory.
     */
    @NotNull
    private static final Path RES_PATH;

    static {
        // TODO: Initialize RES_PATH
        Path path = Paths.get("", "resources");
        if (!path.toFile().exists()) throw new RuntimeException("Cannot find resources directory");
        RES_PATH = path.toAbsolutePath();
        //RES_PATH = null;
    }

    /**
     * Retrieves a resource file from the resource directory.
     *
     * @param relativePath Path to the resource file, relative to the root of the resource directory.
     * @return Absolute path to the resource file.
     * @throws ResourceNotFoundException If the file cannot be found under the resource directory.
     */
    @NotNull
    public static String getResource(@NotNull final String relativePath) {
        // TODO
        Path path = RES_PATH.resolve(relativePath);
        if (path.toFile().exists()) return path.toAbsolutePath().toFile().toURI().toString();
        else throw new ResourceNotFoundException("Cannot find file specified: " + relativePath);
    }
}
