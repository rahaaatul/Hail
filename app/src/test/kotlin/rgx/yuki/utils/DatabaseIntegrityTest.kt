package rgx.yuki.utils

import android.database.Cursor
import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import androidx.room3.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DatabaseIntegrityTest {
    private fun mockDb(sqliteDb: SupportSQLiteDatabase): RoomDatabase {
        val helper = mockk<SupportSQLiteOpenHelper>()
        every { helper.writableDatabase } returns sqliteDb
        val db = mockk<RoomDatabase>()
        every { db.openHelper } returns helper
        return db
    }

    @Test
    fun `check returns Healthy when quick_check returns ok`() {
        val cursor = mockk<Cursor>(relaxed = true)
        every { cursor.moveToFirst() } returns true
        every { cursor.getString(0) } returns "ok"
        val sqliteDb = mockk<SupportSQLiteDatabase>()
        every { sqliteDb.query("PRAGMA quick_check") } returns cursor
        assertEquals(IntegrityResult.Healthy, DatabaseIntegrity.check(mockDb(sqliteDb)))
    }

    @Test
    fun `check returns Corrupt when quick_check returns non-ok`() {
        val cursor = mockk<Cursor>(relaxed = true)
        every { cursor.moveToFirst() } returns true
        every { cursor.getString(0) } returns "integrity_check failed"
        val sqliteDb = mockk<SupportSQLiteDatabase>()
        every { sqliteDb.query("PRAGMA quick_check") } returns cursor
        assertTrue(DatabaseIntegrity.check(mockDb(sqliteDb)) is IntegrityResult.Corrupt)
    }

    @Test
    fun `check returns Corrupt on SQLiteDatabaseCorruptException`() {
        val sqliteDb = mockk<SupportSQLiteDatabase>()
        every { sqliteDb.query("PRAGMA quick_check") } throws SQLiteDatabaseCorruptException("corrupt")
        assertTrue(DatabaseIntegrity.check(mockDb(sqliteDb)) is IntegrityResult.Corrupt)
    }

    @Test
    fun `check returns Corrupt on SQLiteException with malformed message`() {
        val sqliteDb = mockk<SupportSQLiteDatabase>()
        every { sqliteDb.query("PRAGMA quick_check") } throws SQLiteException("database disk image is malformed")
        assertTrue(DatabaseIntegrity.check(mockDb(sqliteDb)) is IntegrityResult.Corrupt)
    }

    @Test
    fun `check rethrows SQLiteException with transient message`() {
        val sqliteDb = mockk<SupportSQLiteDatabase>()
        every { sqliteDb.query("PRAGMA quick_check") } throws SQLiteException("database is locked")
        try {
            DatabaseIntegrity.check(mockDb(sqliteDb))
            fail("expected throw")
        } catch (_: SQLiteException) {
            // expected: transient error re-thrown
        }
    }

    @Test
    fun `check returns Corrupt when writableDatabase throws corrupt exception`() {
        val helper = mockk<SupportSQLiteOpenHelper>()
        every { helper.writableDatabase } throws SQLiteDatabaseCorruptException("corrupt on open")
        val db = mockk<RoomDatabase>()
        every { db.openHelper } returns helper
        assertTrue(DatabaseIntegrity.check(db) is IntegrityResult.Corrupt)
    }
}
