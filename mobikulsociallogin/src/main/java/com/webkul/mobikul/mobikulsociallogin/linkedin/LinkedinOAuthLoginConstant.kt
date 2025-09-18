package com.webkul.mobikul.mobikulsociallogin.linkedin

/**
 * Created by vedesh.kumar on 17/11/16. @Webkul Software Private limited
 */

interface LinkedinOAuthLoginConstant {
    companion object {

        /*CONSTANT FOR THE AUTHORIZATION PROCESS*/

        /*********
         * YOUR LINKEDIN APP INFO HERE
         */

        val API_KEY = "81vgcjxy44ft3c"
        val SECRET_KEY = "2LxCcw6hkEDEK3XB"
        val STATE = "E3ZYKC1T6H2yP4z123456"
        val REDIRECT_URI = "http://magento2.webkul.com/mobikul/auth/linkedin"


        val SCOPES = "r_liteprofile%20r_emailaddress"
        /** */

        //These are constants used to build the urls
        val LINKEDIN_BASE_URL = "https://www.linkedin.com/oauth/v2/"
        val AUTHORIZATION = "authorization"
        val ACCESS_TOKEN = "accessToken"

        val SECRET_KEY_PARAM = "client_secret"
        val RESPONSE_TYPE_PARAM = "response_type"
        val GRANT_TYPE_PARAM = "grant_type"
        val GRANT_TYPE = "authorization_code"
        val RESPONSE_TYPE_VALUE = "code"
        val CLIENT_ID_PARAM = "client_id"
        val SCOPE_PARAM = "scope"
        val STATE_PARAM = "state"
        val REDIRECT_URI_PARAM = "redirect_uri"
        /*---------------------------------------*/
        val QUESTION_MARK = "?"
        val AMPERSAND = "&"
        val EQUALS = "="
        val FOR_JSON_FORMATED_DATA = "&format=json"


        //Request Data constants


        val BASE_PROFILE_URL = "https://api.linkedin.com/v2/"
        val DATA_LIST = "me"
        val EMAIL = "emailAddress?q=members&projection=(elements*(handle~))"

        val OAUTH_ACCESS_TOKEN_PARAM = "oauth2_access_token"
    }
}