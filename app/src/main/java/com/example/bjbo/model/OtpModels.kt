package com.example.bjbo.model

data class OtpVerifyRequest(
    val email: String,
    val otp: String
)

data class OtpResendRequest(
    val email: String
)

data class OtpResponseData(
    val email: String,
    val cooldown: Int = 60
)
