package rgx.yuki.utils

import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import androidx.room3.RoomDatabase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DatabaseIntegrityTest {
    @Test
    fun `check returns Healthy when quick_check returns ok`() =
        runBlocking {
            val db = mockk<RoomDatabase>()
            coEvery { db.useConnection(true, any<suspend (androidx.room3.Transactor) -> String>()) } returns "ok"
            assertEquals(IntegrityResult.Healthy, DatabaseIntegrity.check(db))
        }

    @Test
    fun `check returns Corrupt when quick_check returns non-ok`() =
        runBlocking {
            val db = mockk<RoomDatabase>()
            coEvery { db.useConnection(true, any<suspend (androidx.room3.Transactor) -> String>()) } returns "integrity_check failed"
            assertTrue(DatabaseIntegrity.check(db) is IntegrityResult.Corrupt)
        }

    @Test
    fun `check returns Corrupt on SQLiteDatabaseCorruptException`() =
        runBlocking {
            val db = mockk<RoomDatabase>()
            coEvery { db.useConnection(true, any<suspend (androidx.room3.Transactor) -> String>()) } throws SQLiteDatabaseCorruptException("corrupt")
            assertTrue(DatabaseIntegrity.check(db) is IntegrityResult.Corrupt)
        }

    @Test
    fun `check returns Corrupt on SQLiteException with malformed message`() =
        runBlocking {
            val db = mockk<RoomDatabase>()
            coEvery { db.useConnection(true, any<suspend (androidx.room3.Transactor) -> String>()) } throws
                object : SQLiteException(null as String?) {
                    override fun toString(): String = "android.database.sqlite.SQLiteException: database disk image is malformed"
                }
            assertTrue(DatabaseIntegrity.check(db) is IntegrityResult.Corrupt)
        }

    @Test
    fun `check rethrows SQLiteException with transient message`() =
        runBlocking {
            val db = mockk<RoomDatabase>()
            coEvery { db.useConnection(true, any<suspend (androidx.room3.Transactor) -> String>()) } throws SQLiteException("database is locked")
            try {
                DatabaseIntegrity.check(db)
                fail("expected throw")
            } catch (_: SQLiteException) {
                // expected: transient error re-thrown
            }
        }

    @Test
    fun `check returns Corrupt when useConnection throws corrupt exception`() =
        runBlocking {
            val db = mockk<RoomDatabase>()
            coEvery { db.useConnection(true, any<suspend (androidx.room3.Transactor) -> String>()) } throws SQLiteDatabaseCorruptException("corrupt on open")
            assertTrue(DatabaseIntegrity.check(db) is IntegrityResult.Corrupt)
        }
}
