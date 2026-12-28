package id.belajarandroid.patungan;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.contrib.RecyclerViewActions.scrollToPosition;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class RiwayatActivityTest {

    private final RiwayatRepository riwayat =
            new RiwayatPreferensi(ApplicationProvider.getApplicationContext());

    @Before
    public void kosongkan() {
        riwayat.hapusSemua();
    }

    @Test
    public void patunganYangDisimpanMunculDiRiwayat() {
        try (ActivityScenario<MainActivity> layar = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.isianAcara)).perform(replaceText("Bensin"));
            onView(withId(R.id.isianTagihan)).perform(replaceText("100.000"));
            onView(withId(R.id.tombolSimpan)).perform(scrollTo(), click());
            onView(withText(R.string.tersimpan)).check(matches(isDisplayed()));

            onView(withId(R.id.menuRiwayat)).perform(click());

            onView(withText("Bensin")).check(matches(isDisplayed()));
            onView(withText("Rp 50.000 × 2 orang")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void barisPalingBawahBisaDicapai() {
        for (int i = 1; i <= 30; i++) {
            riwayat.simpan(new Riwayat("Acara " + i, 2, 10_000, i));
        }
        try (ActivityScenario<RiwayatActivity> layar = ActivityScenario.launch(RiwayatActivity.class)) {
            onView(withText("Acara 1")).check(doesNotExist());

            onView(withId(R.id.daftar)).perform(scrollToPosition(29));

            onView(withText("Acara 1")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void hapusSemuaMemintaPersetujuan() {
        riwayat.simpan(new Riwayat("Bensin", 2, 50_000, 1));
        try (ActivityScenario<RiwayatActivity> layar = ActivityScenario.launch(RiwayatActivity.class)) {
            onView(withId(R.id.menuHapus)).perform(click());
            onView(withText(R.string.batal)).perform(click());
            onView(withText("Bensin")).check(matches(isDisplayed()));

            onView(withId(R.id.menuHapus)).perform(click());
            onView(withText(R.string.hapus)).perform(click());
            onView(withText(R.string.riwayat_kosong)).check(matches(isDisplayed()));
            onView(withText("Bensin")).check(doesNotExist());
        }
    }
}
