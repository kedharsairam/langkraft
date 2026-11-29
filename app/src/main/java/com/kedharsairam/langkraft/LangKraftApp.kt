package com.kedharsairam.langkraft

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.kedharsairam.langkraft.data.ContentRepository

val Context.userDataStore by preferencesDataStore(name = "langkraft_user")

class LangKraftApp : Application() {
    /** One cached content reader for the whole process. */
    lateinit var content: ContentRepository
        private set

    override fun onCreate() {
        super.onCreate()
        content = ContentRepository(applicationContext)
    }
}
