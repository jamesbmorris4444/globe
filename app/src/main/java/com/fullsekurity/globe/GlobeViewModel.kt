package com.fullsekurity.globe

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.util.Pair
import android.util.TypedValue
import android.view.*
import android.view.ViewGroup
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.databinding.ObservableField
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fullsekurity.globe.Constants.ANIMATION_CHUNK_COUNT
import com.fullsekurity.globe.Constants.ANIMATION_CHUNK_DURATION_IN_MSECS
import com.fullsekurity.globe.Constants.GLOBE_ANIMATION_REPEAT_COUNT
import com.fullsekurity.globe.Constants.GLOBE_SCALE_FACTOR
import com.fullsekurity.globe.Constants.GLOBE_SCALE_MAX_MAGNIFICATION
import com.fullsekurity.globe.Constants.GLOBE_SCALE_MIN_MAGNIFICATION
import com.fullsekurity.globe.Constants.IMAGE_VIEW_POPUP_ELEVATION
import com.fullsekurity.globe.Constants.IMAGE_VIEW_POPUP_HEIGHT
import com.fullsekurity.globe.Constants.IMAGE_VIEW_POPUP_WIDTH
import com.fullsekurity.globe.Constants.INITIAL_GLOBE_ANIMATION_CYCLES
import com.fullsekurity.globe.Constants.LAST_GESTURE_UNDEFINED_VALUE
import com.fullsekurity.globe.Constants.MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE
import com.fullsekurity.globe.Constants.PI
import com.fullsekurity.globe.Constants.RADIUS_FUDGE_FACTOR_FOR_CENTERING_GLOBE
import com.fullsekurity.globe.Constants.RADIUS_FUDGE_FACTOR_FOR_UNSEEN_DOTS
import com.fullsekurity.globe.Constants.RECYCLERVIEW_TILE_WIDTH_IN_DP
import com.fullsekurity.globe.Constants.X_AXIS_FUDGE_FACTOR_FOR_AXIS_TRANSFORMATION
import com.fullsekurity.globe.Constants.X_AXIS_OFFSET_FOR_LAST_GESTURE
import com.fullsekurity.globe.Constants.X_AXIS_TRANSFORMATION_FOR_POPUP_IN_DIP
import com.fullsekurity.globe.Constants.Y_AXIS_FUDGE_FACTOR_FOR_AXIS_TRANSFORMATION
import com.fullsekurity.globe.Constants.Y_AXIS_OFFSET_FOR_LAST_GESTURE
import com.fullsekurity.globe.Constants.Y_AXIS_TRANSFORMATION_FOR_POPUP_IN_DIP
import com.fullsekurity.globe.Constants.Z_AXIS_FUDGE_FACTOR_FOR_UNSEEN_DOTS
import java.util.*
import java.util.concurrent.Semaphore


/**
 * ViewModelFactory required to pass callbacks parameter to ViewModel
 */
@Suppress("UNCHECKED_CAST")
class GlobeViewModelFactory(private val callbacks: Callbacks) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = GlobeViewModel(callbacks) as T
}

/**
 * viewModel class for the globe view.
 * The callbacks parameter provides a way for the ViewModel to access data and views in the GlobeViewActivity.
 */
@SuppressLint("ClickableViewAccessibility")
class GlobeViewModel(val callbacks: Callbacks) : AndroidViewModel(callbacks.fetchActivity().application), GlobeCallbacks, View.OnTouchListener {

    private val dotBreached = callbacks.globeView().getBreachedDrawableResId()
    private val dotRecent = callbacks.globeView().getRecentDrawableResId()
    private val dotOther = callbacks.globeView().getOtherDrawableResId()
    private val dotFiller = callbacks.globeView().getFillerDrawableResId()
    private val breachedPopup = callbacks.globeView().getBreachedPopupDrawableResId()
    private val recentPopup = callbacks.globeView().getRecentPopupDrawableResId()
    private val filledPopup = callbacks.globeView().getFilledPopupDrawableResId()
    private lateinit var dots: MutableList<ImageView>
    private var totalNumberOfGlobeDots = 0
    private var totalRealDots = 0
    private var totalFillerDots = 0
    private var radius = 0.0f
    private var globeViewLocationX = 0.0f
    private var globeViewLocationY = 0.0f
    private var globeViewHeight = 0.0f
    private var globeViewWidth = 0.0f
    private var lastGestureX = 0.0f
    private var lastGestureY = 0.0f
    private var lastImageViewClicked: ImageView? = null
    private var gestureDetector = GestureDetector(callbacks.fetchActivity(), GestureListener(this))
    private var gestureListener = View.OnTouchListener { view, event ->
        if (event.action == MotionEvent.ACTION_UP) {
            lastGestureX = 0.0f
            lastGestureY = 0.0f
        }
        onTouch(view, event)
    }
    private val MAX_CLICK_DURATION: Int = 200
    private var startClickTime: Long = 0
    private var scaleGestureDetector = ScaleGestureDetector(callbacks.fetchActivity(), ScaleListener(this))
    private var scaleFactor = GLOBE_SCALE_FACTOR
    private val globe3DTransform = Globe3DTransform()
    private lateinit var globeDataList: MutableList<GlobeModel>
    private lateinit var resultDataList: ArrayList<Result>
    var scrollToPositionOffset: Int = 0
    lateinit var randomToSortedMap: IntArray
    lateinit var sortedToRandomMap: ArrayList<Int>
    private lateinit var imageViewPopup: ImageView
    private val moveToCenterSemaphore: Semaphore = Semaphore(1)
    private var cyclesObserved = INITIAL_GLOBE_ANIMATION_CYCLES
    private lateinit var animationQueue: Array<MutableList<GlobeAnimationQueueEntry>>
    val firstCharText: ObservableField<String> = ObservableField("")

    init {
        val xyLocation: IntArray = intArrayOf(0, 0)
        val globeView = callbacks.globeView()
        globeView.setOnTouchListener(gestureListener)
        val viewTreeObserver: ViewTreeObserver = globeView.viewTreeObserver
        if (viewTreeObserver.isAlive) {
            viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    globeView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    globeView.getLocationOnScreen(xyLocation)
                    globeViewLocationX = xyLocation[0].toFloat()
                    globeViewLocationY = xyLocation[1].toFloat()
                    globeViewWidth = globeView.width.toFloat()
                    globeViewHeight = globeView.height.toFloat()
                    val recyclerViewTileWidthInPixels = convertDpToPixels(RECYCLERVIEW_TILE_WIDTH_IN_DP)
                    scrollToPositionOffset = (globeViewWidth - recyclerViewTileWidthInPixels).toInt() / 2
                    radius = (globeViewWidth - RADIUS_FUDGE_FACTOR_FOR_CENTERING_GLOBE) / 2.0f
                    imageViewPopup = ImageView(callbacks.fetchActivity())
                    val params = RelativeLayout.LayoutParams(convertDpToPixels(IMAGE_VIEW_POPUP_WIDTH).toInt(), convertDpToPixels(IMAGE_VIEW_POPUP_HEIGHT).toInt())
                    imageViewPopup.visibility = View.GONE
                    imageViewPopup.layoutParams = params
                    imageViewPopup.elevation = IMAGE_VIEW_POPUP_ELEVATION
                    getSampleList(callbacks.receivedData())
                }
            })
        }
    }

    private fun getSampleList(rawApiList: ArrayList<Result>) {
        // rawApiList is raw data from API, not sorted or randomized
        resultDataList = rawApiList

        // Restrict account dots on the globe to MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE
        // Does not sort or randomize the list
        val breachesAndRecentsList: ArrayList<Result> = arrayListOf()
        for (i in resultDataList.size - 1 downTo MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE) {
            val temp = resultDataList[i]
            if (temp.isBreaches || temp.isRecent) {
                breachesAndRecentsList.add(0, temp)
            }
        }
        for (i in resultDataList.size - 1 downTo MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE - breachesAndRecentsList.size) {
            resultDataList.removeAt(i)
        }
        resultDataList.addAll(breachesAndRecentsList)

        randomizeList(resultDataList)

        globeDataList = resultDataList.map { (GlobeModel(result = it)) } as ArrayList<GlobeModel>
        dots = mutableListOf()
        (callbacks.globeView() as ViewGroup).removeAllViews()
        totalFillerDots = MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE - globeDataList.size
        totalRealDots = globeDataList.size
        totalNumberOfGlobeDots = MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE
        val globeModel = GlobeModel(result = Result(), isAccountEmpty = true)
        for (i in 0 until totalFillerDots) {
            globeDataList.add(globeModel)
        }
        setDots()
        animationQueue = Array<MutableList<GlobeAnimationQueueEntry>>(totalNumberOfGlobeDots) { mutableListOf() }
    }

    /**
     * Scramble the globeDataList so that accounts are in a random order in the list
     */
    private fun randomizeList(list: ArrayList<Result>): ArrayList<Result> {
        val randomIntegers = randomize(list.size)
        val target: ArrayList<Result> = arrayListOf()
        for (i in randomIntegers.indices) {
            target.add(list[randomIntegers[i]])
        }
        return target
    }

    /**
     * Create an array of n random integers from 0 to n-1
     * So if n = 8, this function will return, e.g., { 4, 3, 7, 1, 0, 6, 5, 2 }
     */
    private fun randomize(n: Int): IntArray {
        val randomIntegers = IntArray(n) { it }
        val r = Random()
        for (i in n - 1 downTo 1) {
            val j = r.nextInt(i + 1)
            val temp = randomIntegers[i]
            randomIntegers[i] = randomIntegers[j]
            randomIntegers[j] = temp
        }
        return randomIntegers
    }

    /**
     * Set the single character text value at the top of the horizontal list at a given integer position
     */
    fun setFirstCharText(position: Int) {
        val title = (dots[sortedToRandomMap[position]].tag as GlobeModel).result.title
        if (title.isEmpty()) {
            firstCharText.set("-")
        } else {
            firstCharText.set(title.substring(0, 1))
        }
    }

    /**
     * Set the single character text value at the top of the horizontal list from a given string
     */
    fun setFirstCharText(title: String) {
        if (title.isEmpty()) {
            firstCharText.set("-")
        } else {
            firstCharText.set(title.substring(0, 1))
        }
    }

    /**
     * Touch event handler
     */
    override fun onTouch(view: View, ev: MotionEvent): Boolean {
        view.performClick()
        var res: Boolean = scaleGestureDetector.onTouchEvent(ev)
        if (scaleGestureDetector.isInProgress) {
            onTapDetected()
        } else {
            res = gestureDetector.onTouchEvent(ev)
        }
        return res
    }

    /**
     * This method is used to place the initial dots on the sphere.
     * This code was converted from the original Objective-C code, but the this new code sets dots from the top of the z axis
     * down instead of from the top of the y axis down
     * This is a good reference: https://stackoverflow.com/questions/9600801/evenly-distributing-n-points-on-a-sphere.
     * The algorithm is called the Fibonacci sphere algorithm.
     * Hard-coded values should never be changed.
     */
    private fun get3DCoordinate(index: Int, p1: Float, p2: Float): Triple<Float, Float, Float> {
        val z: Float = -(p2 * index.toFloat() - 1.0f + p2 / 2.0f)
        val r: Float = kotlin.math.sqrt(1.0f - z * z)
        val p3: Float = index.toFloat() * p1
        val x = kotlin.math.cos(p3) * r
        val y = kotlin.math.sin(p3) * r
        return Triple(x, y, z)
    }

    /**
     * This method returns the initial values for get3DCoordinates(). Hard-coded values should never be changed.
     */
    private fun get3DInitializers(): Pair<Float, Float> {
        return Pair (PI * (3.0f - kotlin.math.sqrt(5.0f)), 2.0f / totalNumberOfGlobeDots.toFloat())
    }

    /**
     * This method places the original dots on the globe.
     * totalNumberOfGlobeDots <= MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE
     * 0 <= fillerDots <= MAX_NUMBER_OF_ACCOUNTS_IN_GLOBE
     */
    private fun setDots() {
        val initializers = get3DInitializers()
        val p1 = initializers.first
        val p2 = initializers.second

        for (index in 0 until totalRealDots) {
            val triple = get3DCoordinate(index, p1, p2)
            val x = triple.first * radius
            val y = triple.second * radius
            val point = MSPoint(x, y,triple.third * radius)
            addDotToGlobeView(index, point)
        }
        for (index in totalRealDots until totalNumberOfGlobeDots) {
            val triple = get3DCoordinate(index, p1, p2)
            val x = triple.first * radius
            val y = triple.second * radius
            val point = MSPoint(x, y,triple.third * radius)
            addFillerDotToGlobeView(index, point)
        }
    }

    /**
     * This method adds a single dot to the surface of the globe.
     * A dot is represented by an ImageView.
     * The tag field of the ImageView holds all the account data for the dot.
     */
    private fun addDotToGlobeView(index: Int, point: MSPoint) {
        val transform = translatePointToScreenCoordinates(point)
        val imageView = makeImageView(transform.x, transform.y, transform.z)
        globeDataList[index].isAccountEmpty = false
        imageView.isEnabled = true
        imageView.tag = globeDataList[index]
        setDotColor(imageView, point.x, point.y, point.z)
        imageView.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startClickTime = Calendar.getInstance().timeInMillis
                    onTouch(callbacks.globeView(), event)
                }
                MotionEvent.ACTION_MOVE -> {
                    onTouch(callbacks.globeView(), event)
                }
                MotionEvent.ACTION_UP -> {
                    val clickDuration: Long = Calendar.getInstance().timeInMillis - startClickTime
                    if (clickDuration < MAX_CLICK_DURATION) {
                        moveToCenter(index)
                        lastImageViewClicked?.let { _ ->
                            // clear the last dot clicked here
                        }
                        lastImageViewClicked = imageView
                        setFirstCharText(randomToSortedMap[index])
                    } else {
                        lastGestureX = 0.0f
                        lastGestureY = 0.0f
                    }
                }
            }
            true
        }
        dots.add(imageView)
        (callbacks.globeView() as ViewGroup).addView(imageView)
    }

    /**
     * This method adds a single filler dot to the surface of the globe.
     * A dot is represented by an ImageView.
     */
    private fun addFillerDotToGlobeView(index: Int, point: MSPoint) {
        val transform = translatePointToScreenCoordinates(point)
        val imageView = makeImageView(transform.x, transform.y, transform.z)
        globeDataList[index].isAccountEmpty = true
        imageView.isEnabled = false
        imageView.tag = globeDataList[index]
        setFillerDotColor(imageView, point.x, point.y, point.z)
        dots.add(imageView)
        (callbacks.globeView() as ViewGroup).addView(imageView)
    }


    /**
     * This method moves the dot at sortedToRandomMap[index] to the center of the screen.
     * Called from GlobalListFragment when the user scrolls an element in the bottoms horizontal list.
     */
    fun movePointToCenterUsingMap(index: Int) {
        moveToCenter(sortedToRandomMap[index])
    }

    /**
     * This method does globe rotation to move the dot at index to the center of the screen and displays the imageView popup.
     * Hard-coded values should never be changed.
     */
    private fun moveToCenter(clickedIndex: Int) {
        if (!moveToCenterSemaphore.tryAcquire()) {
            return
        }
        val offsetX = offsetForScreenCoordinates().first
        val offsetY = offsetForScreenCoordinates().second
        var normalizedXorigin = dots[clickedIndex].x - offsetX
        var normalizedYorigin = dots[clickedIndex].y - offsetY
        var normalizedZorigin = dots[clickedIndex].z
        val chunks = ANIMATION_CHUNK_COUNT
        val chunkX: Float = normalizedXorigin / chunks
        val chunkY: Float = normalizedYorigin / chunks
        val chunkZ: Float = (radius - normalizedZorigin) / chunks
        val distance: Float = kotlin.math.sqrt(chunkX * chunkX + chunkY * chunkY + chunkZ * chunkZ)
        val direction = MSPoint(normalizedYorigin, -normalizedXorigin,0.0f)
        val angle: Float = 2.0f * kotlin.math.asin(distance / 2.0f / radius)
        val fullDistance = kotlin.math.sqrt(normalizedXorigin * normalizedXorigin + normalizedYorigin * normalizedYorigin + (radius - normalizedZorigin) * (radius - normalizedZorigin))
        val fullAngle = 2.0f * kotlin.math.asin(fullDistance / 2.0f / radius)
        for (index in 0 until totalNumberOfGlobeDots) {
            animationQueue[index].clear()
            normalizedXorigin = dots[index].x - offsetX
            normalizedYorigin = dots[index].y - offsetY
            normalizedZorigin = dots[index].z
            for (chunk in 0 until chunks) {
                animationQueue[index].add(GlobeAnimationQueueEntry(normalizedXorigin, normalizedYorigin, normalizedZorigin, 0.0f, 0.0f, 0.0f, direction, angle, clickedIndex))
                if (chunk == chunks - 1) {
                    val normalizedOrigin = MSPoint(normalizedXorigin, normalizedYorigin, normalizedZorigin)
                    val finalZeroZeroCoordinates = globe3DTransform.msPointMakeRotation(normalizedOrigin, direction, fullAngle)
                    animationQueue[index][chunk].finalX = finalZeroZeroCoordinates.x + offsetX
                    animationQueue[index][chunk].finalY = finalZeroZeroCoordinates.y + offsetY
                    animationQueue[index][chunk].finalZ = finalZeroZeroCoordinates.z
                }
            }
        }
        runAnimationQueue(animationQueue)
    }

    private fun doPostAnimation(index: Int) {
        if (imageViewPopup.parent != null) {
            (imageViewPopup.parent as ViewGroup).removeView(imageViewPopup)
        }
        (callbacks.globeView() as ViewGroup).addView(imageViewPopup)
        imageViewPopup.visibility = View.VISIBLE
        imageViewPopup.x = offsetForScreenCoordinates().first - convertDpToPixels(X_AXIS_TRANSFORMATION_FOR_POPUP_IN_DIP)
        imageViewPopup.y = offsetForScreenCoordinates().second - convertDpToPixels(Y_AXIS_TRANSFORMATION_FOR_POPUP_IN_DIP)
        val drawableRes = when {
            (dots[index].tag as GlobeModel).result.isBreaches -> {
                breachedPopup
            }
            (dots[index].tag as GlobeModel).result.isRecent -> {
                recentPopup
            }
            else -> {
                filledPopup
            }
        }
        imageViewPopup.setImageResource(drawableRes)
    }

    /**
     * Return a Float value result in pixels given an input Float value in units of DIP (Device-Independent Pixels)
     */
    private fun convertDpToPixels(dp: Float): Float {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, callbacks.fetchActivity().resources.displayMetrics)
    }

    /**
     * This method returns the x and y offset values used to transform between a zero-zero coordinate system and the Android coordinate system.
     */
    private fun offsetForScreenCoordinates(): Pair<Float, Float> {
        val fudgeX = X_AXIS_FUDGE_FACTOR_FOR_AXIS_TRANSFORMATION
        val fudgeY = Y_AXIS_FUDGE_FACTOR_FOR_AXIS_TRANSFORMATION
        return Pair(globeViewLocationX + globeViewWidth / 2 - fudgeX, globeViewHeight / 2 - fudgeY)
    }

    /**
     * This method transforms a point on a zero-zero coordinate system to a point on an Android screen position.
     * Rotations are done on a zero-zero coordinate system, but must be transformed to the Android coordinate system to display properly on a device.
     */
    private fun translatePointToScreenCoordinates(point: MSPoint): MSPoint {
        val x = point.x + offsetForScreenCoordinates().first
        val y = point.y + offsetForScreenCoordinates().second
        return MSPoint(x, y, point.z)
    }

    /**
     * This method transforms a point on an Android screen position to a point in a zero-zero coordinate system.
     * Rotations are done on a zero-zero coordinate system, but must be transformed from the Android coordinate system to allow rotation of the globe.
     */
    private fun translatePointToZeroZeroCenter(point: MSPoint): MSPoint {
        val x = point.x - offsetForScreenCoordinates().first
        val y = point.y - offsetForScreenCoordinates().second
        return MSPoint(x, y, point.z)
    }

    /**
     * Return the ImageView for a single dot.
     */
    private fun makeImageView(x: Float, y: Float, z: Float): ImageView {
        val vp: LinearLayout.LayoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        val imageView = ImageView(callbacks.fetchActivity())
        imageView.layoutParams = vp
        imageView.x = x
        imageView.y = y
        imageView.z = z
        return imageView
    }

    /**
     * This method performs the 3D rotation for a single dot.
     */
    private fun updateFrameOfPoint(index: Int, direction: MSPoint, angle: Float) {
        val point = MSPoint(dots[index].x, dots[index].y, dots[index].z)
        val nPoint = translatePointToZeroZeroCenter(point)
        val rPoint = globe3DTransform.msPointMakeRotation(nPoint, direction, angle)
        setLocationOfDot(rPoint, index)
    }

    /**
     * This method sets the color of the dot as determine by breached, recent, filled (active, but not enabled), or empty (not active).
     */
    private fun setDotColorForImageView(imageView: ImageView) {
        val drawableRes: Int = if ((imageView.tag as GlobeModel).isAccountEmpty) {
            dotFiller
        } else {
            when {
                (imageView.tag as GlobeModel).result.isBreaches -> {
                    dotBreached
                }
                (imageView.tag as GlobeModel).result.isRecent -> {
                    dotRecent
                }
                else -> {
                    dotOther
                }
            }
        }
        imageView.setImageResource(drawableRes)
        (imageView.tag as GlobeModel).dotColor = drawableRes
        imageView.isEnabled = true
    }

    /**
     * Returns true if the dot is on the back side of the globe (-z axis) and thus cannot be seen, i.e. is unseen
     */
    private fun dotIsUnseen(x: Float, y: Float, z: Float): Boolean {
        val radiusPoint = kotlin.math.sqrt(x * x + y * y)
        return radiusPoint <= (radius - RADIUS_FUDGE_FACTOR_FOR_UNSEEN_DOTS) && z < -Z_AXIS_FUDGE_FACTOR_FOR_UNSEEN_DOTS
    }

    /**
     * This method sets the color of the dot as determine by breached, recent, filled (active, but not enabled), or empty (not active).
     */
    private fun setDotColor(imageView: ImageView, pointX: Float, pointY: Float, pointZ: Float) {
        if (dotIsUnseen(pointX, pointY, pointZ)) {
            val drawableRes: Int = if ((imageView.tag as GlobeModel).isAccountEmpty) {
                R.drawable.globe_dot_filler_back
            } else {
                when {
                    (imageView.tag as GlobeModel).result.isBreaches -> {
                        R.drawable.globe_dot_breached_back
                    }
                    (imageView.tag as GlobeModel).result.isRecent -> {
                        R.drawable.globe_dot_recent_back
                    }
                    else -> {
                        R.drawable.globe_dot_other_back
                    }
                }
            }
            imageView.setImageResource(drawableRes)
            imageView.isEnabled = false
        } else {
            setDotColorForImageView(imageView)
        }
    }

    /**
     * This method sets the color of the filler dots.
     */
    private fun setFillerDotColor(imageView: ImageView, pointX: Float, pointY: Float, pointZ: Float) {
        val drawableRes: Int = if (dotIsUnseen(pointX, pointY, pointZ)) {
            R.drawable.globe_dot_filler_back
        } else {
            dotFiller
        }
        imageView.setImageResource(drawableRes)
        (imageView.tag as GlobeModel).dotColor = drawableRes
        imageView.isEnabled = false
    }

    /**
     * This method sets the x, y, and z locations for an ImageView representing a single dot.
     */
    private fun setLocationOfDot(destinationPoint: MSPoint, index: Int) {
        val nPoint = translatePointToScreenCoordinates(destinationPoint)
        setDotColor(dots[index], destinationPoint.x, destinationPoint.y, destinationPoint.z)
        dots[index].x = nPoint.x
        dots[index].y = nPoint.y
        dots[index].z = nPoint.z
    }

    private fun runAnimationQueue(animationQueue: Array<MutableList<GlobeAnimationQueueEntry>>) {
        for (index in animationQueue.indices) {
            var originX = animationQueue[index][0].originX
            var originY = animationQueue[index][0].originY
            var originZ = animationQueue[index][0].originZ
            for (chunk in 0 until ANIMATION_CHUNK_COUNT) {
                val queuePointZeroCoordinates = MSPoint(originX, originY, originZ)
                val destinationPointZeroCoordinates = globe3DTransform.msPointMakeRotation(queuePointZeroCoordinates, animationQueue[index][chunk].direction, animationQueue[index][chunk].angle)
                dots[index].z = destinationPointZeroCoordinates.z
                val destinationX = destinationPointZeroCoordinates.x
                val destinationY = destinationPointZeroCoordinates.y
                val destinationZ = destinationPointZeroCoordinates.z
                onAnimationStart(
                    index,
                    animationQueue[index][chunk].clickedIndex,
                    chunk,
                    chunk * ANIMATION_CHUNK_DURATION_IN_MSECS,
                    originX,
                    originY,
                    originZ,
                    destinationX,
                    destinationY,
                    destinationZ,
                    animationQueue[index][chunk].finalX,
                    animationQueue[index][chunk].finalY,
                    animationQueue[index][chunk].finalZ)
                originX = destinationX
                originY = destinationY
                originZ = destinationZ
            }
        }
    }

    /**
     * Animates globe rotation as a result of clicking a dot or scrolling the bottom horizontal list, but not used for gestures.
     * The parameters destinationX and destinationY are on a screen coordinate system.
     * The z-axis values are always on a zero-zero coordinate system.
     */
    private fun onAnimationStart(
        index: Int, clickedIndex: Int,
        animationCounter: Int,
        delay: Long,
        originX: Float,
        originY: Float,
        originZ: Float,
        destinationX: Float,
        destinationY: Float,
        destinationZ: Float,
        finalX: Float,
        finalY: Float,
        finalZ: Float) {

        val animatorListener: Animator.AnimatorListener
        var toggle = false
        val offsetX = offsetForScreenCoordinates().first
        val offsetY = offsetForScreenCoordinates().second
        var incrementalPositionX = originX
        var incrementalPositionY = originY
        var incrementalPositionZ = originZ
        val incrementZ = (destinationZ - originZ) / cyclesObserved
        val dotAnimatorX = ValueAnimator.ofFloat(originX + offsetX, destinationX + offsetX)
        val dotAnimatorY = ValueAnimator.ofFloat(originY + offsetY, destinationY + offsetY)
        var cycleCounter = 0
        dotAnimatorX.duration = ANIMATION_CHUNK_DURATION_IN_MSECS
        dotAnimatorY.duration = ANIMATION_CHUNK_DURATION_IN_MSECS
        dotAnimatorX.repeatCount = GLOBE_ANIMATION_REPEAT_COUNT
        dotAnimatorY.repeatCount = GLOBE_ANIMATION_REPEAT_COUNT
        dotAnimatorX.startDelay = delay
        dotAnimatorY.startDelay = delay
        imageViewPopup.visibility = View.GONE
        val animatorSet = AnimatorSet()
        if (animationCounter == ANIMATION_CHUNK_COUNT - 1) {
            animatorListener = object : Animator.AnimatorListener {
                override fun onAnimationEnd(p0: Animator?) {
                    // This log statement is needed to determine the cycle count for animation
//                    Log.d("CYCLES", String.format("animation cycles=%d", cycleCounter))
                    cyclesObserved = cycleCounter
                    doPostAnimation(clickedIndex)
                    if (index == totalNumberOfGlobeDots - 1) {
                        moveToCenterSemaphore.release()
                    }
                    dots[index].x = finalX
                    dots[index].y = finalY
                    dots[index].z = finalZ
                }
                override fun onAnimationStart(p0: Animator?) { }
                override fun onAnimationCancel(p0: Animator?) { }
                override fun onAnimationRepeat(p0: Animator?) { }
            }
            animatorSet.addListener(animatorListener)
        }
        dotAnimatorX.addUpdateListener {
            dots[index].translationX = it.animatedValue as Float
            incrementalPositionX = dots[index].translationX - offsetX
            if (toggle) {
                setDotColor(dots[index], incrementalPositionX, incrementalPositionY, incrementalPositionZ)
                incrementalPositionZ += incrementZ
            }
            toggle = !toggle
        }
        dotAnimatorY.addUpdateListener {
            dots[index].translationY = it.animatedValue as Float
            incrementalPositionY = dots[index].translationY - offsetY
            if (toggle) {
                setDotColor(dots[index], incrementalPositionX, incrementalPositionY, incrementalPositionZ)
                incrementalPositionZ += incrementZ
            }
            toggle = !toggle
            cycleCounter += 1
        }
        animatorSet.play(dotAnimatorX).with(dotAnimatorY)
        animatorSet.start()
    }

    /**
     * Handles the rotation of the globe as the result of a swipe gesture. This method is called continuously many times during a swipe gesture, but the first swipe gesture event is different.
     * The conditional statement handles the first swipe event by moving the last gesture x and y locations to a (faked) point near the x and y values of the first scroll event. For the
     * first scroll gesture event, there is no good value for the last gesture point, so this action is required to make it appear as if the (faked) last gesture point is near the first x and y gesture point.
     * Hard-coded values should never be changed.
     */
    override fun onScrollDetected(currentX: Float, currentY: Float) {
        if (lastGestureX == LAST_GESTURE_UNDEFINED_VALUE && lastGestureY == LAST_GESTURE_UNDEFINED_VALUE) {
            lastGestureX = currentX - X_AXIS_OFFSET_FOR_LAST_GESTURE
            lastGestureY = currentY - Y_AXIS_OFFSET_FOR_LAST_GESTURE
        }
        val direction = MSPoint(lastGestureY - currentY,currentX - lastGestureX,0.0f)
        val distance: Float = kotlin.math.sqrt(direction.x * direction.x + direction.y * direction.y)
        val angle: Float = distance / radius
        for (dotIndex in 0 until totalNumberOfGlobeDots) {
            updateFrameOfPoint(dotIndex, direction, angle)
        }
        lastGestureX = currentX
        lastGestureY = currentY
        imageViewPopup.visibility = View.GONE
    }

    /**
     * Reset the last gesture position at the end of a swipe.
     */
    override fun onFlingDetected(currentX: Float, currentY: Float) {
        lastGestureX = LAST_GESTURE_UNDEFINED_VALUE
        lastGestureY = LAST_GESTURE_UNDEFINED_VALUE
    }

    /**
     * Handle zooming.
     */
    override fun onScaleDetected(scaleGestureDetector: ScaleGestureDetector) {
        scaleFactor *= scaleGestureDetector.scaleFactor
        scaleFactor = kotlin.math.max(GLOBE_SCALE_MIN_MAGNIFICATION, kotlin.math.min(scaleFactor, GLOBE_SCALE_MAX_MAGNIFICATION))
        callbacks.globeView().scaleX = scaleFactor
        callbacks.globeView().scaleY = scaleFactor
    }

    private fun onTapDetected() {
        gestureListener = View.OnTouchListener { view, event -> onTouch(view, event) }
    }
}

class GestureListener(private val callbacks: GlobeCallbacks) : GestureDetector.SimpleOnGestureListener() {
    /**
     * Handle scroll events for globe rotation while swiPIng. Called many times during a swipe gesture.
     */
    override fun onScroll(e1: MotionEvent, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
        callbacks.onScrollDetected(e2.x, e2.y)
        return true
    }

    /**
     * Handle fling events for globe rotation while swiPIng. Called one time after all scroll events have occurred.
     */
    override fun onFling(e1: MotionEvent, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
        callbacks.onFlingDetected(e2.x, e2.y)
        return true
    }

    /**
     * Handles an initial finger touch. Must always return true.
     */
    override fun onDown(e: MotionEvent?): Boolean {
        return true
    }
}

/**
 * Zoom listener.
 */
private class ScaleListener(val callbacks: GlobeCallbacks) : ScaleGestureDetector.SimpleOnScaleGestureListener() {
    override fun onScale(scaleGestureDetector: ScaleGestureDetector): Boolean {
        callbacks.onScaleDetected(scaleGestureDetector)
        return true
    }
}

interface GlobeCallbacks {
    fun onFlingDetected(currentX: Float, currentY: Float)
    fun onScrollDetected(currentX: Float, currentY: Float)
    fun onScaleDetected(scaleGestureDetector: ScaleGestureDetector)
}
