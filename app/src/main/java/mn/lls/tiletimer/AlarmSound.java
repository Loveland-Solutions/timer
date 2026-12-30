package mn.lls.tiletimer;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;

/**
 * The sound picked in the app, used by every timer. A picked sound can later be
 * deleted or become unreadable, so it is checked each time it is needed; the
 * phone's own alarm sound is the fallback, and a timer never ends in silence.
 */
final class AlarmSound {

    private AlarmSound() {}

    /** The picked sound, or null to use the phone's alarm sound. */
    static Uri picked(Context c) {
        String saved = Prefs.sound(c);
        return saved == null ? null : playable(c, Uri.parse(saved));
    }

    /** Where the sound is now, or null if this app can't open it. */
    static Uri playable(Context c, Uri uri) {
        try {
            // Media ids can change; this finds the same sound again by its title.
            Uri found = c.getContentResolver().uncanonicalize(uri);
            if (found == null) {
                return null;
            }
            try (AssetFileDescriptor fd = c.getContentResolver().openAssetFileDescriptor(found, "r")) {
                return fd == null ? null : found;
            }
        } catch (Exception e) {
            // Whatever went wrong, the caller must still be able to ring.
            return null;
        }
    }

    /** Name to show in the app. */
    static String title(Context c) {
        Uri uri = picked(c);
        Ringtone r = uri == null ? null : RingtoneManager.getRingtone(c, uri);
        return r == null ? c.getString(R.string.sound_default) : r.getTitle(c);
    }
}
