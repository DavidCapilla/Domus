package com.domus.chores.adapters.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(SessionProperties::class)
class SelectedMemberConfig

@ConfigurationProperties(prefix = "domus.session")
data class SessionProperties(
    val cookieName: String = "domus.selected-user",
    val maxAgeDays: Long = 30,
)
