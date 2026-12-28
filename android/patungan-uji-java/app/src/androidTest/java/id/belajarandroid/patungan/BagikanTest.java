package id.belajarandroid.patungan;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;

import android.app.Activity;
import android.app.Instrumentation.ActivityResult;
import android.content.Intent;

import androidx.test.espresso.intent.rule.IntentsRule;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class BagikanTest {

    @Rule(order = 0)
    public final IntentsRule intents = new IntentsRule();

    @Rule(order = 1)
    public final ActivityScenarioRule<MainActivity> layar =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void mengirimRincianLewatAplikasiLain() {
        intending(hasAction(Intent.ACTION_CHOOSER))
                .respondWith(new ActivityResult(Activity.RESULT_OK, null));

        onView(withId(R.id.isianAcara)).perform(replaceText("Makan siang"));
        onView(withId(R.id.isianTagihan)).perform(replaceText("90.000"));
        onView(withId(R.id.tombolBagikan)).perform(scrollTo(), click());

        intended(allOf(
                hasAction(Intent.ACTION_CHOOSER),
                hasExtra(is(Intent.EXTRA_INTENT), allOf(
                        hasAction(Intent.ACTION_SEND),
                        hasExtra(Intent.EXTRA_TEXT, "Makan siang: Rp 90.000 dibagi 2 orang. "
                                + "Masing-masing Rp 45.000.")))));
    }
}
