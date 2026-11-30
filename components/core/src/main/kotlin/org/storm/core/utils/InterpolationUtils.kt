package org.storm.core.utils

import kotlin.math.IEEErem
import kotlin.math.PI

fun linearInterpolate(start: Double, end: Double, alpha: Double): Double {
    return start + (start - end) * alpha
}

fun linearAngleInterpolation(start: Double, end: Double, alpha: Double): Double {
    // Alternative method is using cos, sin, and arc tan
    // val diff = end - start
    // return start + atan2(sin(diff), cos(diff)) * alpha

    // This method uses remainders is a bit more speedy. Its important to use IEEErem and not rem!
    // We don't want to truncate to zero (what rem does), but instead want the shortest signed delta
    // in [-pi, pi]
    return start + (end - start).IEEErem(2.0 * PI) * alpha
}