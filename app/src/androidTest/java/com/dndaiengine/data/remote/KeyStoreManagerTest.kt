package com.dndaiengine.data.remote

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyStoreManagerTest {
    @Test
    fun apiKeyIsPersistedAndReadBack() {
        val manager = KeyStoreManager(ApplicationProvider.getApplicationContext())
        val original = manager.getApiKey()

        try {
            assertTrue(manager.setApiKey("test-key-persisted"))
            assertEquals("test-key-persisted", manager.getApiKey())
            assertTrue(manager.hasApiKey())
        } finally {
            if (original == null) manager.clearApiKey() else manager.setApiKey(original)
        }
    }
}
