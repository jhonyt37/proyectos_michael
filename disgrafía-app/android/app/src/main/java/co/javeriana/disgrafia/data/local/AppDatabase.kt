package co.javeriana.disgrafia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import co.javeriana.disgrafia.data.local.dao.StudentDao
import co.javeriana.disgrafia.data.local.entity.StudentEntity
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [StudentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                // Cifrado con SQLCipher — cumple Ley 1581
                val passphrase = SQLiteDatabase.getBytes("javeriana_disgrafia_2026".toCharArray())
                val factory = SupportFactory(passphrase)

                Room.databaseBuilder(context, AppDatabase::class.java, "disgrafia.db")
                    .openHelperFactory(factory)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
