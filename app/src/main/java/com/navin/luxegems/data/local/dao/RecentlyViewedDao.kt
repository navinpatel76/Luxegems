package com.navin.luxegems.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.navin.luxegems.data.local.entity.RecentlyViewedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentlyViewedDao {

    companion object {
        const val MAX_ITEMS = 20
    }

    @Query("SELECT * FROM recently_viewed ORDER BY viewed_at DESC LIMIT :limit")
    fun getRecentlyViewed(limit: Int = MAX_ITEMS): Flow<List<RecentlyViewedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RecentlyViewedEntity)

    @Query(
        """
        DELETE FROM recently_viewed
        WHERE product_id NOT IN (
            SELECT product_id FROM recently_viewed
            ORDER BY viewed_at DESC
            LIMIT :maxItems
        )
        """,
    )
    suspend fun pruneOld(maxItems: Int = MAX_ITEMS)
}
