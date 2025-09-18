package webkul.opencart.mobikul.marketplace.addProduct.model.attributemodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */
class Languages {

    @SerializedName("text_language")
    @Expose
    var textLanguage: String? = null
    @SerializedName("code")
    @Expose
    var code: String? = null
    @SerializedName("image")
    @Expose
    var image: String? = null
    @SerializedName("languages")
    @Expose
    var languages: List<Language>? = null

}
