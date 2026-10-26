package com.domus.stool.core

class InvalidBowelMovement(field: String, reason: String) :
    DomainException("Invalid bowel movement ($field): $reason", field, reason) {

    constructor(reason: String) : this("bowelMovement", reason)
}
