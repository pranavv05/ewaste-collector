package com.ewaste.collector;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.ewaste.collector.ui.LoginActivity;
import com.ewaste.collector.util.SessionManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Integration (UI) tests for the login screen. */
@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Before
    public void logOut() {
        Context c = ApplicationProvider.getApplicationContext();
        new SessionManager(c).logout();
    }

    @Test
    public void it10_emptyFormShowsValidationErrors() {
        try (ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.btnLogin)).perform(click());
            onView(withText("Enter a valid email")).check(matches(isDisplayed()));
            onView(withText("Enter your password")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void it11_invalidEmailFormatShowsError() {
        try (ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.etEmail)).perform(typeText("not-an-email"), closeSoftKeyboard());
            onView(withId(R.id.etPassword)).perform(typeText("abc123"), closeSoftKeyboard());
            onView(withId(R.id.btnLogin)).perform(click());
            onView(withText("Enter a valid email")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void it12_registerLinkOpensRegistrationScreen() {
        try (ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.tvGoRegister)).perform(click());
            onView(withId(R.id.btnRegister)).check(matches(isDisplayed()));
        }
    }
}
