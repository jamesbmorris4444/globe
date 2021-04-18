package com.fullsekurity.globe

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.fullsekurity.globe.databinding.ActivityMainBinding
import kotlinx.android.synthetic.main.activity_main.*
import java.util.*

/**
 * Main activity for the globe view screen.
 */
class MainActivity : AppCompatActivity(), Callbacks {

    lateinit var globeViewModel: GlobeViewModel
    private lateinit var activityGlobeViewBinding: ActivityMainBinding
    private lateinit var receivedData: ArrayList<DotData>
    private var pendingBreachResolution = false
    private var accountIdForResolution: Int = 0
    private var breachIdForResolution: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityGlobeViewBinding = DataBindingUtil.setContentView(
            this,
            R.layout.activity_main
        ) as ActivityMainBinding
        activityGlobeViewBinding.lifecycleOwner = this
        globeViewModel = ViewModelProvider(this, GlobeViewModelFactory(this)).get(GlobeViewModel::class.java)
        activityGlobeViewBinding.globeViewModel = globeViewModel
        createResultList()
    }

    private fun createResultList() {
        receivedData = arrayListOf()
        for (index in 0 until 20) {
            receivedData.add(DotData(isRed = true))
        }
        for (index in 0 until 40) {
            receivedData.add(DotData(isGreen = true))
        }
        for (index in 0 until 40) {
            receivedData.add(DotData(isRed = false, isGreen = false))
        }
    }

    /**
     * Handle back button.
     */
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    /**
     * Handle close button click.
     */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish()
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * Return this activity.
     */
    override fun fetchActivity(): MainActivity = this

    /**
     * Return the root view for this activity's topmost view.
     */
    override fun fetchRootView(): View = activityGlobeViewBinding.root

    /**
     * Return the reference to the globe view element in the main view
     */
    override fun globeView(): GlobeView = main_globe_frame

    /**
     * Return the reference to the GlobeViewModel
     */
    override fun globeViewModel(): GlobeViewModel = globeViewModel

    /**
     * Return the reference to the data received from List View scan results
     */
    override fun receivedData(): ArrayList<DotData> = receivedData

    override fun getBreachResolutionDetails(): Triple<Boolean, Int, Int> {
        return Triple(pendingBreachResolution, accountIdForResolution, breachIdForResolution)
    }

    override fun setPendingResolution(pending: Boolean) {
        pendingBreachResolution = pending
    }
}

interface Callbacks {
    fun fetchActivity(): MainActivity
    fun fetchRootView(): View
    fun globeView(): GlobeView
    fun globeViewModel(): GlobeViewModel
    fun receivedData(): ArrayList<DotData>
    fun getBreachResolutionDetails(): Triple<Boolean, Int, Int>
    fun setPendingResolution(pending: Boolean)
}