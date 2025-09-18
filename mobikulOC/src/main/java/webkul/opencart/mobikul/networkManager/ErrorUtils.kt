//package webkul.opencart.mobikul.networkManager
//
//import android.content.Context
//import retrofit2.Response
//import java.io.IOException
//
//object ErrorUtils {
//
//    fun parseError(context: Context, response: Response<*>): NetworkErrorHandler? {
////        val converter = ApiClient.getClient(context).responseBodyConverter(NetworkErrorHandler::class.java, arrayOfNulls<Annotation>(0))
//
//        var error: NetworkErrorHandler? = null
//
//        try {
////            error = converter.convert(response.errorBody())
//        } catch (e: IOException) {
//            return NetworkErrorHandler()
//        }
//
//        return error
//    }
//}