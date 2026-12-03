package org.storm.core.graphics.transform

data class RenderTransform(
    var x: Double = 0.0,
    var y: Double = 0.0,
    var rotation: Double = 0.0,
    var flipX: Boolean = false,
    var flipY: Boolean = false
)
