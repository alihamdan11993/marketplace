package webkul.opencart.mobikul.callback

import java.util.ArrayList

import webkul.opencart.mobikul.adapterModel.CarousalAdapterModel


interface HomeBrands {
    fun getBrands(carousalAdapterModels: ArrayList<CarousalAdapterModel>)
}
