package webkul.opencart.mobikul

import androidx.fragment.app.Fragment
import org.hamcrest.MatcherAssert
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import webkul.opencart.mobikul.fragment.ShippingMethod
import webkul.opencart.mobikul.utils.Validation

@RunWith(MockitoJUnitRunner::class)
class MainActivityUnitTesting {

    @Test
    fun runUnitTest() {
        MatcherAssert.assertThat("Check_Shipping_Method",Validation.isEmailValid("asdfljsdf@sdfsdf.com"))
    }

}
