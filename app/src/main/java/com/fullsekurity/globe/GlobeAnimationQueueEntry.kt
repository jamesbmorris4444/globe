package com.fullsekurity.globe

/**
 * Defines an animation object that will be placed into an animation queue.
 * When animation starts, this object is used to control a single animation of several in the queue
 */
data class GlobeAnimationQueueEntry (
    val originX: Float,
    val originY: Float,
    val originZ: Float,
    var finalX: Float,
    var finalY: Float,
    var finalZ: Float,
    val direction: MSPoint,
    val angle: Float,
    val clickedIndex: Int
)