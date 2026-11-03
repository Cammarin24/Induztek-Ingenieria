package com.example.protocolosinduztekapp.repository.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.protocolosinduztekapp.repository.models.UserEntity

@Dao
interface UserDao {

    // Consulta para validar el login buscando coincidencia de usuario y contraseña
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}