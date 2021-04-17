package com.fullsekurity.globe

object Constants {

    const val PI = 3.14159f
    const val Z_AXIS_FUDGE_FACTOR_FOR_UNSEEN_DOTS = 10.0f
    const val RADIUS_FUDGE_FACTOR_FOR_UNSEEN_DOTS = 10.0f
    const val RECYCLERVIEW_TILE_WIDTH_IN_DP = 350.0f
    const val RADIUS_FUDGE_FACTOR_FOR_CENTERING_GLOBE = 200.0f
    const val X_AXIS_FUDGE_FACTOR_FOR_AXIS_TRANSFORMATION = 40.0f
    const val Y_AXIS_FUDGE_FACTOR_FOR_AXIS_TRANSFORMATION = 240.0f
    const val X_AXIS_OFFSET_FOR_LAST_GESTURE = 20.0f
    const val Y_AXIS_OFFSET_FOR_LAST_GESTURE = 20.0f
    const val X_AXIS_TRANSFORMATION_FOR_POPUP_IN_DIP = 6.0f
    const val Y_AXIS_TRANSFORMATION_FOR_POPUP_IN_DIP = 35.0f
    const val MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE = 200
    const val IMAGE_VIEW_POPUP_WIDTH = 40.0f
    const val IMAGE_VIEW_POPUP_HEIGHT = 44.0f
    const val GLOBE_SCALE_FACTOR = 1.0f
    const val GLOBE_SCALE_MIN_MAGNIFICATION = 1.0f
    const val GLOBE_SCALE_MAX_MAGNIFICATION = 2.0f
    const val IMAGE_VIEW_POPUP_ELEVATION = 1000.0f // brings imageViewPopup to the front of the globe view
    const val LAST_GESTURE_UNDEFINED_VALUE = 0.0f
    const val GLOBE_ANIMATION_REPEAT_COUNT = 0

    // If the value of ANIMATION_CHUNK_DELAY is changed, then INITIAL_GLOBE_ANIMATION_CYCLES must also be changed
    // It is not critical to do this, because INITIAL_GLOBE_ANIMATION_CYCLES is an initial value only. The correct count will be adjusted later.
    // Below are sample paired values:
    // 400L = 23, 300L = 17, 200L = 11, 100L = 5
    const val INITIAL_GLOBE_ANIMATION_CYCLES = 4
    const val ANIMATION_CHUNK_COUNT = 8
    const val ANIMATION_CHUNK_DURATION_IN_MSECS = 50L
}
