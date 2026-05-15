package com.nammaguruapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nammaguruapp.data.dao.*
import com.nammaguruapp.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, ChatMessage::class, ClassSession::class, Appreciation::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun chatDao(): ChatDao
    abstract fun classDao(): ClassDao
    abstract fun appreciationDao(): AppreciationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "namma_guru_database"
                )
                    .addCallback(SeedCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

private class SeedCallback(private val context: Context) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seed(context)
    }

    override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
        super.onDestructiveMigration(db)
        seed(context)
    }

    private fun seed(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getDatabase(context)
            seedData(database)
        }
    }

    private suspend fun seedData(db: AppDatabase) {
        // Only seed if empty
        if (db.userDao().getAllUsersList().isNotEmpty()) return

        // Student
        val s1 = db.userDao().insert(
            User(username = "student1", password = "student123", role = UserRole.STUDENT,
                name = "Ramesh Kumar", phone = "9876543210", village = "Hesaraghatta")
        )
        // Admin
        db.userDao().insert(
            User(username = "admin1", password = "admin123", role = UserRole.ADMIN,
                name = "Suresh Admin", phone = "9876543212", village = "Hesaraghatta")
        )
        // Tutors
        val t1 = db.userDao().insert(
            User(username = "tutor1", password = "tutor123", role = UserRole.TUTOR,
                name = "Prof. Nagaraj Rao", phone = "9876543211", village = "Hesaraghatta",
                skills = "Math,Science,Physics", freeHours = "Sat 10-12, Sun 2-4",
                bio = "Retired professor with 30 years of teaching experience.")
        )
        val t2 = db.userDao().insert(
            User(username = "tutor2", password = "tutor123", role = UserRole.TUTOR,
                name = "Smt. Lakshmi Devi", phone = "9876543213", village = "Nelamangala",
                skills = "Kannada,Hindi,English,Languages", freeHours = "Mon-Fri 4-6 PM",
                bio = "Retired school teacher. Love teaching languages to children.")
        )
        val t3 = db.userDao().insert(
            User(username = "tutor3", password = "tutor123", role = UserRole.TUTOR,
                name = "Sri Venkatesh Murthy", phone = "9876543214", village = "Doddaballapur",
                skills = "Carpentry,Woodwork,Art", freeHours = "Weekends 9-1 PM",
                bio = "Master carpenter with 40 years experience.")
        )
        db.userDao().insert(
            User(username = "tutor4", password = "tutor123", role = UserRole.TUTOR,
                name = "Dr. Anand Kumar", phone = "9876543215", village = "Hesaraghatta",
                skills = "Science,Chemistry,Biology", freeHours = "Sat 2-5 PM",
                bio = "Retired doctor and science enthusiast.")
        )
        db.userDao().insert(
            User(username = "tutor5", password = "tutor123", role = UserRole.TUTOR,
                name = "Smt. Padma Sharma", phone = "9876543216", village = "Nelamangala",
                skills = "Music,Singing,Bhajans", freeHours = "Sun 8-11 AM",
                bio = "Classical music teacher. Teaching Carnatic music.")
        )

        // Class sessions
        db.classDao().insert(ClassSession(title = "Weekend Math Workshop", subject = "Math",
            tutorId = t1, tutorName = "Prof. Nagaraj Rao", date = "2026-05-10",
            time = "10:00 AM - 12:00 PM", location = "Samudaya Bhavana, Hesaraghatta",
            description = "Basic algebra and geometry for 8th-10th standard students"))
        db.classDao().insert(ClassSession(title = "Science Experiments", subject = "Science",
            tutorId = t1, tutorName = "Prof. Nagaraj Rao", date = "2026-05-11",
            time = "2:00 PM - 4:00 PM", location = "Samudaya Bhavana, Hesaraghatta",
            description = "Hands-on physics experiments with everyday materials"))
        db.classDao().insert(ClassSession(title = "Kannada Literature", subject = "Kannada",
            tutorId = t2, tutorName = "Smt. Lakshmi Devi", date = "2026-05-12",
            time = "4:00 PM - 6:00 PM", location = "Samudaya Bhavana, Nelamangala",
            description = "Reading and discussing Kannada literary works"))
        db.classDao().insert(ClassSession(title = "Woodcraft Basics", subject = "Carpentry",
            tutorId = t3, tutorName = "Sri Venkatesh Murthy", date = "2026-05-17",
            time = "9:00 AM - 1:00 PM", location = "Samudaya Bhavana, Doddaballapur",
            description = "Learn basic woodworking joints and tools"))

        // Appreciations
        db.appreciationDao().insert(Appreciation(studentId = s1, studentName = "Ramesh Kumar",
            tutorId = t1, tutorName = "Prof. Nagaraj Rao",
            message = "Thank you sir for making math so easy to understand! \uD83D\uDE4F"))
        db.appreciationDao().insert(Appreciation(studentId = s1, studentName = "Ramesh Kumar",
            tutorId = t2, tutorName = "Smt. Lakshmi Devi",
            message = "Lakshmi madam's Kannada classes are amazing! \uD83C\uDF1F"))

        // Chat messages
        db.chatDao().insert(ChatMessage(senderId = s1, receiverId = t1,
            message = "Namaste sir, I need help with quadratic equations",
            timestamp = System.currentTimeMillis() - 3600000))
        db.chatDao().insert(ChatMessage(senderId = t1, receiverId = s1,
            message = "Namaste Ramesh! Come to Saturday class, we will cover that topic.",
            timestamp = System.currentTimeMillis() - 3000000))
        db.chatDao().insert(ChatMessage(senderId = s1, receiverId = t1,
            message = "Thank you sir! I will be there \uD83D\uDE4F",
            timestamp = System.currentTimeMillis() - 2400000))
    }
}
