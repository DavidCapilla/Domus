package com.domus.stool.core

class InvalidIrritantExposure(field: String, reason: String) :
    DomainException("Invalid irritant exposure ($field): $reason", field, reason) {

    constructor(reason: String) : this("irritantExposure", reason)
}
