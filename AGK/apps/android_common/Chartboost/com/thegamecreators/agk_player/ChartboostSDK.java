package com.thegamecreators.agk_player;

import static com.thegamecreators.agk_player.AGKHelper.g_pAct;

import android.app.Activity;
import android.util.Log;

import com.chartboost.sdk.Chartboost;
import com.chartboost.sdk.ads.Interstitial;
import com.chartboost.sdk.ads.Rewarded;
import com.chartboost.sdk.callbacks.InterstitialCallback;
import com.chartboost.sdk.callbacks.RewardedCallback;
import com.chartboost.sdk.events.CacheError;
import com.chartboost.sdk.events.CacheEvent;
import com.chartboost.sdk.events.ClickError;
import com.chartboost.sdk.events.ClickEvent;
import com.chartboost.sdk.events.DismissEvent;
import com.chartboost.sdk.events.ExpirationEvent;
import com.chartboost.sdk.events.ImpressionEvent;
import com.chartboost.sdk.events.RewardEvent;
import com.chartboost.sdk.events.ShowError;
import com.chartboost.sdk.events.ShowEvent;
import com.chartboost.sdk.privacy.model.CCPA;
import com.chartboost.sdk.privacy.model.COPPA;
import com.chartboost.sdk.privacy.model.GDPR;

// Chartboost SDK 9: ads are objects with callbacks instead of the static Chartboost 8 delegate
class RunnableChartboost implements Runnable
{
    static final String LOCATION_DEFAULT = "Default";

    public Activity act;
    public int action = 0;
    public static volatile int caching = 0;
    public static volatile int cached = 0;
    public static volatile int rewardCached = 0;
    public static volatile int rewardCaching = 0;
    public static String AppID;
    public static String AppSig;

    static Interstitial interstitial = null;
    static Rewarded rewarded = null;

    static final InterstitialCallback interstitialCallback = new InterstitialCallback() {
        @Override
        public void onAdLoaded( CacheEvent event, CacheError error ) {
            caching = 0;
            if ( error == null ) {
                Log.i("Chartboost", "Interstitial cached");
                cached = 1;
            } else {
                cached = 0;
                Log.e("Chartboost", "Interstitial failed to load: " + error.toString());
            }
        }

        @Override
        public void onAdRequestedToShow( ShowEvent event ) {}

        @Override
        public void onAdShown( ShowEvent event, ShowError error ) {
            if ( error == null ) Log.i("Chartboost", "Interstitial displayed");
            else Log.e("Chartboost", "Interstitial failed to show: " + error.toString());
        }

        @Override
        public void onAdClicked( ClickEvent event, ClickError error ) {}

        @Override
        public void onImpressionRecorded( ImpressionEvent event ) {}

        @Override
        public void onAdExpired( ExpirationEvent event ) {
            cached = 0;
        }

        @Override
        public void onAdDismiss( DismissEvent event ) {
            Log.i("Chartboost", "Interstitial dismissed");
            CacheInterstitial();
        }
    };

    static final RewardedCallback rewardedCallback = new RewardedCallback() {
        @Override
        public void onAdLoaded( CacheEvent event, CacheError error ) {
            rewardCaching = 0;
            if ( error == null ) {
                Log.i("Chartboost", "Reward video cached");
                rewardCached = 1;
            } else {
                rewardCached = 0;
                Log.i("Chartboost", "Reward video failed to load: " + error.toString());
            }
        }

        @Override
        public void onAdRequestedToShow( ShowEvent event ) {}

        @Override
        public void onAdShown( ShowEvent event, ShowError error ) {
            if ( error == null ) Log.i("Chartboost", "Reward video displayed");
            else Log.e("Chartboost", "Reward video failed to show: " + error.toString());
        }

        @Override
        public void onAdClicked( ClickEvent event, ClickError error ) {
            Log.i("Chartboost", "Reward video clicked");
        }

        @Override
        public void onImpressionRecorded( ImpressionEvent event ) {}

        @Override
        public void onAdExpired( ExpirationEvent event ) {
            rewardCached = 0;
        }

        @Override
        public void onAdDismiss( DismissEvent event ) {
            Log.i("Chartboost", "Reward video dismissed");
            CacheRewarded();
        }

        @Override
        public void onRewardEarned( RewardEvent event ) {
            Log.i("Chartboost", "Reward video rewarded");
            ChartboostSDK.m_iRewardAdRewardedChartboost = 1;
        }
    };

    static void CacheInterstitial()
    {
        if ( !Chartboost.isSdkStarted() ) return;
        if ( interstitial == null ) interstitial = new Interstitial( LOCATION_DEFAULT, interstitialCallback, null );
        if ( interstitial.isCached() ) { cached = 1; return; }
        if ( caching == 1 ) return;
        cached = 0;
        caching = 1;
        interstitial.cache();
    }

    static void CacheRewarded()
    {
        if ( !Chartboost.isSdkStarted() ) return;
        if ( rewarded == null ) rewarded = new Rewarded( LOCATION_DEFAULT, rewardedCallback, null );
        if ( rewarded.isCached() ) { rewardCached = 1; return; }
        if ( rewardCaching == 1 ) return;
        rewardCached = 0;
        rewardCaching = 1;
        rewarded.cache();
    }

    // AdConsent is optional (the Amazon template does not include it), so read its child rating by reflection
    static int GetChildRating()
    {
        try {
            Class<?> consentClass = Class.forName( "com.thegamecreators.agk_player.AdConsentSDK" );
            java.lang.reflect.Field field = consentClass.getDeclaredField( "m_iChildRating" );
            field.setAccessible( true );
            return field.getInt( null );
        } catch( Exception e ) {
            return 0;
        }
    }

    public static void UpdateConsent( Activity act )
    {
        Chartboost.clearDataUseConsent( act, GDPR.GDPR_STANDARD );
        Chartboost.clearDataUseConsent( act, CCPA.CCPA_STANDARD );
        Chartboost.clearDataUseConsent( act, COPPA.COPPA_STANDARD );
        Chartboost.addDataUseConsent( act, new GDPR( (ChartboostSDK.m_iConsentStatus == 1) ? GDPR.GDPR_CONSENT.BEHAVIORAL : GDPR.GDPR_CONSENT.NON_BEHAVIORAL ) );
        Chartboost.addDataUseConsent( act, new CCPA( (ChartboostSDK.m_iConsentStatus == 1) ? CCPA.CCPA_CONSENT.OPT_IN_SALE : CCPA.CCPA_CONSENT.OPT_OUT_SALE ) );

        if ( GetChildRating() == 1 )
        {
            Chartboost.addDataUseConsent( act, new COPPA( true ) );
        }
    }

    @Override
    public void run() {
        switch ( action )
        {
            case 1: // initialize
            {
                Log.i("Chartboost", "Initialize Chartboost SDK");

                UpdateConsent( act );

                cached = 0;
                caching = 0;
                Chartboost.startWithAppId( act.getApplicationContext(), AppID, AppSig, startError -> {
                    if ( startError == null ) {
                        Log.i("Chartboost", "Chartboost SDK started");
                        act.runOnUiThread( RunnableChartboost::CacheInterstitial );
                    } else {
                        Log.e("Chartboost", "Chartboost SDK failed to start: " + startError.toString());
                    }
                });
                break;
            }
            case 3: // show ad
            {
                Log.i("Chartboost", "Display Chartboost Ad");

                if ( interstitial == null || !interstitial.isCached() )
                {
                    cached = 0;
                    CacheInterstitial();
                }
                else
                {
                    Log.i("Chartboost", "Showing Chartboost Ad");
                    cached = 0;
                    interstitial.show();
                }
                break;
            }
            case 4: // cache More Apps (no longer supported by Chartboost)
            case 5: // show More Apps (no longer supported by Chartboost)
                break;
            case 6: // cache reward ad
            {
                Log.i("Chartboost", "Cache Chartboost Reward Ad");
                CacheRewarded();
                break;
            }
            case 7: // show reward ad
            {
                Log.i("Chartboost", "Display Chartboost Reward Ad");

                if ( rewarded == null || !rewarded.isCached() )
                {
                    rewardCached = 0;
                    CacheRewarded();
                }
                else
                {
                    Log.i("Chartboost", "Showing Chartboost Reward Ad");
                    rewardCached = 0;
                    rewarded.show();
                }
                break;
            }
            default:
            {
                Log.i("Chartboost", "undefined Chartboost action");
                break;
            }
        }
    }
}

public class ChartboostSDK
{
    static int m_iRewardAdRewardedChartboost = 0;
    static int m_iConsentStatus = 0;

    public static void OverrideChartboostConsent( Activity act, int mode )
    {
        m_iConsentStatus = 0;
        if ( mode == 2 ) m_iConsentStatus = 1;

        RunnableChartboost.UpdateConsent( g_pAct );
    }

    public static void SetChartboostDetails( Activity act, String publisherID, String publisherID2 )
    {
        RunnableChartboost.AppID = publisherID;
        RunnableChartboost.AppSig = publisherID2;

        RunnableChartboost run = new RunnableChartboost();
        run.action = 1;
        run.act = act;
        act.runOnUiThread( run );
    }

    public static void CreateFullscreenAdChartboost(Activity act, int type)
    {
        RunnableChartboost run = new RunnableChartboost();
        run.action = 3;
        run.act = act;
        act.runOnUiThread( run );
    }

    public static void CacheRewardAdChartboost(Activity act)
    {
        RunnableChartboost run = new RunnableChartboost();
        run.action = 6;
        run.act = act;
        act.runOnUiThread( run );
    }

    public static void ShowRewardAdChartboost(Activity act)
    {
        m_iRewardAdRewardedChartboost = 0;

        RunnableChartboost run = new RunnableChartboost();
        run.action = 7;
        run.act = act;
        act.runOnUiThread( run );
    }

    public static int GetRewardAdRewardedChartboost()
    {
        return m_iRewardAdRewardedChartboost;
    }

    public static void ResetRewardAdChartboost()
    {
        m_iRewardAdRewardedChartboost = 0;
    }

    public static int GetRewardAdLoadedChartboost()
    {
        return RunnableChartboost.rewardCached;
    }

    public static int GetFullscreenLoadedChartboost()
    {
        return RunnableChartboost.cached;
    }
}