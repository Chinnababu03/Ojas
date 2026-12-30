package app.ojas.planner

import android.app.Application
import androidx.room.Room
import app.ojas.planner.data.local.AuthSessionStore
import app.ojas.planner.data.local.LocalImageStore
import app.ojas.planner.data.local.OjasDatabase
import app.ojas.planner.data.local.PreferencesStore
import app.ojas.planner.data.remote.OjasCloudClient
import app.ojas.planner.notifications.OjasNotificationManager

class OjasApp : Application() {
    lateinit var database: OjasDatabase
        private set
    lateinit var imageStore: LocalImageStore
        private set
    lateinit var preferences: PreferencesStore
        private set
    lateinit var authStore: AuthSessionStore
        private set
    lateinit var cloudClient: OjasCloudClient
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, OjasDatabase::class.java, "ojas_local.db")
            .addMigrations(OjasDatabase.MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
        imageStore = LocalImageStore(this)
        preferences = PreferencesStore(this)
        authStore = AuthSessionStore(this)
        cloudClient = OjasCloudClient(
            baseUrl = BuildConfig.OJAS_SUPABASE_URL,
            publishableKey = BuildConfig.OJAS_SUPABASE_PUBLISHABLE_KEY,
        )
        OjasNotificationManager.registerChannels(this)
    }
}
