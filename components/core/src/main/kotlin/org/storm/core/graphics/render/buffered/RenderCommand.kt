package org.storm.core.graphics.render.buffered

import org.storm.core.graphics.render.RenderSettings
import org.storm.core.graphics.Image as FileImage

sealed interface RenderCommand {
    // State Management
    data class ChangeSettings(val settings: RenderSettings): RenderCommand
    data class RectClip(val x: Double, val y: Double, val width: Double, val height: Double): RenderCommand
    object Save: RenderCommand
    object Restore: RenderCommand
    object Clear: RenderCommand

    // Primitives
    data class Line(val x1: Double, val y1: Double, val x2: Double, val y2: Double): RenderCommand
    data class Text(val text: String, val x: Double, val y: Double): RenderCommand
    data class Rect(val x: Double, val y: Double, val width: Double, val height: Double): RenderCommand
    data class Ellipse(val x: Double, val y: Double, val width: Double, val height: Double): RenderCommand
    data class Polygon(val coordinates: DoubleArray): RenderCommand
    data class Image(val image: FileImage, val x: Double, val y: Double): RenderCommand
}