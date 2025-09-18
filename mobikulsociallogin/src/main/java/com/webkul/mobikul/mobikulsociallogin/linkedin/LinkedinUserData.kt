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
class LinkedinUserData {

    @JsonProperty("localizedLastName")

    var localizedLastName: String = ""
    @JsonProperty("lastName")

    var lastName: LastName = LastName()
    @JsonProperty("firstName")

    var firstName: FirstName = FirstName()
    @JsonProperty("id")

    var id: String = ""
    @JsonProperty("localizedFirstName")

    var localizedFirstName: String = ""

    var emailAddress: String = ""
}
