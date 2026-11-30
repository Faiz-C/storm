package org.storm.core.graphics.transform

data class RenderTransform(
    var x: Double = 0.0,
    var y: Double = 0.0,
    var width: Double = 0.0,
    var height: Double = 0.0,
    var rotation: Double = 0.0,
    var flipX: Boolean = false,
    var flipY: Boolean = false
) {

    /**
     * The x coordinate of the top left corner of the transform.
     */
    val tlx: Double get() = this.x - this.width / 2

    /**
     * The y coordinate of the top left corner of the transform.
     */
    val tly: Double get() = this.y - this.height / 2

}
