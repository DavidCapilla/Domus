package com.domus.chores.adapters.config

import com.domus.chores.core.HouseholdMembers
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class HouseholdMembersConfigTest {

    @Autowired
    private lateinit var householdMembers: HouseholdMembers

    @Test
    fun `loads configured household members in order`() {
        val members = householdMembers.all()

        assertThat(members.map { it.id }).containsExactly("david", "partner")
        assertThat(members.map { it.displayName }).containsExactly("David", "Partner")
    }

    @Test
    fun `finds a member by id`() {
        assertThat(householdMembers.byId("david")!!.displayName).isEqualTo("David")
        assertThat(householdMembers.byId("unknown")).isNull()
    }
}
