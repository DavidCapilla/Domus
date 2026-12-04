package com.domus.chores.adapters.config

import com.domus.chores.core.HouseholdMember
import com.domus.chores.core.HouseholdMembers
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component

@Configuration
@EnableConfigurationProperties(HouseholdProperties::class)
class HouseholdMembersConfig

@ConfigurationProperties(prefix = "domus.household")
data class HouseholdProperties(
    val members: List<HouseholdMemberProperties> = emptyList(),
)

data class HouseholdMemberProperties(
    val id: String = "",
    val displayName: String = "",
    val emoji: String? = null,
    val color: String? = null,
)

@Component
class ConfiguredHouseholdMembers(
    properties: HouseholdProperties,
) : HouseholdMembers {

    private val members: List<HouseholdMember> = properties.members.map {
        HouseholdMember(
            id = it.id,
            displayName = it.displayName,
            emoji = it.emoji,
            color = it.color,
        )
    }

    init {
        require(members.map { it.id }.distinct().size == members.size) {
            "Household member ids must be unique"
        }
    }

    override fun all(): List<HouseholdMember> = members

    override fun byId(id: String): HouseholdMember? = members.find { it.id == id }
}
