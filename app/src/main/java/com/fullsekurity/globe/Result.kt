package com.fullsekurity.globe

import java.io.Serializable

data class Result(
    var isRed: Boolean = false,
    var isGreen: Boolean = false
) : Serializable
