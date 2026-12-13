package com.treasure.xuper.ui.splash

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.treasure.basic.SharedKey
import com.treasure.basic.helper.SharePreferenceManager
import com.treasure.xuper.R

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.activity_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        animateLogo(view)
        routeAfterDelay()
    }

    private fun animateLogo(view: View) {
        val logo = view.findViewById<ImageView>(R.id.ivSplashLogo)
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.82f, 1f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.82f, 1f),
                ObjectAnimator.ofFloat(logo, View.ALPHA, 0.5f, 1f),
            )
            duration = 800L
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun routeAfterDelay() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isAdded) return@postDelayed

            val loggedIn = SharePreferenceManager.getBoolean(SharedKey.KEY_LOGGED_IN, false)
            val action = if (loggedIn) {
                R.id.action_splash_to_home
            } else {
                R.id.action_splash_to_login
            }
            findNavController().navigate(action)
        }, 1000L)
    }
}
