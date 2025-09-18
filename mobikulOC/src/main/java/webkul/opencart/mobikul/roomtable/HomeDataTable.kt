package webkul.opencart.mobikul.roomtable

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import webkul.opencart.mobikul.DataConvertor
import webkul.opencart.mobikul.model.gethomepage.*
import webkul.opencart.mobikul.roomdatabase.AppDataBaseConstant

@Entity(tableName = AppDataBaseConstant.ROOM_DATABASE_HOMEDATA_TABLE/*,indices = arrayOf(Index(value = AppDataBaseConstant.HOME_MODEL_DATA, unique = true))*/)
data class HomeDataTable(
        @PrimaryKey(autoGenerate = true) @ColumnInfo(name = AppDataBaseConstant.COUNT_ID) val id: Long,
        @ColumnInfo(name = "homeData") @TypeConverters(DataConvertor::class) val homeDataModel: HomeDataModel
)