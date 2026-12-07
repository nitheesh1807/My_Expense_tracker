package nith.daily.myexpensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nith.daily.myexpensetracker.data.local.entity.UserCardEntity

@Dao
interface UserCardDao {
    @Query("SELECT * FROM user_cards ORDER BY isPrimary DESC, id ASC")
    fun getAllUserCards(): Flow<List<UserCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserCard(card: UserCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<UserCardEntity>)

    @Query("DELETE FROM user_cards WHERE id = :cardId")
    suspend fun deleteUserCardById(cardId: String)

    @Query("DELETE FROM user_cards")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM user_cards")
    suspend fun getCount(): Int
}
