package com.webkul.mobikul.mobikulsociallogin.linkedin


import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonInclude



@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
class Element {

    @JsonProperty("handle~")

    var handle: Handle = Handle()

}