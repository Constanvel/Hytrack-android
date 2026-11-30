package com.constanvel.hytracl

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Data pasien stays on the device: [Local.relaunch] stands in for closing and opening the app. */
class LocalStoreTest {
    private var disk: String? = null

    private val rani = mapOf(
        "name" to "Rani Fauzi", "birth_date" to "1990-01-01", "gender" to "female", "phone" to "0812 9999 0000",
        "address" to "Jl. Mawar 5", "city" to "Bandung", "postal_code" to "40132",
    )

    private fun signIn() = assertTrue(Local.login("081255500842", "hytrack-demo"))

    private fun names() = Local.records().map { it.getString("name") }

    @Before
    fun attach() {
        disk = null
        Local.useStore(Local.Store({ disk }, { disk = it }))
        Local.relaunch()
    }

    @After
    fun detach() {
        Local.useStore(null)
        Local.relaunch()
    }

    @Test
    fun addEditAndDeleteOutliveARestart() {
        signIn()
        val id = Local.saveRecord(null, rani).getInt("id")
        Local.relaunch()
        signIn()
        assertEquals(listOf("Siti Aminah", "Rani Fauzi"), names())

        Local.saveRecord(id, rani + ("name" to "Rani Fauziah") + ("postal_code" to ""))
        Local.relaunch()
        signIn()
        val edited = Local.records()[1]
        assertEquals("Rani Fauziah", edited.getString("name"))
        assertTrue(edited.isNull("postalCode"))

        // A record added after the restart never takes a saved one's id.
        val next = Local.saveRecord(null, rani + ("name" to "Budi Santoso")).getInt("id")
        assertTrue(next > id)

        Local.deleteRecord(id)
        Local.relaunch()
        signIn()
        assertEquals(listOf("Siti Aminah", "Budi Santoso"), names())
    }

    @Test
    fun theOwnersRecordKeepsItsEdits() {
        signIn()
        val self = Local.current!!.self
        Local.saveRecord(self.id, rani + ("name" to "Siti Aminah") + ("birth_date" to "1988-05-12") +
            ("phone" to "081255500842") + ("city" to "Cimahi"))
        Local.relaunch()
        signIn()
        assertEquals("Cimahi", Local.records()[0].getString("city"))
        assertTrue(Local.records()[0].getBoolean("self"))
    }

    @Test
    fun modePrototypeIsNeverSaved() {
        val back = Local.isolate()
        signIn()
        Local.saveRecord(null, rani)
        back()
        assertNull(disk)
    }

    @Test
    fun unreadableSaveFallsBackToTheSeed() {
        disk = "bukan json"
        Local.relaunch()
        signIn()
        assertEquals(listOf("Siti Aminah"), names())
    }
}
