package controllers;

import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.transform.Rotate;
import models.Config;
import models.map.cells.Cell;
import models.pipes.Pipe;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static models.Config.TILE_SIZE;

/**
 * Helper class for render operations on a {@link Canvas}.
 */
public class Renderer {

    /**
     * Padding between two tiles in a queue.
     */
    private static final int QUEUE_TILE_PADDING = 8;

    /**
     * An image of a cell, with support for rotated images.
     */
    public static class CellImage {

        /**
         * Image of the cell.
         */
        @NotNull
        final Image image;
        /**
         * Rotation of the image.
         */
        final float rotation;

        /**
         * @param image    Image of the cell.
         * @param rotation Rotation of the image.
         */
        public CellImage(@NotNull Image image, float rotation) {
            this.image = image;
            this.rotation = rotation;
        }
    }

    /**
     * Sets the current rotation of a {@link GraphicsContext}.
     *
     * @param gc     Target Graphics Context.
     * @param angle  Angle to rotate the context by.
     * @param pivotX X-coordinate of the pivot point.
     * @param pivotY Y-coordinate of the pivot point.
     */
    private static void rotate(@NotNull GraphicsContext gc, double angle, double pivotX, double pivotY) {
        final var r = new Rotate(angle, pivotX, pivotY);
        gc.setTransform(r.getMxx(), r.getMyx(), r.getMxy(), r.getMyy(), r.getTx(), r.getTy());
    }

    /**
     * Draws a rotated image onto a {@link GraphicsContext}.
     *
     * @param gc    Target Graphics Context.
     * @param image Image to draw.
     * @param angle Angle to rotate the image by.
     * @param x     X-coordinate relative to the graphics context to draw the top-left of the image.
     * @param y     Y-coordinate relative to the graphics context to draw the top-left of the image.
     */
    private static void drawRotatedImage(@NotNull GraphicsContext gc, @NotNull Image image, double angle, double x, double y) {
        // TODO
        gc.save();
        rotate(gc, angle,x+image.getWidth()/2.0, y+image.getHeight()/2.0);
        gc.drawImage(image, x, y);
        gc.restore();
    }

    /**
     * Renders a map into a {@link Canvas}.
     *
     * @param canvas Canvas to render to.
     * @param map    Map to render.
     */
    public static void renderMap(@NotNull Canvas canvas, @NotNull Cell[][] map) {
        // TODO
        int numRows = map.length; // number of rows
        int numCols = map[0].length; // number of cols
        canvas.setHeight(numRows*TILE_SIZE);
        canvas.setWidth(numCols*TILE_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        for (int i=0; i<numRows; ++i) {
            for (int j=0; j<numCols; ++j) {
                Image currentImage = map[i][j].getImageRep().image;
                float currentRotate = map[i][j].getImageRep().rotation;
                // draw the image with totation
                drawRotatedImage(gc, currentImage, currentRotate, j*TILE_SIZE, i*TILE_SIZE);
            }
        }
    }

    /**
     * Renders a pipe queue into a {@link Canvas}.
     *
     * @param canvas    Canvas to render to.
     * @param pipeQueue Pipe queue to render.
     */
    public static void renderQueue(@NotNull Canvas canvas, @NotNull List<Pipe> pipeQueue) {
        // TODO
        int numPipes = pipeQueue.size();
        canvas.setWidth(numPipes*TILE_SIZE);// d
        canvas.setHeight(TILE_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        for (int i=0; i<numPipes; ++i) {
            Image currentImage = pipeQueue.get(i).getImageRep().image;
            float currentRotate = pipeQueue.get(i).getImageRep().rotation;
            // draw the image with rotation
            drawRotatedImage(gc, currentImage, currentRotate, i*TILE_SIZE, 0);
        }
    }
}
