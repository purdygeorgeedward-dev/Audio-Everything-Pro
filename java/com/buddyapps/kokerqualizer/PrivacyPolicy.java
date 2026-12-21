package com.buddyapps.kokerqualizer;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

/**
 * 2026-12-21: opens the app's privacy policy (docs/PRIVACY.md on GitHub). Google Play's User Data
 * policy asks for a privacy policy link inside the app as well as in the Play Console. The address
 * is res/values/strings.xml privacy_policy_url; change it there if the policy moves to purdy.design.
 */
final class PrivacyPolicy {
    private PrivacyPolicy() {}

    static void open(Activity act) {
        if (act == null || act.isFinishing()) return;
        String url = act.getString(R.string.privacy_policy_url);
        try {
            act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            KokerLog.w("PrivacyPolicy", "no app to open the privacy policy: " + e);
            KokerStatus.show(act, act.getString(R.string.privacy_no_browser, url));
        }
    }
}
