package vn.kyoz.godot.rating;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

import org.godotengine.godot.Godot;
import org.godotengine.godot.plugin.GodotPlugin;
import org.godotengine.godot.plugin.SignalInfo;
import org.godotengine.godot.plugin.UsedByGodot;

import java.util.HashSet;
import java.util.Set;

public class Rating extends GodotPlugin {
    private static final String TAG = "GodotRating";

    public Rating(Godot godot) {
        super(godot);
    }

    @NonNull
    @Override
    public String getPluginName() {
        return "Rating";
    }


    @NonNull
    @Override
    public Set<SignalInfo> getPluginSignals() {
        Set<SignalInfo> signals = new HashSet<>();

        signals.add(new SignalInfo("rating_error", String.class));
        signals.add(new SignalInfo("rating_completed"));

        return signals;
    }

    @UsedByGodot
    public void show() {
        Activity activity = getActivity();
        if (!isActivityUsable(activity)) {
            emitError("ERROR_UNKNOWN", null);
            return;
        }

        try {
            GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
            int status = googleApiAvailability.isGooglePlayServicesAvailable(activity);

            if (status != ConnectionResult.SUCCESS) {
                emitError("ERROR_GOOGLE_PLAY_UNAVAILABLE", null);
                return;
            }

            ReviewManager manager = ReviewManagerFactory.create(activity);
            Task<ReviewInfo> request = manager.requestReviewFlow();

            request.addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    launchReviewFlow(manager, task.getResult());
                } else {
                    emitError("ERROR_UNKNOWN", task.getException());
                }
            });
        } catch (Exception e) {
            emitError("ERROR_UNKNOWN", e);
        }
    }

    private void launchReviewFlow(ReviewManager manager, ReviewInfo reviewInfo) {
        // The request takes a while, the player may have closed the game
        Activity activity = getActivity();
        if (!isActivityUsable(activity)) {
            emitError("ERROR_UNKNOWN", null);
            return;
        }

        try {
            Task<Void> flow = manager.launchReviewFlow(activity, reviewInfo);

            flow.addOnCompleteListener(reviewFlow -> {
                // The flow has finished. The API does not indicate whether the user
                // reviewed or not, or even whether the review dialog was shown. Thus, no
                // matter the result, we continue our app flow.
                emitSignal("rating_completed");
            });
        } catch (Exception e) {
            emitError("ERROR_UNKNOWN", e);
        }
    }

    private boolean isActivityUsable(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private void emitError(String errorCode, Exception e) {
        Log.e(TAG, errorCode, e);
        emitSignal("rating_error", errorCode);
    }
}
