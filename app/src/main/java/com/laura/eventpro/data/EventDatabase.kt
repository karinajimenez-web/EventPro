package com.laura.eventpro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UserEntity::class, ServiceEntity::class, ReservationEntity::class, ReservationServiceCrossRef::class],
    version = 8,
    exportSchema = false
)
abstract class EventDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao
    abstract fun reservationDao(): ReservationDao

    companion object {
        @Volatile private var INSTANCE: EventDatabase? = null

        fun get(context: Context): EventDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, EventDatabase::class.java, "eventpro.db")
                .addCallback(SeedCallback)
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
        }

        private val SeedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                seedDatabase(db)
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                try {
                    val cursor = db.query("SELECT COUNT(*) FROM users")
                    if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                        seedDatabase(db)
                    }
                    cursor.close()
                } catch (_: Exception) {
                    seedDatabase(db)
                }
            }

            private fun seedDatabase(db: SupportSQLiteDatabase) {
                try {
                    // 1. Crear los 2 usuarios de prueba (Laura y Carlos)
                    db.execSQL("INSERT OR IGNORE INTO users (id, name, email, phone, city, password) VALUES (1, 'Laura', 'laura@correo.com', '+57 3101234567', 'Pereira', '1234')")
                    db.execSQL("INSERT OR IGNORE INTO users (id, name, email, phone, city, password) VALUES (2, 'Carlos', 'carlos@correo.com', '+57 3209876543', 'Manizales', '1234')")

                    // 2. Helper para insertar los 8 servicios profesionales
                    fun insertProfessionalServices(userId: Long) {
                        val services = listOf(
                            arrayOf<Any>(userId, "Decoración", "Ambientación temática elegante con arcos y centros de mesa", 450000, "Decoración", 0),
                            arrayOf<Any>(userId, "Catering y alimentación", "Banquete gourmet de 3 tiempos para invitados", 28000, "Catering y alimentación", 1),
                            arrayOf<Any>(userId, "Fotografía y video", "Cobertura completa en alta definición y drone", 350000, "Fotografía y video", 0),
                            arrayOf<Any>(userId, "Música y DJ", "DJ profesional, amplificación de alta fidelidad y luces rítmicas", 500000, "Música y DJ", 0),
                            arrayOf<Any>(userId, "Salones y lugares", "Hacienda o salón exclusivo con capacidad para 200 personas", 1200000, "Salones y lugares", 0),
                            arrayOf<Any>(userId, "Repostería y tortas", "Torta personalizada de 3 pisos y estación de postres finos", 220000, "Repostería y tortas", 0),
                            arrayOf<Any>(userId, "Flores y arreglos", "Arreglos florales naturales y decoración botánica de lujo", 300000, "Flores y arreglos", 0),
                            arrayOf<Any>(userId, "Iluminación y sonido", "Iluminación arquitectónica LED ambiental y sonido profesional", 400000, "Iluminación y sonido", 0)
                        )
                        services.forEach {
                            db.execSQL("INSERT OR IGNORE INTO services (userId, name, description, price, category, perGuest) VALUES (?, ?, ?, ?, ?, ?)", it)
                        }
                    }

                    insertProfessionalServices(1L)
                    insertProfessionalServices(2L)

                    // 3. Reservas iniciales para Usuario 1 (Laura)
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (1, 'Sofía Gómez', 'sofia@mail.com', 'Boda', '12/10/2024', 100, 'Confirmada', 5300000, 'Pereira', 1000)")
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (1, 'Andrés Ruiz', 'andres@mail.com', 'Cumpleaños', '15/11/2024', 50, 'Confirmada', 2800000, 'Pereira', 2000)")
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (1, 'Valentina Torres', 'valen@mail.com', 'Quinceañeros', '20/12/2024', 120, 'Pendiente', 6100000, 'Dosquebradas', 3000)")
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (1, 'Mateo Castro', 'mateo@mail.com', 'Eventos empresariales', '05/09/2024', 80, 'Cancelada', 4000000, 'Armenia', 4000)")

                    // 4. Reservas iniciales para Usuario 2 (Carlos)
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (2, 'Lucía Méndez', 'lucia@mail.com', 'Graduaciones', '10/01/2025', 90, 'Confirmada', 2550000, 'Manizales', 5000)")
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (2, 'Esteban Morales', 'esteban@mail.com', 'Reuniones especiales', '22/02/2025', 40, 'Pendiente', 1850000, 'Manizales', 6000)")
                    db.execSQL("INSERT INTO reservations (userId, client, email, eventType, date, guests, status, total, city, createdAt) VALUES (2, 'Camila Rojas', 'camila@mail.com', 'Boda', '14/03/2025', 150, 'Cancelada', 3200000, 'Armenia', 7000)")
                } catch (_: Exception) {}
            }
        }
    }
}
