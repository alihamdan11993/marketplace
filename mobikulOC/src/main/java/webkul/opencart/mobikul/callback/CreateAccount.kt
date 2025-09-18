package webkul.opencart.mobikul.callback

import webkul.opencart.mobikul.databinding.ActivityCreateAccountBinding



interface CreateAccount {
    fun getBinding(createAccountBinding: ActivityCreateAccountBinding)
    fun getSateID(stateId: String)
    fun getCountryId(countryId: String)
    fun getRadioId(radioId: Int)
    fun getGroupId(groupId: Int)
}
