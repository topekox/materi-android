package id.belajarandroid.patungan;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Rule
    public final ActivityScenarioRule<MainActivity> layar =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void menghitungDariIsian() {
        onView(withId(R.id.isianTagihan)).perform(typeText("100.000"));
        closeSoftKeyboard();
        onView(withContentDescription("Tambah orang")).perform(click());
        onView(withText("10%")).perform(click());

        onView(withId(R.id.teksOrang)).check(matches(withText("3 orang")));
        onView(withId(R.id.teksPerOrang)).perform(scrollTo())
                .check(matches(withText("Rp 36.667")));
    }

    @Test
    public void isianSalahMenampilkanPesan() {
        onView(withId(R.id.isianTagihan)).perform(replaceText("1.5"));

        onView(withId(R.id.wadahTagihan))
                .check(matches(hasDescendant(withText(R.string.salah_bukan_angka))));
        onView(withId(R.id.kartuHasil)).check(matches(not(isDisplayed())));
    }

    @Test
    public void tidakBisaKurangDariDuaOrang() {
        onView(withId(R.id.tombolKurang)).check(matches(not(isEnabled())));
    }

    @Test
    public void isianTetapAdaSetelahLayarDibuatUlang() {
        onView(withId(R.id.isianTagihan)).perform(replaceText("100.000"));
        onView(withId(R.id.tombolTambah)).perform(click());
        onView(withId(R.id.layanan10)).perform(click());

        layar.getScenario().recreate();

        onView(withId(R.id.teksPerOrang)).perform(scrollTo())
                .check(matches(withText("Rp 36.667")));
    }
}
