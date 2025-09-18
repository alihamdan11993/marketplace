/*
 * Webkul Software.
 *
 * Kotlin
 *
 * @author Webkul <support@webkul.com>
 * @category Webkul
 * @package com.webkul.mobikul
 * @copyright 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html ASL Licence
 * @link https://store.webkul.com/license.html
 */

package com.webkul.mobikul.mobikulsociallogin.linkedin

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface LinkedInApiDetails {

    @POST
    fun getLinkedinAccessTokenReq(@Url url: String): Call<LinkedinAccessToken>

    @GET
    fun getLinkedinUserData(@Url url: String): Call<LinkedinUserData>

    @GET
    fun getLinkedinUserEmail(@Url url: String): Call<LinkedinUserEmail>
}