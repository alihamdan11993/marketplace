package webkul.opencart.mobikul.cartdataBase

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.jetbrains.annotations.NotNull
import webkul.opencart.mobikul.roomdatabase.AppDataBaseConstant

@Dao
interface AddToCartDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAddToCart(addCartTable: AddCartTable)

    @Query("SELECT * from addCart ORDER BY id DESC LIMIT 10")
    fun getAddToCart(): List<AddCartTable>

    @Query(AppDataBaseConstant.ADD_TO_CART_DELETE_QUERY)
    fun deleteAddToCart(@NotNull productID: String) : Int
}