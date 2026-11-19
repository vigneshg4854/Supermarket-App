package com.example.data.mock

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.Address
import com.example.core.model.AppLanguage
import com.example.core.model.AuthSession
import com.example.core.model.BasketItem
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.ammanDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "amman_stores_prefs"
)

class LocalPersistence(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val LANGUAGE_CHOSEN = booleanPreferencesKey("language_chosen")
        val AUTH_SIGNED_IN = booleanPreferencesKey("auth_signed_in")
        val AUTH_PHONE = stringPreferencesKey("auth_phone")
        val AUTH_NAME = stringPreferencesKey("auth_name")
        val BASKET_JSON = stringPreferencesKey("basket_json")
        val SAVED_LATER_JSON = stringPreferencesKey("saved_later_json")
        val ADDRESSES_JSON = stringPreferencesKey("addresses_json")
        val SELECTED_ADDR_ID = stringPreferencesKey("selected_addr_id")
        val RECENT_SEARCHES_JSON = stringPreferencesKey("recent_searches_json")
    }

    suspend fun loadLanguage(): Pair<AppLanguage, Boolean> {
        val prefs = context.ammanDataStore.data.first()
        val chosen = prefs[Keys.LANGUAGE_CHOSEN] ?: false
        val code = prefs[Keys.LANGUAGE] ?: AppLanguage.EN.code
        val lang = if (code == AppLanguage.TA.code) AppLanguage.TA else AppLanguage.EN
        return lang to chosen
    }

    suspend fun saveLanguage(language: AppLanguage, chosen: Boolean = true) {
        context.ammanDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
            prefs[Keys.LANGUAGE_CHOSEN] = chosen
        }
    }

    suspend fun loadAuthSession(): AuthSession {
        val prefs = context.ammanDataStore.data.first()
        return AuthSession(
            isSignedIn = prefs[Keys.AUTH_SIGNED_IN] ?: false,
            phoneNumber = prefs[Keys.AUTH_PHONE] ?: "",
            customerName = prefs[Keys.AUTH_NAME] ?: ""
        )
    }

    suspend fun saveAuthSession(session: AuthSession) {
        context.ammanDataStore.edit { prefs ->
            prefs[Keys.AUTH_SIGNED_IN] = session.isSignedIn
            prefs[Keys.AUTH_PHONE] = session.phoneNumber
            prefs[Keys.AUTH_NAME] = session.customerName
        }
    }

    suspend fun loadBasket(): Pair<List<BasketItem>, List<String>> {
        val prefs = context.ammanDataStore.data.first()
        val basketRaw = prefs[Keys.BASKET_JSON] ?: "[]"
        val savedRaw = prefs[Keys.SAVED_LATER_JSON] ?: "[]"
        val items = runCatching {
            val arr = JSONArray(basketRaw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BasketItem(
                            productId = obj.getString("productId"),
                            qty = obj.getInt("qty"),
                            addedUnitPricePaise = obj.getInt("addedUnitPricePaise"),
                            note = obj.optString("note", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())

        val savedIds = runCatching {
            val arr = JSONArray(savedRaw)
            buildList {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
        }.getOrDefault(emptyList())

        return items to savedIds
    }

    suspend fun saveBasket(items: List<BasketItem>, savedForLaterIds: List<String>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("productId", item.productId)
                    put("qty", item.qty)
                    put("addedUnitPricePaise", item.addedUnitPricePaise)
                    put("note", item.note)
                }
            )
        }
        val savedArr = JSONArray()
        savedForLaterIds.forEach { savedArr.put(it) }

        context.ammanDataStore.edit { prefs ->
            prefs[Keys.BASKET_JSON] = arr.toString()
            prefs[Keys.SAVED_LATER_JSON] = savedArr.toString()
        }
    }

    suspend fun loadAddresses(): Pair<List<Address>, String?> {
        val prefs = context.ammanDataStore.data.first()
        val raw = prefs[Keys.ADDRESSES_JSON] ?: return emptyList<Address>() to null
        val selectedId = prefs[Keys.SELECTED_ADDR_ID]
        val list = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        Address(
                            id = obj.getString("id"),
                            label = obj.getString("label"),
                            addressLine = obj.getString("addressLine"),
                            landmark = obj.optString("landmark", ""),
                            contactPhone = obj.optString("contactPhone", ""),
                            lat = obj.getDouble("lat"),
                            lng = obj.getDouble("lng"),
                            distanceKm = obj.getDouble("distanceKm"),
                            isWithinRadius = obj.getBoolean("isWithinRadius"),
                            isDefault = obj.optBoolean("isDefault", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        return list to selectedId
    }

    suspend fun saveAddresses(addresses: List<Address>, selectedId: String?) {
        val arr = JSONArray()
        addresses.forEach { addr ->
            arr.put(
                JSONObject().apply {
                    put("id", addr.id)
                    put("label", addr.label)
                    put("addressLine", addr.addressLine)
                    put("landmark", addr.landmark)
                    put("contactPhone", addr.contactPhone)
                    put("lat", addr.lat)
                    put("lng", addr.lng)
                    put("distanceKm", addr.distanceKm)
                    put("isWithinRadius", addr.isWithinRadius)
                    put("isDefault", addr.isDefault)
                }
            )
        }
        context.ammanDataStore.edit { prefs ->
            prefs[Keys.ADDRESSES_JSON] = arr.toString()
            if (selectedId != null) {
                prefs[Keys.SELECTED_ADDR_ID] = selectedId
            } else {
                prefs.remove(Keys.SELECTED_ADDR_ID)
            }
        }
    }

    suspend fun loadRecentSearches(): List<String> {
        val prefs = context.ammanDataStore.data.first()
        val raw = prefs[Keys.RECENT_SEARCHES_JSON] ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList { for (i in 0 until arr.length()) add(arr.getString(i)) }
        }.getOrDefault(emptyList())
    }

    suspend fun saveRecentSearches(queries: List<String>) {
        val arr = JSONArray()
        queries.forEach { arr.put(it) }
        context.ammanDataStore.edit { prefs ->
            prefs[Keys.RECENT_SEARCHES_JSON] = arr.toString()
        }
    }

    suspend fun clearAllUserData() {
        context.ammanDataStore.edit { prefs ->
            val lang = prefs[Keys.LANGUAGE]
            val chosen = prefs[Keys.LANGUAGE_CHOSEN]
            prefs.clear()
            if (lang != null) prefs[Keys.LANGUAGE] = lang
            if (chosen != null) prefs[Keys.LANGUAGE_CHOSEN] = chosen
        }
    }
}
