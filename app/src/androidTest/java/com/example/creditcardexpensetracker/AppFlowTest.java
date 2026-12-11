package com.example.creditcardexpensetracker;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.creditcardexpensetracker.data.AppDatabase;
import com.example.creditcardexpensetracker.ui.MemberTabActivity;
import com.example.creditcardexpensetracker.ui.SetupActivity;
import com.example.creditcardexpensetracker.ui.WhoAreYouActivity;
import com.example.creditcardexpensetracker.util.AppSession;
import com.example.creditcardexpensetracker.util.Extras;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AppFlowTest {

    AppDatabase db;

    @Before
    public void setUp() {
        db = TestHelper.freshDb();
    }

    @Test
    public void setupGoesToMemberPicker() {
        ActivityScenario.launch(SetupActivity.class);
        onView(withId(R.id.etAdminName)).perform(typeText("Ali"), closeSoftKeyboard());
        onView(withId(R.id.etCardName)).perform(typeText("HBL Visa"), closeSoftKeyboard());
        onView(withId(R.id.etPin)).perform(scrollTo(), typeText("1234"), closeSoftKeyboard());
        onView(withId(R.id.etPinConfirm)).perform(scrollTo(), typeText("1234"), closeSoftKeyboard());
        onView(withId(R.id.btnSetupContinue)).perform(scrollTo(), click());
        TestHelper.waitABit();
        onView(withId(R.id.tvWhoTitle)).check(matches(isDisplayed()));
        onView(withText("Ali")).check(matches(isDisplayed()));
    }

    @Test
    public void setupShowsErrorWhenPinsDontMatch() {
        ActivityScenario.launch(SetupActivity.class);
        onView(withId(R.id.etAdminName)).perform(typeText("Ali"), closeSoftKeyboard());
        onView(withId(R.id.etCardName)).perform(typeText("HBL"), closeSoftKeyboard());
        onView(withId(R.id.etPin)).perform(scrollTo(), typeText("1234"), closeSoftKeyboard());
        onView(withId(R.id.etPinConfirm)).perform(scrollTo(), typeText("9999"), closeSoftKeyboard());
        onView(withId(R.id.btnSetupContinue)).perform(scrollTo(), click());
        onView(withText(R.string.err_pin_match)).check(matches(isDisplayed()));
    }

    @Test
    public void wrongPinIsRejected() {
        TestHelper.setupWithPin(db, "1234");
        TestHelper.addMember(db, "Ali", true);
        ActivityScenario.launch(WhoAreYouActivity.class);
        TestHelper.waitABit();
        onView(withText("Ali")).perform(click());
        onView(withId(R.id.etPinEntry)).inRoot(isDialog()).perform(typeText("9999"));
        onView(withText(R.string.btn_unlock)).inRoot(isDialog()).perform(click());
        TestHelper.waitABit();
        onView(withText(R.string.err_wrong_pin)).inRoot(isDialog()).check(matches(isDisplayed()));
    }

    @Test
    public void otherMembersTabIsReadOnly() {
        TestHelper.setupWithPin(db, "1234");
        TestHelper.addMember(db, "Ali", true);
        long sara = TestHelper.addMember(db, "Sara", false);
        long usman = TestHelper.addMember(db, "Usman", false);
        AppSession.setCurrentMember(TestHelper.context(), sara);

        Intent i = new Intent(TestHelper.context(), MemberTabActivity.class);
        i.putExtra(Extras.EXTRA_VIEWING_MEMBER_ID, usman);
        ActivityScenario.launch(i);
        TestHelper.waitABit();
        onView(withId(R.id.tvReadOnlyBanner)).check(matches(isDisplayed()));
        onView(withId(R.id.tvReadOnlyBanner)).check(matches(withText(containsString("Usman"))));
        onView(withId(R.id.fabRecordPayment)).check(matches(not(isDisplayed())));
    }

    @Test
    public void ownTabShowsRecordPayment() {
        TestHelper.setupWithPin(db, "1234");
        TestHelper.addMember(db, "Ali", true);
        long sara = TestHelper.addMember(db, "Sara", false);
        AppSession.setCurrentMember(TestHelper.context(), sara);

        ActivityScenario.launch(MemberTabActivity.class);
        TestHelper.waitABit();
        onView(withId(R.id.fabRecordPayment)).check(matches(isDisplayed()));
        onView(withId(R.id.tvReadOnlyBanner)).check(matches(not(isDisplayed())));
    }
}
