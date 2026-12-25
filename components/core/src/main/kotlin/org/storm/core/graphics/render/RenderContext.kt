package org.storm.core.graphics.render

import org.storm.core.graphics.Image
import org.storm.core.graphics.render.brush.Color
import org.storm.core.graphics.render.brush.Font

/**
 * High level API for render requests for the current frame. Game entities use this render content to the screen.
 */
abstract class RenderContext {

    var settings: RenderSettings = RenderSettings()
        protected set

    protected val settingHistory: ArrayDeque<RenderSettings> = ArrayDeque()

    /**
     * Executes the given block of code using the given brush settings.
     *
     * @param thickness the thickness of the brush stroke
     * @param color the colour of the brush
     * @param fill whether to fill shapes (true) or just draw outlines (false)
     * @param font the font to use for text
     * @param alpha the global alpha value of the context
     * @param block the block of code to run with these settings
     */
    fun withSettings(
        thickness: Double = this.settings.thickness,
        color: Color = this.settings.color,
        fill: Boolean = this.settings.fill,
        font: Font = this.settings.font,
        alpha: Double = this.settings.alpha,
        block: RenderContext.() -> Unit
    ) {
        val newSettings = this.settings.copy(
            thickness = thickness,
            color = color,
            fill = fill,
            font = font,
            alpha = alpha
        )

        try {
            this.settingHistory.add(this.settings)
            this.settings = newSettings
            onSettingsChange(this.settings)
            block()
        } finally {
            this.settings = this.settingHistory.removeLast()
            onSettingsChange(this.settings)
        }
    }

    /**
     * Triggered whenever settings are adjusted to allow for an implementation to take needed actions.
     *
     * @param settings the new Settings
     */
    abstract fun onSettingsChange(settings: RenderSettings)

    /**
     * Creates a rectangular clipping boundary such that anything outside it does not get rendered.
     *
     * @param x x coordinate of the top left corner of the clipping boundary
     * @param y y coordinate of the top left corner of the clipping boundary
     * @param width width of the clipping boundary
     * @param height height of the clipping boundary
     * @param block the rendering code to execute within this boundary
     */
    abstract fun withRectClip(x: Double, y: Double, width: Double, height: Double, block: RenderContext.() -> Unit)

    /**
     * Draws a line from (x1, y1) to (x2, y2)
     *
     * @param x1 x coordinate of the starting point in pixels
     * @param y1 y coordinate of the starting point in pixels
     * @param x2 x coordinate of the ending point in pixels
     * @param y2 y coordinate of the ending point in pixels
     */
    abstract fun drawLine(x1: Double, y1: Double, x2: Double, y2: Double)

    /**
     * Draws the given text onto the screen starting at the given coordinates.
     *
     * @param text the text to draw onto the screen
     * @param x the x coordinate of the top left corner to start drawing the text from in pixels
     * @param y the y coordinate of the top left corner to start drawing the text from in pixels
     */
    abstract fun drawText(text: String, x: Double, y: Double)

    /**
     * Draws a rectangle with the given x and y coordinates with the given width and height.
     *
     * @param x x coordinate of the top left corner in pixels
     * @param y y coordinate of the top left corner in pixels
     * @param width width of the rectangle in pixels
     * @param height height of the rectangle in pixels
     */
    abstract fun drawRect(x: Double, y: Double, width: Double, height: Double)

    /**
     * Draws an ellipse with the given x and y coordinates with the given width and height.
     *
     * @param x x coordinate of the center in pixels
     * @param y x coordinate of the center in pixels
     * @param width width of the ellipse in pixels
     * @param height height of the ellipse in pixels
     */
    abstract fun drawEllipse(x: Double, y: Double, width: Double, height: Double)

    /**
     * Draws a polygon from the given array of interweaved [x1, y1, x2, y2, ...] coordinates. The coordinate pairs
     * should be the vertices of the polygon in *clockwise* order.
     *
     * @param coordinates an interweaved array of vertex coordinates
     */
    abstract fun drawPolygon(coordinates: DoubleArray)

    /**
     * Draws the given Image at the given coordinates. The coordinates represent the top left corner of the Image.
     *
     * @param image the Image to draw
     * @param x x coordinate in pixels of the top left corner
     * @param y y coordinate in pixels of the top left corner
     */
    abstract fun drawImage(image: Image, x: Double, y: Double)

}