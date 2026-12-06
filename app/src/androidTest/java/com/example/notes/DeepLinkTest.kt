package com.example.notes

import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeepLinkTest {

    private fun launch(uri: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        ActivityScenario.launch<MainActivity>(intent)
    }


    @Test
    fun testOpenNotesList() {
        launch("notesapp://notes")
        onView(withId(R.id.notes_list)).check(matches(isDisplayed()))
    }

    @Test
    fun testOpenNoteById() {
        launch("notesapp://note/3")
        onView(withId(R.id.note_title))
            .check(matches(withText("Пароль от роутера")))
        onView(withId(R.id.note_text))
            .check(matches(withText("Логин: admin, пароль: 12345678")))
    }
}
