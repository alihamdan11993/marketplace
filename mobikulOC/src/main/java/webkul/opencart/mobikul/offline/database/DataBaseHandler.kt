package webkul.opencart.mobikul.offline.database


import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import webkul.opencart.mobikul.BuildConfig


import java.util.ArrayList

/*
 */
class DataBaseHandler(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val CREATE_OFFLINE_DATA_TABLE = "CREATE TABLE $TABLE_OFFLINE_DATA(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, methodname VARCHAR, responsedata VARCHAR, productid VARCHAR, categoryid VARCHAR, profileurlorpageidentifier VARCHAR , orderid VARCHAR)"
        db.execSQL(CREATE_OFFLINE_DATA_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS $TABLE_OFFLINE_DATA")
        // Create tables again
        onCreate(db)
    }

    //    Methods for Offline mode
    fun updateIntoOfflineDB(methodName: String, responseData: String, id: String?) {
        val db = this.writableDatabase
        val cursor: Cursor
        try {
            when (methodName) {
                "getHomepage" -> {
                    cursor = db.rawQuery("SELECT responsedata FROM $TABLE_OFFLINE_DATA WHERE methodname = '$methodName'", null)
                    if (cursor.count != 0) {
                        cursor.moveToFirst()
                        if (cursor.getString(0) == responseData) {
                            Log.d("DataBase", "updateIntoOfflineDB: DATA IS SAME")
                        } else {
                            val values = ContentValues()
                            values.put("responsedata", responseData)
                            val selection = "methodname" + " LIKE ?"
                            val selectionArgs = arrayOf(methodName)
                            val count = db.update(TABLE_OFFLINE_DATA, values, selection, selectionArgs)
                            Log.d("DataBase", "updateIntoOfflineDB: DATA UPDATED : $count")
                        }
                    } else {
                        val values = ContentValues()
                        values.put("methodname", methodName)
                        values.put("responsedata", responseData)
                        val newRowId = db.insert(TABLE_OFFLINE_DATA, null, values)
                        Log.d("DataBase", "updateIntoOfflineDB: DATA INSERTED AT ROW NUMBER : $newRowId")
                    }
                    cursor.close()
                }
                "addtocart" -> {
                    cursor = db.rawQuery("SELECT responsedata FROM $TABLE_OFFLINE_DATA WHERE methodname = '$methodName'", null)
                    if (cursor.count != 0) {
                        cursor.moveToFirst()
                        if (cursor.getString(0) == responseData) {
                            Log.d("DataBase", "updateIntoOfflineDB: DATA IS SAME")
                        } else {
                            val values = ContentValues()
                            values.put("responsedata", responseData)
                            val selection = "methodname" + " LIKE ?"
                            val selectionArgs = arrayOf(methodName)
                            val count = db.update(TABLE_OFFLINE_DATA, values, selection, selectionArgs)
                            Log.d("DataBase", "updateIntoOfflineDB: DATA UPDATED : $count")
                        }
                    } else {
                        val values = ContentValues()
                        values.put("methodname", methodName)
                        values.put("responsedata", responseData)
                        val newRowId = db.insert(TABLE_OFFLINE_DATA, null, values)
                        Log.d("DataBase", "updateIntoOfflineDB: DATA INSERTED AT ROW NUMBER : $newRowId")
                    }
                    cursor.close()
                }
                //                case "productSearch":
                "manufacturerInfo",
                    //                case "customCollection":
                "productCategory" -> {
                    Log.d("", "updateIntoOfflineDB: $responseData")
                    cursor = db.rawQuery("SELECT responsedata FROM $TABLE_OFFLINE_DATA WHERE categoryid = '$id' and methodname = '$methodName'", null)
                    if (cursor.count != 0) {
                        cursor.moveToFirst()
                        if (cursor.getString(0) == responseData) {
                            Log.d("", "updateIntoOfflineDB: DATA IS SAME")
                        } else {
                            val values = ContentValues()
                            values.put("responsedata", responseData)
                            val selection = "categoryid" + " LIKE ?"
                            val selectionArgs = arrayOf(id)
                            val count = db.update(TABLE_OFFLINE_DATA, values, selection, selectionArgs)
                            Log.d("", "updateIntoOfflineDB: DATA UPDATED : $count")
                        }
                    } else {
                        val values = ContentValues()
                        values.put("methodname", methodName)
                        values.put("responsedata", responseData)
                        values.put("categoryid", id)
                        val newRowId = db.insert(TABLE_OFFLINE_DATA, null, values)
                        Log.d("DataBase", "updateIntoOfflineDB: DATA INSERTED AT ROW NUMBER : $newRowId")
                    }
                    cursor.close()
                }

                "getProduct" -> {
                    Log.d("DataBase", "updateIntoOfflineDB: $responseData")
                    cursor = db.rawQuery("SELECT responsedata FROM $TABLE_OFFLINE_DATA WHERE productid = '$id' and methodname = '$methodName'", null)
                    if (cursor.count != 0) {
                        cursor.moveToFirst()
                        if (cursor.getString(0) == responseData) {
                            Log.d("DataBase", "updateIntoOfflineDB: DATA IS SAME")
                        } else {
                            val values = ContentValues()
                            values.put("responsedata", responseData)
                            val selection = "productid" + " LIKE ?"
                            val selectionArgs = arrayOf(id)
                            val count = db.update(TABLE_OFFLINE_DATA, values, selection, selectionArgs)
                            Log.d("DataBase", "updateIntoOfflineDB: DATA UPDATED : $count")
                        }
                    } else {
                        val values = ContentValues()
                        values.put("methodname", methodName)
                        values.put("responsedata", responseData)
                        values.put("productid", id)
                        val newRowId = db.insert(TABLE_OFFLINE_DATA, null, values)
                        Log.d("DataBase", "updateIntoOfflineDB: DATA INSERTED AT ROW NUMBER : $newRowId")
                    }
                    cursor.close()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    fun selectFromOfflineDB(methodName: String, id: String?): Cursor? {
        val db = this.writableDatabase
        Log.d("DataBase", "selectFromOfflineDB: No internet connection")
        when (methodName) {
            "getHomepage" -> return db.rawQuery("SELECT responsedata, methodname FROM $TABLE_OFFLINE_DATA WHERE methodname = '$methodName'", null)
            //            case "productSearch":
            "manufacturerInfo",
                //            case "customCollection":
            "productCategory" -> return db.rawQuery("SELECT responsedata, methodname FROM $TABLE_OFFLINE_DATA WHERE categoryid = '$id' and methodname = '$methodName'", null)
            "getProduct" -> return db.rawQuery("SELECT responsedata, methodname FROM $TABLE_OFFLINE_DATA WHERE productid = '$id'", null)
            "addtocart" -> return db.rawQuery("SELECT responsedata, methodname FROM $TABLE_OFFLINE_DATA WHERE productid = '$id'", null)
            else -> return null
        }
    }

    companion object {

        // Database Version
        private val DATABASE_VERSION = 2

        // Database Name
        private val DATABASE_NAME = "webkul.opencart.mobikul"//BuildConfig.APPLICATION_ID

        // Contacts table name
        private val TABLE_OFFLINE_DATA = "OFFLINE"
    }
}