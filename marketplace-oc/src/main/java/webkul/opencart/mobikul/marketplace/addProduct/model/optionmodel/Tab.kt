package webkul.opencart.mobikul.marketplace.addProduct.model.optionmodel

/**
 * Webkul Software. *
 *
 * @author Webkul
 * @Mobikul
 * @OpenCartMobikul
 * @copyright Copyright (c) 2010-2018 Webkul Software Private Limited (https://webkul.com)
 * @license https://store.webkul.com/license.html
 */

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Tab {

    @SerializedName("options")
    @Expose
    var options: Options? = null

}
