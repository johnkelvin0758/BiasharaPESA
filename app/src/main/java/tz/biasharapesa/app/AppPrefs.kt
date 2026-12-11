package tz.biasharapesa.app

import android.content.Context
import android.content.SharedPreferences

object AppPrefs {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("biasharapesa", Context.MODE_PRIVATE)
        }
    }

    var selectedBusinessId: String?
        get() = prefs?.getString("selected_business_id", null)
        set(value) {
            prefs?.edit()?.putString("selected_business_id", value)?.apply()
        }
}
