package webkul.opencart.mobikul.roomdatabase

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = AppDataBaseConstant.ROOM_DATABASE_RECENT_SEARCH_TABLE, indices = [(Index(value = [(AppDataBaseConstant.WORD)], unique = true))])
class RecentSearchTable {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = AppDataBaseConstant.ID)
    var id: Long = 0

    @ColumnInfo(name = AppDataBaseConstant.WORD)
    var word: String = ""
}