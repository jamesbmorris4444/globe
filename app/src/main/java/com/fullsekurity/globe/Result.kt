package com.fullsekurity.globe

import java.io.Serializable

data class Result(
    var isBreaches: Boolean = false,
    var isRecent: Boolean = false,
    var title: String = ""
) : Serializable
