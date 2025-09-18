package webkul.opencart.mobikul.roomdatabase

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RecentSearchDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSearchWord(recentSearchTable: RecentSearchTable)

    @Query("SELECT * from recentSearch ORDER BY id DESC LIMIT 10")
    fun getRecentSearch(): List<RecentSearchTable>

    @Query(AppDataBaseConstant.DELETE_QUERY)
    fun deleteDatafromResentSearchTable()
}