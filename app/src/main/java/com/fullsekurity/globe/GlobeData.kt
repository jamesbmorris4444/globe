package com.fullsekurity.globe

class GlobeData(var dotColor: Int, val contactData: ArrayList<String>) {

    private var originalDotColor = dotColor

    fun isEmptyContact(): Boolean {
        return contactData[0].isEmpty()
    }

    fun setNewDotColor(incomingColor: Int) {
        dotColor = incomingColor
    }

    fun resetNewDotColorForClick() {
        dotColor = originalDotColor
    }

    fun getAccountName(): String {
        return contactData[0]
    }

    fun getAccountLocation(): String {
        return contactData[5]
    }

    fun getAccountWaysToShare(): String {
        return contactData[8]
    }

}