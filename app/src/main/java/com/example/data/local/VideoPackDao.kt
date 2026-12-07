package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoPackDao {
    @Query("SELECT * FROM video_packs ORDER BY createdAt DESC")
    fun getAllPacks(): Flow<List<VideoPackEntity>>

    @Query("SELECT * FROM video_packs WHERE id = :id LIMIT 1")
    suspend fun getPackById(id: Long): VideoPackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPack(pack: VideoPackEntity): Long

    @Query("UPDATE video_packs SET thumbnailPath = :thumbnailPath WHERE id = :id")
    suspend fun updateThumbnailPath(id: Long, thumbnailPath: String)

    @Query("DELETE FROM video_packs WHERE id = :id")
    suspend fun deletePackById(id: Long)
}
