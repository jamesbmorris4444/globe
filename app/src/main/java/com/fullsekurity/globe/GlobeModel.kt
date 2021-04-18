package com.fullsekurity.globe

/**
 * This class is the data model for the globe view.
 * It uses Result as a sub-Object to ensure compatibility with account data structures
 */
data class GlobeModel(var isAccountEmpty: Boolean = false, var dotColor: Int = R.drawable.globe_dot_other, val dotData: DotData)