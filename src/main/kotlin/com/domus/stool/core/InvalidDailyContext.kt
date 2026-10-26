package com.domus.stool.core

class InvalidDailyContext(field: String, reason: String) :
    DomainException("Invalid daily context ($field): $reason", field, reason) {

    constructor(reason: String) : this("dailyContext", reason)
}
