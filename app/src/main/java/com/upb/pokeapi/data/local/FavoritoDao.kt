package com.upb.pokeapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {

    @Query("SELECT * FROM favoritos ORDER BY agregadoEn DESC")
    fun observarFavoritos(): Flow<List<FavoritoEntity>>

    // Ejercicio 2: el mismo listado, pero ordenado alfabeticamente.
    @Query("SELECT * FROM favoritos ORDER BY nombre ASC")
    fun observarFavoritosPorNombre(): Flow<List<FavoritoEntity>>

    // Solo los ids: basta para pintar el corazon relleno o vacio.
    @Query("SELECT id FROM favoritos")
    fun observarIdsFavoritos(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    // Ejercicio 4: leer un favorito y cambiar solo su nota.
    @Query("SELECT * FROM favoritos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): FavoritoEntity?

    @Query("UPDATE favoritos SET nota = :nota WHERE id = :id")
    suspend fun actualizarNota(id: Int, nota: String?)
}
