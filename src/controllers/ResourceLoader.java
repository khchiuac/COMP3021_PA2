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
        RES_PATH = Paths.get("resources"); // resource is a folder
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
        Path absolutePath = Paths.get(RES_PATH.toString(), relativePath);
        if (Files.exists(absolutePath)) return absolutePath.toString(); // the file can be found
        else throw new ResourceNotFoundException("File cannot be found under the resource directory."); // the file can't be found
    }
}
