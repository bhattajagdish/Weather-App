package com.bca6jagdish.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;

public class AnimationHelper {
    
    private Context context;
    
    public AnimationHelper(Context context) {
        this.context = context;
    }
    
    public void animateWeatherIcon(View view) {
        // Scale animation for weather icon
        ScaleAnimation scaleAnimation = new ScaleAnimation(
                0.8f, 1.0f, 0.8f, 1.0f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        scaleAnimation.setDuration(1000);
        scaleAnimation.setInterpolator(new BounceInterpolator());
        view.startAnimation(scaleAnimation);
    }
    
    public void animateTemperatureDisplay(View view) {
        // Fade in animation for temperature
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        fadeIn.setDuration(800);
        fadeIn.setStartDelay(200);
        fadeIn.start();
    }
    
    public void animateMetricCards(ViewGroup container) {
        int childCount = container.getChildCount();
        
        for (int i = 0; i < childCount; i++) {
            View child = container.getChildAt(i);
            
            // Slide up animation
            TranslateAnimation slideUp = new TranslateAnimation(
                    0, 0,
                    100, 0);
            slideUp.setDuration(600);
            slideUp.setStartOffset(i * 100);
            slideUp.setFillAfter(true);
            
            child.startAnimation(slideUp);
        }
    }
    
    public void animateHourlyForecast(ViewGroup container) {
        int childCount = container.getChildCount();
        
        for (int i = 0; i < childCount; i++) {
            View child = container.getChildAt(i);
            
            // Slide in from left
            TranslateAnimation slideIn = new TranslateAnimation(
                    -100, 0,
                    0, 0);
            slideIn.setDuration(400);
            slideIn.setStartOffset(i * 50);
            slideIn.setFillAfter(true);
            
            child.startAnimation(slideIn);
        }
    }
    
    public void animateForecastCardExpansion(View cardView, boolean expand) {
        int targetHeight = expand ? 
                context.getResources().getDimensionPixelSize(R.dimen.forecast_card_expanded_height) :
                context.getResources().getDimensionPixelSize(R.dimen.forecast_card_collapsed_height);
        
        ObjectAnimator animator = ObjectAnimator.ofInt(cardView, "height", targetHeight);
        animator.setDuration(300);
        animator.start();
    }
    
    public void animateButtonClick(View view) {
        // Scale down and up animation
        ObjectAnimator scaleDown = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 0.95f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 0.95f);
        
        scaleDown.setDuration(100);
        scaleDownY.setDuration(100);
        
        scaleDown.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                ObjectAnimator scaleUp = ObjectAnimator.ofFloat(view, View.SCALE_X, 0.95f, 1f);
                ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 0.95f, 1f);
                scaleUp.setDuration(100);
                scaleUpY.setDuration(100);
                scaleUp.start();
                scaleUpY.start();
            }
        });
        
        scaleDown.start();
        scaleDownY.start();
    }
    
    public void animateRadarSweep(View view) {
        // Rotate animation for radar sweep
        ObjectAnimator rotate = ObjectAnimator.ofFloat(view, View.ROTATION, 0f, 360f);
        rotate.setDuration(3000);
        rotate.setRepeatCount(ObjectAnimator.INFINITE);
        rotate.setRepeatMode(ObjectAnimator.RESTART);
        rotate.start();
    }
    
    public void animateStormPulse(View view) {
        // Scale pulse animation
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.2f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.2f, 1f);
        
        scaleX.setDuration(2000);
        scaleY.setDuration(2000);
        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        
        scaleX.start();
        scaleY.start();
    }
    
    public void animateChartEntry(View view) {
        // Fade in with slide up
        view.setAlpha(0f);
        view.setTranslationY(50f);
        
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        ObjectAnimator slideUp = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 50f, 0f);
        
        fadeIn.setDuration(500);
        slideUp.setDuration(500);
        
        fadeIn.start();
        slideUp.start();
    }
    
    public void animateLoading(View view) {
        // Rotate animation for loading
        ObjectAnimator rotate = ObjectAnimator.ofFloat(view, View.ROTATION, 0f, 360f);
        rotate.setDuration(1000);
        rotate.setRepeatCount(ObjectAnimator.INFINITE);
        rotate.start();
    }
    
    public void animateSuccess(View view) {
        // Bounce animation for success
        ScaleAnimation bounce = new ScaleAnimation(
                1f, 1.2f, 1f, 1.2f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        bounce.setDuration(200);
        bounce.setRepeatCount(2);
        bounce.setRepeatMode(Animation.REVERSE);
        view.startAnimation(bounce);
    }
    
    public void animateError(View view) {
        // Shake animation for error
        TranslateAnimation shake = new TranslateAnimation(
                0, 10, 0, 0);
        shake.setDuration(50);
        shake.setRepeatCount(5);
        shake.setRepeatMode(Animation.REVERSE);
        view.startAnimation(shake);
    }
    
    public void animateSlideInFromRight(View view) {
        view.setTranslationX(300f);
        view.setAlpha(0f);
        
        ObjectAnimator slideIn = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 300f, 0f);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f);
        
        slideIn.setDuration(300);
        fadeIn.setDuration(300);
        
        slideIn.start();
        fadeIn.start();
    }
    
    public void animateSlideOutToLeft(View view) {
        ObjectAnimator slideOut = ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 0f, -300f);
        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f);
        
        slideOut.setDuration(300);
        fadeOut.setDuration(300);
        
        slideOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                view.setVisibility(View.GONE);
            }
        });
        
        slideOut.start();
        fadeOut.start();
    }
}