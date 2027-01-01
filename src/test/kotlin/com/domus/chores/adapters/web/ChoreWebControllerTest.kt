package com.domus.chores.adapters.web

import com.domus.chores.core.Area
import com.domus.chores.core.ChoreName
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.createChore
import jakarta.servlet.http.Cookie
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.not
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate

@WebMvcTest(ChoreWebController::class)
@Import(ChoreWebControllerTestConfig::class)
class ChoreWebControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeChoreRepository

    @Autowired
    private lateinit var historyRepository: FakeHistoryRepository

    @BeforeEach
    fun setUp() {
        repository.reset()
        historyRepository.reset()
    }

    @Nested
    inner class DashboardPage {
        @Test
        fun `renders full page with title and add button`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Chores Dashboard")))
                .andExpect(content().string(containsString("openModal")))
        }

        @Test
        fun `renders the shared navigation`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("aria-label=\"Primary\"")))
                .andExpect(content().string(containsString("aria-current=\"page\"")))
                .andExpect(content().string(containsString("href=\"/shopping\"")))
        }

        @Test
        fun `serves local assets only`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("/css/app.css")))
                .andExpect(content().string(containsString("/vendor/htmx.min.js")))
                .andExpect(content().string(containsString("/vendor/sweetalert2.all.min.js")))
                .andExpect(content().string(containsString("/js/app.js")))
                .andExpect(content().string(not(containsString("cdn."))))
                .andExpect(content().string(not(containsString("unpkg.com"))))
                .andExpect(content().string(not(containsString("jsdelivr"))))
        }

        @Test
        fun `renders modal with form fields`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("add-chore-modal")))
                .andExpect(content().string(containsString("name=\"name\"")))
                .andExpect(content().string(containsString("name=\"dueDate\"")))
                .andExpect(content().string(containsString("value=\"one_time\"")))
                .andExpect(content().string(containsString("value=\"every_n_days\"")))
                .andExpect(content().string(containsString("name=\"days\"")))
                .andExpect(content().string(containsString("name=\"area\"")))
                .andExpect(content().string(containsString("Kitchen")))
        }

        @Test
        fun `add form defaults to no area`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("value=\"NONE\" selected=\"selected\"")))
        }

        @Test
        fun `modal form posts to correct endpoint`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("hx-post=\"/chores\"")))
                .andExpect(content().string(containsString("hx-target=\"#chore-list\"")))
                .andExpect(content().string(containsString("hx-swap=\"outerHTML\"")))
        }

        @Test
        fun `add form has assignee select with members and unassigned default`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("name=\"assigneeId\"")))
                .andExpect(content().string(containsString(">Unassigned</option>")))
                .andExpect(content().string(containsString("value=\"david\"")))
                .andExpect(content().string(containsString("🙂 David")))
                .andExpect(content().string(containsString("value=\"partner\"")))
                .andExpect(content().string(containsString("🌷 Partner")))
        }

        @Test
        fun `add form has an auto rotate checkbox`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("name=\"autoRotate\"")))
                .andExpect(content().string(containsString("Rotate assignee on completion")))
        }

        @Test
        fun `days field defaults to 7 and is hidden by default`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("value=\"7\"")))
                .andExpect(content().string(containsString("display:none")))
        }

        @Test
        fun `recurring days group is in the add form`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("recurring-days")))
                .andExpect(content().string(containsString("style=\"display:none\"")))
                .andExpect(content().string(containsString("every")))
                .andExpect(content().string(containsString("days")))
        }

        @Test
        fun `renders overdue section with chore names`() {
            repository.save(createChore(name = "Overdue chore", dueDate = LocalDate.of(2026, 6, 8)))

            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("Overdue")))
                .andExpect(content().string(containsString("Overdue chore")))
        }

        @Test
        fun `orders chores within a section by due date`() {
            repository.save(createChore(name = "Earlier overdue", dueDate = LocalDate.of(2026, 6, 1)))
            repository.save(createChore(name = "Later overdue", dueDate = LocalDate.of(2026, 6, 5)))

            val content =
                mockMvc
                    .perform(get("/"))
                    .andReturn()
                    .response.contentAsString

            assertTrue(content.indexOf("Earlier overdue") < content.indexOf("Later overdue"))
        }

        @Test
        fun `renders due today and upcoming sections`() {
            repository.save(createChore(name = "Today chore", dueDate = LocalDate.of(2026, 6, 9)))
            repository.save(createChore(name = "Future chore", dueDate = LocalDate.of(2026, 6, 15)))

            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("Due Today")))
                .andExpect(content().string(containsString("Today chore")))
                .andExpect(content().string(containsString("Upcoming")))
                .andExpect(content().string(containsString("Future chore")))
        }

        @Test
        fun `shows empty message when no chores`() {
            repository.allChores.forEach { repository.delete(it.id) }

            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("No overdue chores")))
                .andExpect(content().string(containsString("No chores due today")))
                .andExpect(content().string(containsString("No upcoming chores")))
        }

        @Test
        fun `modal is hidden by default`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("add-chore-modal")))
                .andExpect(content().string(containsString("hidden")))
        }

        @Test
        fun `detail modal is present in page`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("detail-chore-modal")))
                .andExpect(content().string(containsString("Chore details")))
                .andExpect(content().string(containsString("closeDetailModal")))
        }

        @Test
        fun `cards have status data attribute`() {
            repository.save(
                createChore(
                    name = "Badge test chore",
                    dueDate = LocalDate.of(2026, 6, 2),
                ),
            )

            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("data-status=\"overdue\"")))
                .andExpect(content().string(containsString("Overdue")))
        }

        @Test
        fun `renders area filter bar with all option`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("id=\"area-filter\"")))
                .andExpect(content().string(containsString("data-filter-area=\"ALL\"")))
                .andExpect(content().string(containsString(">All</button>")))
        }

        @Test
        fun `renders a filter option per area with emoji and label`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("data-filter-area=\"KITCHEN\"")))
                .andExpect(content().string(containsString("data-filter-area=\"BATHROOM\"")))
                .andExpect(content().string(containsString("data-filter-area=\"ENTIRE_HOUSE\"")))
                .andExpect(content().string(containsString("🔪 Kitchen")))
                .andExpect(content().string(containsString("🏠 Entire house")))
        }

        @Test
        fun `area filter includes the no area option`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("data-filter-area=\"NONE\"")))
                .andExpect(content().string(containsString("❓ No Area")))
        }

        @Test
        fun `renders assignee filter with everyone members and unassigned`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("id=\"assignee-filter\"")))
                .andExpect(content().string(containsString("data-filter-assignee=\"ALL\"")))
                .andExpect(content().string(containsString(">Everyone</button>")))
                .andExpect(content().string(containsString("data-filter-assignee=\"david\"")))
                .andExpect(content().string(containsString("🙂 David")))
                .andExpect(content().string(containsString("data-filter-assignee=\"partner\"")))
                .andExpect(content().string(containsString("🌷 Partner")))
                .andExpect(content().string(containsString("data-filter-assignee=\"NONE\"")))
                .andExpect(content().string(containsString(">Unassigned</button>")))
        }

        @Test
        fun `renders mobile filter toggle and collapsed filter wrapper`() {
            mockMvc
                .perform(get("/"))
                .andExpect(content().string(containsString("id=\"filter-toggle\"")))
                .andExpect(content().string(containsString("aria-controls=\"chore-filters\"")))
                .andExpect(content().string(containsString("aria-expanded=\"false\"")))
                .andExpect(content().string(containsString("md:hidden")))
                .andExpect(content().string(containsString("id=\"chore-filters\"")))
                .andExpect(content().string(containsString("class=\"hidden md:block\"")))
        }
    }

    @Nested
    inner class ChoreListFragment {
        @Test
        fun `returns only the chore-list fragment`() {
            mockMvc
                .perform(get("/chores"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("chore-list")))
                .andExpect(content().string(not(containsString("<html"))))
        }

        @Test
        fun `lists chores in the fragment`() {
            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("Placeholder chore")))
        }

        @Test
        fun `fragment contains overdue today and upcoming sections`() {
            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("Overdue")))
                .andExpect(content().string(containsString("Due Today")))
                .andExpect(content().string(containsString("Upcoming")))
        }

        @Test
        fun `card shows area emoji as secondary metadata`() {
            repository.save(createChore(name = "Kitchen chore", area = Area.KITCHEN))

            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("Kitchen chore")))
                .andExpect(content().string(containsString("data-area=\"KITCHEN\"")))
                .andExpect(content().string(containsString(">🔪<")))
                .andExpect(content().string(containsString("title=\"Kitchen\"")))
        }

        @Test
        fun `card does not show an area emoji when no area is set`() {
            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("data-area=\"NONE\"")))
                .andExpect(content().string(not(containsString(">No Area<"))))
                .andExpect(content().string(not(containsString(">🔪<"))))
        }

        @Test
        fun `card shows the assignee when assigned`() {
            repository.save(createChore(name = "Assigned chore", assigneeId = "david"))

            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("Assigned chore")))
                .andExpect(content().string(containsString(">🙂<")))
                .andExpect(content().string(containsString(">David<")))
        }

        @Test
        fun `card does not show an assignee when unassigned`() {
            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(not(containsString(">David<"))))
                .andExpect(content().string(not(containsString(">🙂<"))))
        }

        @Test
        fun `cards expose the assignee id for filtering`() {
            repository.save(createChore(name = "Assigned chore", assigneeId = "david"))

            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("data-assignee=\"david\"")))
        }

        @Test
        fun `unassigned cards expose the none assignee for filtering`() {
            mockMvc
                .perform(get("/chores"))
                .andExpect(content().string(containsString("data-assignee=\"NONE\"")))
        }
    }

    @Nested
    inner class AddChore {
        @Test
        fun `creates chore and returns updated fragment`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "New chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name),
                ).andExpect(status().isOk)
                .andExpect(content().string(containsString("New chore")))
                .andExpect(content().string(containsString("Placeholder chore")))
        }

        @Test
        fun `creates recurring chore with every_n_days`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Recurring chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "every_n_days")
                        .param("days", "3")
                        .param("area", Area.NONE.name),
                ).andExpect(status().isOk)
                .andExpect(content().string(containsString("Recurring chore")))
        }

        @Test
        fun `creates chore assigned to a member`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "New assigned chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name)
                        .param("assigneeId", "david"),
                ).andExpect(status().isOk)
                .andExpect(content().string(containsString("New assigned chore")))
                .andExpect(content().string(containsString(">David<")))
        }

        @Test
        fun `creates a chore with auto rotate`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Rotating chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "every_n_days")
                        .param("days", "3")
                        .param("area", Area.NONE.name)
                        .param("assigneeId", "david")
                        .param("autoRotate", "on"),
                ).andExpect(status().isOk)

            assertTrue(repository.findByName(ChoreName.of("Rotating chore"))!!.autoRotate)
        }

        @Test
        fun `returns error for unknown assignee`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Bad assignee chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name)
                        .param("assigneeId", "unknown"),
                ).andExpect(status().isOk)
                .andExpect(header().string("HX-Trigger", containsString("Unknown assignee")))
        }

        @Test
        fun `returns error when name is blank`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name),
                ).andExpect(header().string("HX-Trigger", containsString("Name is required")))
        }

        @Test
        fun `returns error when days is invalid`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Bad chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "every_n_days")
                        .param("days", "")
                        .param("area", Area.NONE.name),
                ).andExpect(
                    header().string(
                        "HX-Trigger",
                        containsString("Days must be a positive number"),
                    ),
                )
        }

        @Test
        fun `returns error when days is zero`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Bad chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "every_n_days")
                        .param("days", "0")
                        .param("area", Area.NONE.name),
                ).andExpect(
                    header().string(
                        "HX-Trigger",
                        containsString("Days must be a positive number"),
                    ),
                )
        }

        @Test
        fun `returns error message when chore already exists`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Placeholder chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name),
                ).andExpect(status().isOk)
                .andExpect(
                    header().string(
                        "HX-Trigger",
                        containsString("A chore with this name already exists"),
                    ),
                )
        }

        @Test
        fun `creates chore without area succeeds`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "No-area chore")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time"),
                ).andExpect(status().isOk)
                .andExpect(content().string(containsString("No-area chore")))
        }

        @Test
        fun `returns fragment without html wrapping`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Fragment test")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name),
                ).andExpect(content().string(not(containsString("<html"))))
        }
    }

    @Nested
    inner class EditChore {
        @Test
        fun `returns edit form with pre-filled name`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(get("/chores/{id}/edit", id))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("value=\"Placeholder chore\"")))
                .andExpect(content().string(containsString("hx-put=\"/chores/$id\"")))
        }

        @Test
        fun `edit form has save and cancel buttons`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(get("/chores/{id}/edit", id))
                .andExpect(content().string(containsString("Save")))
                .andExpect(content().string(containsString("Cancel")))
                .andExpect(content().string(containsString("name=\"area\"")))
        }

        @Test
        fun `edit form checks auto rotate when enabled`() {
            repository.save(createChore(name = "Rotating edit", autoRotate = true))
            val id = repository.findByName(ChoreName.of("Rotating edit"))!!.id

            mockMvc
                .perform(get("/chores/{id}/edit", id))
                .andExpect(content().string(containsString("name=\"autoRotate\"")))
                .andExpect(content().string(containsString("checked=\"checked\"")))
        }

        @Test
        fun `edit form preselects the current assignee`() {
            repository.save(createChore(name = "Assigned edit", assigneeId = "partner"))
            val id = repository.findByName(ChoreName.of("Assigned edit"))!!.id

            mockMvc
                .perform(get("/chores/{id}/edit", id))
                .andExpect(content().string(containsString("name=\"assigneeId\"")))
                .andExpect(content().string(containsString("value=\"partner\"")))
                .andExpect(content().string(containsString("selected=\"selected\">🌷 Partner</option>")))
        }

        @Test
        fun `returns error message for non-existent chore`() {
            mockMvc
                .perform(get("/chores/{id}/edit", "00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Chore not found")))
        }
    }

    @Nested
    inner class UpdateChore {
        @Test
        fun `updates chore and returns fragment`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(
                    put("/chores/{id}", id)
                        .param("name", "Updated chore")
                        .param("dueDate", "2026-06-25")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name),
                ).andExpect(status().isOk)
                .andExpect(content().string(not(containsString("Placeholder chore"))))
                .andExpect(content().string(containsString("Updated chore")))
        }

        @Test
        fun `returns error when new name is blank`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(
                    put("/chores/{id}", id)
                        .param("name", "")
                        .param("dueDate", "2026-06-25")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name),
                ).andExpect(header().string("HX-Trigger", containsString("Name is required")))
        }

        @Test
        fun `updates chore auto rotate`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(
                    put("/chores/{id}", id)
                        .param("name", "Placeholder chore")
                        .param("dueDate", "2026-06-25")
                        .param("scheduleType", "every_n_days")
                        .param("days", "3")
                        .param("area", Area.NONE.name)
                        .param("autoRotate", "on"),
                ).andExpect(status().isOk)

            assertTrue(repository.findById(id)!!.autoRotate)
        }

        @Test
        fun `updates chore assignee`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(
                    put("/chores/{id}", id)
                        .param("name", "Placeholder chore")
                        .param("dueDate", "2026-06-25")
                        .param("scheduleType", "one_time")
                        .param("area", Area.NONE.name)
                        .param("assigneeId", "partner"),
                ).andExpect(status().isOk)
                .andExpect(content().string(containsString(">Partner<")))
        }

        @Test
        fun `updates chore without area succeeds`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(
                    put("/chores/{id}", id)
                        .param("name", "Updated chore")
                        .param("dueDate", "2026-06-25")
                        .param("scheduleType", "one_time"),
                ).andExpect(status().isOk)
                .andExpect(content().string(containsString("Updated chore")))
        }
    }

    @Nested
    inner class ChoreDetail {
        @Test
        fun `returns detail with name due date schedule and area`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(get("/chores/{id}/detail", id))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Placeholder chore")))
                .andExpect(content().string(containsString("Due date")))
                .andExpect(content().string(containsString("Schedule")))
                .andExpect(content().string(containsString("Area")))
        }

        @Test
        fun `detail has edit and delete buttons`() {
            val id = repository.allChores.first().id
            mockMvc
                .perform(get("/chores/{id}/detail", id))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Edit")))
                .andExpect(content().string(containsString("Delete")))
        }

        @Test
        fun `detail shows area`() {
            val repo = repository
            repo.save(com.domus.chores.createChore(name = "Kitchen Chore", area = Area.KITCHEN))
            val id = repo.findByName(ChoreName.of("Kitchen Chore"))!!.id
            mockMvc
                .perform(get("/chores/{id}/detail", id))
                .andExpect(content().string(containsString("Area")))
                .andExpect(content().string(containsString("Kitchen")))
        }

        @Test
        fun `detail shows the assignee when assigned`() {
            repository.save(createChore(name = "Assigned detail", assigneeId = "david"))
            val id = repository.findByName(ChoreName.of("Assigned detail"))!!.id

            mockMvc
                .perform(get("/chores/{id}/detail", id))
                .andExpect(content().string(containsString("Assignee")))
                .andExpect(content().string(containsString("David")))
        }

        @Test
        fun `detail shows unassigned when no assignee is set`() {
            val id = repository.allChores.first().id

            mockMvc
                .perform(get("/chores/{id}/detail", id))
                .andExpect(content().string(containsString("Assignee")))
                .andExpect(content().string(containsString("Unassigned")))
        }

        @Test
        fun `returns error message for non-existent chore`() {
            mockMvc
                .perform(get("/chores/{id}/detail", "00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Chore not found")))
        }

        @Test
        fun `detail shows history newest first`() {
            val chore = repository.allChores.first()
            historyRepository.append(
                HistoryEvent(
                    eventId = java.util.UUID.randomUUID(),
                    type = HistoryEventType.CREATED,
                    occurredAt = java.time.Instant.parse("2026-06-09T10:00:00Z"),
                    snapshot = chore,
                ),
            )
            historyRepository.append(
                HistoryEvent(
                    eventId = java.util.UUID.randomUUID(),
                    type = HistoryEventType.UPDATED,
                    occurredAt = java.time.Instant.parse("2026-06-09T11:00:00Z"),
                    snapshot = chore.copy(name = ChoreName.of("Renamed")),
                ),
            )

            val content =
                mockMvc
                    .perform(get("/chores/{id}/detail", chore.id))
                    .andExpect(status().isOk)
                    .andExpect(content().string(containsString("History")))
                    .andReturn()
                    .response.contentAsString

            assertTrue(content.indexOf("UPDATED") < content.indexOf("CREATED"))
        }

        @Test
        fun `detail collapses history beyond the latest event`() {
            val chore = repository.allChores.first()
            historyRepository.append(
                HistoryEvent(
                    eventId = java.util.UUID.randomUUID(),
                    type = HistoryEventType.CREATED,
                    occurredAt = java.time.Instant.parse("2026-06-09T10:01:00Z"),
                    snapshot = chore.copy(name = ChoreName.of("Version 1")),
                ),
            )
            (2..4).forEach { version ->
                historyRepository.append(
                    HistoryEvent(
                        eventId = java.util.UUID.randomUUID(),
                        type = HistoryEventType.UPDATED,
                        occurredAt = java.time.Instant.parse("2026-06-09T1$version:00:00Z"),
                        snapshot = chore.copy(name = ChoreName.of("Version $version")),
                    ),
                )
            }

            val content =
                mockMvc
                    .perform(get("/chores/{id}/detail", chore.id))
                    .andExpect(status().isOk)
                    .andExpect(content().string(containsString("Show all 4 events")))
                    .andExpect(content().string(containsString("Show less")))
                    .andReturn()
                    .response.contentAsString

            assertTrue(content.contains("Name: Version 3 → Version 4"))
            assertTrue(content.indexOf("Name: Version 3 → Version 4") < content.indexOf("Show all 4 events"))
            assertTrue(content.indexOf("Show all 4 events") < content.indexOf("Name: Version 2 → Version 3"))
            assertTrue(content.indexOf("Show all 4 events") < content.indexOf("Initial: due"))
        }
    }

    @Nested
    inner class RotateChore {
        @Test
        fun `rotates the assignee and returns the updated fragment`() {
            repository.save(createChore(name = "Rotate me", assigneeId = "david"))
            val id = repository.findByName(ChoreName.of("Rotate me"))!!.id

            mockMvc
                .perform(post("/chores/{id}/rotate", id))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Rotate me")))
                .andExpect(content().string(containsString(">Partner<")))
                .andExpect(content().string(not(containsString(">David<"))))
        }

        @Test
        fun `returns an error toast when the chore is missing`() {
            mockMvc
                .perform(post("/chores/{id}/rotate", "00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isOk)
                .andExpect(header().string("HX-Trigger", containsString("Chore not found")))
        }
    }

    @Nested
    inner class CompleteChore {
        @Test
        fun `completes chore and returns fragment`() {
            val chore = repository.allChores.first()
            mockMvc
                .perform(post("/chores/{id}/complete", chore.id))
                .andExpect(status().isOk)
                .andExpect(content().string(not(containsString("Placeholder chore"))))
        }

        @Test
        fun `returns fragment without html wrapping after complete`() {
            val chore = repository.allChores.first()
            mockMvc
                .perform(post("/chores/{id}/complete", chore.id))
                .andExpect(content().string(not(containsString("<html"))))
        }
    }

    @Nested
    inner class DeleteChore {
        @Test
        fun `deletes chore and returns fragment`() {
            val chore = repository.allChores.first()
            mockMvc
                .perform(delete("/chores/{id}", chore.id))
                .andExpect(status().isOk)
                .andExpect(content().string(not(containsString("Placeholder chore"))))
        }

        @Test
        fun `returns fragment without html wrapping after delete`() {
            val chore = repository.allChores.first()
            mockMvc
                .perform(delete("/chores/{id}", chore.id))
                .andExpect(content().string(not(containsString("<html"))))
        }
    }

    @Nested
    inner class SelectedMemberSession {
        @Test
        fun `nav switcher shows the selected member from the cookie`() {
            mockMvc
                .perform(get("/").cookie(Cookie("domus.selected-user", "partner")))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("id=\"member-switcher\"")))
                .andExpect(content().string(containsString("value=\"partner\"")))
                .andExpect(content().string(containsString("selected=\"selected\">🌷 Partner</option>")))
                .andExpect(content().string(not(containsString("id=\"member-prompt\""))))
                .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=partner")))
        }

        @Test
        fun `nav switcher shows not selected without a cookie`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("id=\"member-switcher\"")))
                .andExpect(content().string(containsString("selected=\"selected\">Not selected</option>")))
        }

        @Test
        fun `first visit prompt is shown without a cookie`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("id=\"member-prompt\"")))
                .andExpect(content().string(containsString("Who are you?")))
                .andExpect(content().string(containsString("Skip for now")))
                .andExpect(content().string(containsString("🙂 David")))
                .andExpect(content().string(containsString("🌷 Partner")))
        }

        @Test
        fun `first visit prompt is hidden after it was dismissed`() {
            mockMvc
                .perform(get("/").cookie(Cookie("domus.selected-user", "none")))
                .andExpect(status().isOk)
                .andExpect(content().string(not(containsString("id=\"member-prompt\""))))
                .andExpect(content().string(containsString("selected=\"selected\">Not selected</option>")))
        }

        @Test
        fun `first visit prompt is hidden when a member is selected`() {
            mockMvc
                .perform(get("/").cookie(Cookie("domus.selected-user", "david")))
                .andExpect(status().isOk)
                .andExpect(content().string(not(containsString("id=\"member-prompt\""))))
        }

        @Test
        fun `add form preselects the selected member as assignee`() {
            mockMvc
                .perform(get("/").cookie(Cookie("domus.selected-user", "david")))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("selected=\"selected\">🙂 David</option>")))
                .andExpect(content().string(containsString("value=\"\">Unassigned</option>")))
        }

        @Test
        fun `add form defaults to unassigned without a selected member`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("selected=\"selected\">Unassigned</option>")))
                .andExpect(content().string(not(containsString("selected=\"selected\">🙂 David</option>"))))
        }

        @Test
        fun `assignee filter carries the selected member and combined chip`() {
            mockMvc
                .perform(get("/").cookie(Cookie("domus.selected-user", "david")))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("data-selected-member=\"david\"")))
                .andExpect(content().string(containsString("data-default-assignee-filter=\"MINE_AND_UNASSIGNED\"")))
                .andExpect(content().string(containsString("data-filter-assignee=\"MINE_AND_UNASSIGNED\"")))
                .andExpect(content().string(containsString("🙂 For me")))
        }

        @Test
        fun `assignee filter falls back to everyone without a selected member`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(not(containsString("data-selected-member="))))
                .andExpect(content().string(containsString("data-default-assignee-filter=\"ALL\"")))
                .andExpect(content().string(not(containsString("data-filter-assignee=\"MINE_AND_UNASSIGNED\""))))
        }

        @Test
        fun `chore list fragment carries the default filter data for swaps`() {
            mockMvc
                .perform(get("/chores").cookie(Cookie("domus.selected-user", "partner")))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("data-selected-member=\"partner\"")))
                .andExpect(content().string(containsString("data-default-assignee-filter=\"MINE_AND_UNASSIGNED\"")))
        }
    }

    @Nested
    inner class ActorAttribution {
        @Test
        fun `creating a chore records the selected member as actor`() {
            mockMvc
                .perform(
                    post("/chores")
                        .cookie(Cookie("domus.selected-user", "partner"))
                        .param("name", "Web actor create")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", "NONE"),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.single().actorId == "partner")
        }

        @Test
        fun `creating a chore records no actor without a selected member`() {
            mockMvc
                .perform(
                    post("/chores")
                        .param("name", "Web actor anon")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", "NONE"),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.single().actorId == null)
        }

        @Test
        fun `editing a chore records the selected member as actor`() {
            repository.save(createChore(name = "Web actor edit", assigneeId = "david"))

            mockMvc
                .perform(
                    put("/chores/{id}", repository.findByName(ChoreName.of("Web actor edit"))!!.id)
                        .cookie(Cookie("domus.selected-user", "partner"))
                        .param("name", "Web actor edit")
                        .param("dueDate", "2026-06-22")
                        .param("scheduleType", "one_time")
                        .param("area", "NONE")
                        .param("assigneeId", "david"),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.last().type == HistoryEventType.UPDATED)
            assertTrue(historyRepository.allEvents.last().actorId == "partner")
        }

        @Test
        fun `rotating a chore records the selected member as actor`() {
            repository.save(createChore(name = "Web actor rotate", assigneeId = "david"))

            mockMvc
                .perform(
                    post("/chores/{id}/rotate", repository.findByName(ChoreName.of("Web actor rotate"))!!.id)
                        .cookie(Cookie("domus.selected-user", "partner")),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.last().type == HistoryEventType.UPDATED)
            assertTrue(historyRepository.allEvents.last().actorId == "partner")
        }

        @Test
        fun `completing a chore records the selected member as actor`() {
            repository.save(createChore(name = "Web actor complete"))

            mockMvc
                .perform(
                    post("/chores/{id}/complete", repository.findByName(ChoreName.of("Web actor complete"))!!.id)
                        .cookie(Cookie("domus.selected-user", "partner")),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.last().type == HistoryEventType.COMPLETED)
            assertTrue(historyRepository.allEvents.last().actorId == "partner")
        }

        @Test
        fun `deleting a chore records the selected member as actor`() {
            repository.save(createChore(name = "Web actor delete"))

            mockMvc
                .perform(
                    delete("/chores/{id}", repository.findByName(ChoreName.of("Web actor delete"))!!.id)
                        .cookie(Cookie("domus.selected-user", "partner")),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.last().type == HistoryEventType.DELETED)
            assertTrue(historyRepository.allEvents.last().actorId == "partner")
        }

        @Test
        fun `history detail shows the actor`() {
            mockMvc
                .perform(
                    post("/chores")
                        .cookie(Cookie("domus.selected-user", "david"))
                        .param("name", "Web actor history")
                        .param("dueDate", "2026-06-20")
                        .param("scheduleType", "one_time")
                        .param("area", "NONE"),
                ).andExpect(status().isOk)
            val chore = repository.findByName(ChoreName.of("Web actor history"))!!

            mockMvc
                .perform(get("/chores/{id}/detail", chore.id))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("by David")))
        }
    }

    @Nested
    inner class CompleteChorePopup {
        @Test
        fun `dashboard page includes the completion modal`() {
            mockMvc
                .perform(get("/"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("id=\"complete-chore-modal\"")))
                .andExpect(content().string(containsString("id=\"complete-modal-content\"")))
                .andExpect(content().string(containsString("closeCompleteModal")))
        }

        @Test
        fun `completion form defaults completed by to the selected member`() {
            repository.save(createChore(name = "Popup chore"))
            val id = repository.findByName(ChoreName.of("Popup chore"))!!.id

            mockMvc
                .perform(get("/chores/{id}/complete", id).cookie(Cookie("domus.selected-user", "david")))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("name=\"actorId\"")))
                .andExpect(content().string(containsString("Completed by")))
                .andExpect(content().string(containsString("selected=\"selected\">🙂 David</option>")))
                .andExpect(content().string(containsString("hx-post=\"/chores/$id/complete\"")))
                .andExpect(content().string(containsString("Popup chore")))
                .andExpect(content().string(containsString("as done?")))
        }

        @Test
        fun `completion form defaults to unknown without a selected member`() {
            repository.save(createChore(name = "Popup unselected"))
            val id = repository.findByName(ChoreName.of("Popup unselected"))!!.id

            mockMvc
                .perform(get("/chores/{id}/complete", id))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("selected=\"selected\">Unknown</option>")))
                .andExpect(content().string(not(containsString("selected=\"selected\">🙂 David</option>"))))
        }

        @Test
        fun `completion form shows not found for a missing chore`() {
            mockMvc
                .perform(get("/chores/{id}/complete", "00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isOk)
                .andExpect(content().string(containsString("Chore not found")))
        }

        @Test
        fun `completed by override records the chosen member`() {
            repository.save(createChore(name = "Popup override"))
            val id = repository.findByName(ChoreName.of("Popup override"))!!.id

            mockMvc
                .perform(
                    post("/chores/{id}/complete", id)
                        .cookie(Cookie("domus.selected-user", "david"))
                        .param("actorId", "partner"),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.last().actorId == "partner")
        }

        @Test
        fun `blank completed by records no actor`() {
            repository.save(createChore(name = "Popup blank"))
            val id = repository.findByName(ChoreName.of("Popup blank"))!!.id

            mockMvc
                .perform(
                    post("/chores/{id}/complete", id)
                        .cookie(Cookie("domus.selected-user", "david"))
                        .param("actorId", ""),
                ).andExpect(status().isOk)

            assertTrue(historyRepository.allEvents.last().actorId == null)
        }

        @Test
        fun `unknown completed by shows a toast and records nothing`() {
            repository.save(createChore(name = "Popup ghost"))
            val id = repository.findByName(ChoreName.of("Popup ghost"))!!.id

            mockMvc
                .perform(
                    post("/chores/{id}/complete", id)
                        .cookie(Cookie("domus.selected-user", "david"))
                        .param("actorId", "ghost"),
                ).andExpect(status().isOk)
                .andExpect(header().string("HX-Trigger", containsString("Unknown member")))

            assertTrue(historyRepository.allEvents.isEmpty())
            assertTrue(repository.findById(id) != null)
        }
    }
}
