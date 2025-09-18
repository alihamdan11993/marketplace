package com.webkul.mobikul.mobikulsociallogin.linkedin


import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonInclude



/*
 * Webkul Software.
 *
 * java
 *
 * @author Webkul <support@webkul.com>
 * @category Webkul
 * @package com.webkul.mobikul
 * @copyright 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html ASL Licence
 * @link https://store.webkul.com/license.html
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class LinkedinAccessToken {

    @JsonProperty("success")

    var success: Boolean = false
    @JsonProperty("message")

    var message: String = ""
    @JsonProperty("eTag")

    var eTag: String = ""
    @JsonProperty("cartCount")

    var cartCount: Int = 0
    @JsonProperty("otherError")

    var otherError: String = ""
    @JsonProperty("access_token")

    var accessToken: String? = null
    @JsonProperty("expires_in")

    var expiresIn: Int = 0
}
