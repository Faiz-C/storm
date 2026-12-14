package org.storm.core.transform

data class RenderTransform(
    var x: Double = 0.0,
    var y: Double = 0.0,
    var rotation: Double = 0.0,
    var xScale: Double = 1.0,
    var yScale: Double = 1.0,
    var flipX: Boolean = false,
    var flipY: Boolean = false
)
