package nith.daily.myexpensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import nith.daily.myexpensetracker.data.local.entity.AutoPayEntity

@Dao
interface AutoPayDao {
    @Query("SELECT * FROM autopays ORDER BY dueDate ASC")
    fun getAllAutoPays(): Flow<List<AutoPayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAutoPay(autoPay: AutoPayEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(autoPays: List<AutoPayEntity>)

    @Update
    suspend fun updateAutoPay(autoPay: AutoPayEntity)

    @Query("DELETE FROM autopays WHERE id = :autoPayId")
    suspend fun deleteAutoPayById(autoPayId: String)

    @Query("DELETE FROM autopays")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM autopays")
    suspend fun getCount(): Int
}
