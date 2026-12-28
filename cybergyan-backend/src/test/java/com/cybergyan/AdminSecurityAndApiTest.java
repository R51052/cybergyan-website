package com.cybergyan;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cybergyan.config.SecurityConfig;
import com.cybergyan.controller.AdminController;
import com.cybergyan.controller.ContactController;
import com.cybergyan.controller.EventController;
import com.cybergyan.controller.MembershipController;
import com.cybergyan.model.Contact;
import com.cybergyan.model.Event;
import com.cybergyan.service.AdminService;
import com.cybergyan.service.ContactService;
import com.cybergyan.service.EventService;
import com.cybergyan.service.MembershipService;
import com.cybergyan.service.PosterStorageService;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = {
    AdminController.class,
    ContactController.class,
    MembershipController.class,
    EventController.class
})
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "admin.username=admin",
    "admin.password=TestPass#2026!",
    "app.cors.allowed-origins=http://localhost:5500,http://127.0.0.1:5500"
})
class AdminSecurityAndApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private ContactService contactService;

    @MockitoBean
    private MembershipService membershipService;

    @MockitoBean
    private EventService eventService;

    @MockitoBean
    private PosterStorageService posterStorageService;

    private record CsrfSession(MockHttpSession session, String token) {}

    private CsrfSession fetchCsrf(MockHttpSession existing) throws Exception {
        var req = get("/api/admin/csrf");
        if (existing != null) {
            req.session(existing);
        }
        MvcResult result = mockMvc.perform(req)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        return new CsrfSession(session, json.get("token").asText());
    }

    private CsrfSession loginAsAdmin() throws Exception {
        CsrfSession initial = fetchCsrf(null);
        String oldSessionId = initial.session().getId();
        MvcResult loginResult = mockMvc.perform(post("/api/admin/login")
                .session(initial.session())
                .header("X-CSRF-TOKEN", initial.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"admin","password":"TestPass#2026!"}
                    """))
            .andExpect(status().isOk())
            .andReturn();

        MockHttpSession authSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(authSession);
        assertNotEquals(oldSessionId, authSession.getId());
        return fetchCsrf(authSession);
    }

    @Test
    void unauthenticatedRequestsToAdminAndPersonalReadEndpointsReturn401() throws Exception {
        mockMvc.perform(get("/api/admin/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/contacts")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/contacts/1")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/events")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/events/1")).andExpect(status().isUnauthorized());
        // Legacy personal-data GET endpoints must remain protected
        mockMvc.perform(get("/api/contact")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/contact/1")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/membership")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/membership/1")).andExpect(status().isUnauthorized());
    }



@Test
void publicContactFormPostWorksWithoutAuthOrCsrf() throws Exception {

    Contact savedContact = new Contact();
    savedContact.setName("Asha Rao");
    savedContact.setEmail("asha.rao@example.com");
    savedContact.setSubject("Workshop Inquiry Request");
    savedContact.setMessage(
        "I would like to know about the next CyberGyan workshop."
    );
    savedContact.setId(1L);

    when(contactService.saveContact(any(Contact.class)))
        .thenReturn(savedContact);

    mockMvc.perform(post("/api/contact")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "name": "Asha Rao",
                  "email": "asha.rao@example.com",
                  "subject": "Workshop Inquiry Request",
                  "message": "I would like to know about the next CyberGyan workshop."
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.id").value(1))
        .andExpect(jsonPath("$.data.name").value("Asha Rao"));
}

    @Test
    void publicEventsEndpointReturnsOnlyPublishedEvents() throws Exception {
        Event published = new Event(
            "Network Defense Lab",
            "Hands-on packet analysis and firewall hardening workshop.",
            LocalDate.of(2027, 2, 15),
            "Online Meet",
            "https://example.com/poster.jpg",
            "https://example.com/register",
            true
        );
        published.setId(10L);
        when(eventService.getPublishedEvents()).thenReturn(List.of(published));

        mockMvc.perform(get("/api/events"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(10))
            .andExpect(jsonPath("$[0].published").value(true))
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void corsPreflightAllowsConfiguredOriginWithCredentials() throws Exception {
        mockMvc.perform(options("/api/admin/events")
                .header("Origin", "http://localhost:5500")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "Content-Type,X-CSRF-TOKEN"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"))
            .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void loginRequiresCsrfAndRejectsWrongCredentials() throws Exception {
        mockMvc.perform(post("/api/admin/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"admin","password":"wrong"}
                    """))
            .andExpect(status().isForbidden());

        CsrfSession csrf = fetchCsrf(null);
        mockMvc.perform(post("/api/admin/login")
                .session(csrf.session())
                .header("X-CSRF-TOKEN", csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"admin","password":"wrong-password"}
                    """))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error").value("Invalid username or password."));
    }

    @Test
    void fullAdminSessionLifecycleContactsDashboardAndLogout() throws Exception {
        CsrfSession authCsrf = loginAsAdmin();

        mockMvc.perform(get("/api/admin/me").session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authenticated").value(true))
            .andExpect(jsonPath("$.username").value("admin"));


Contact sample = new Contact();

sample.setName("Asha Rao");
sample.setEmail("asha.rao@example.com");
sample.setSubject("Workshop Inquiry Request");
sample.setMessage(
    "I would like to know about the next CyberGyan workshop."
);
sample.setId(4L);


        when(adminService.getDashboardSummary()).thenReturn(Map.of(
            "totalContacts", 1L,
            "contactsToday", 1L,
            "contactsLast7Days", 1L,
            "totalEvents", 2L,
            "publishedEvents", 1L,
            "draftEvents", 1L,
            "recentSubmissions", List.of(sample)
        ));
        when(adminService.getAllContacts()).thenReturn(List.of(sample));
        when(adminService.getContactById(4L)).thenReturn(Optional.of(sample));

        mockMvc.perform(get("/api/admin/dashboard").session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalContacts").value(1))
            .andExpect(jsonPath("$.totalEvents").value(2))
            .andExpect(jsonPath("$.publishedEvents").value(1));

        mockMvc.perform(get("/api/admin/contacts").session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(4));

        mockMvc.perform(get("/api/admin/contacts/4").session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Asha Rao"));

        mockMvc.perform(post("/api/admin/logout")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Logged out successfully."));

        assertTrue(authCsrf.session().isInvalid());
        mockMvc.perform(get("/api/admin/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminEventCrudPublishToggleValidationAndCsrfWorkEndToEnd() throws Exception {
        CsrfSession authCsrf = loginAsAdmin();

        // Missing CSRF token on event create -> 403
        mockMvc.perform(post("/api/admin/events")
                .session(authCsrf.session())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"Bad Request","description":"Missing CSRF header test.","eventDate":"2027-03-01","published":false}
                    """))
            .andExpect(status().isForbidden());

        // Unsafe URL scheme rejected -> 400
        mockMvc.perform(post("/api/admin/events")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Unsafe URL Event",
                      "description": "Testing rejection of javascript URL schemes.",
                      "eventDate": "2027-03-01",
                      "registrationUrl": "javascript:alert(1)",
                      "published": false
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.details.registrationUrl").exists());

        Event draft = new Event(
            "Web Security Bootcamp",
            "Learn OWASP Top 10 vulnerabilities and practical defenses.",
            LocalDate.of(2027, 3, 10),
            "Seminar Hall",
            "images/events/domain-network.webp",
            "https://example.com/bootcamp",
            false
        );
        draft.setId(7L);

        Event published = new Event(
            "Web Security Bootcamp",
            "Updated description with hands-on SQLi and XSS labs.",
            LocalDate.of(2027, 3, 12),
            "Online Meet",
            "images/events/domain-network.webp",
            "https://example.com/bootcamp",
            true
        );
        published.setId(7L);

        when(eventService.createEvent(any(Event.class))).thenReturn(draft);
        when(eventService.getAllEvents()).thenReturn(List.of(draft));
        when(eventService.getEventById(7L)).thenReturn(Optional.of(draft));
        when(eventService.updateEvent(eq(7L), any(Event.class))).thenReturn(Optional.of(published));
        when(eventService.setPublishedStatus(eq(7L), eq(false))).thenReturn(Optional.of(draft));
        when(eventService.deleteEvent(7L)).thenReturn(true);
        when(eventService.deleteEvent(999L)).thenReturn(false);

        // Create draft
        mockMvc.perform(post("/api/admin/events")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Web Security Bootcamp",
                      "description": "Learn OWASP Top 10 vulnerabilities and practical defenses.",
                      "eventDate": "2027-03-10",
                      "location": "Seminar Hall",
                      "posterUrl": "images/events/domain-network.webp",
                      "registrationUrl": "https://example.com/bootcamp",
                      "published": false
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.id").value(7))
            .andExpect(jsonPath("$.data.published").value(false));

        // List all + get one
        mockMvc.perform(get("/api/admin/events").session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(7));

        mockMvc.perform(get("/api/admin/events/7").session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Web Security Bootcamp"));

        // Update + publish
        mockMvc.perform(put("/api/admin/events/7")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Web Security Bootcamp",
                      "description": "Updated description with hands-on SQLi and XSS labs.",
                      "eventDate": "2027-03-12",
                      "location": "Online Meet",
                      "posterUrl": "images/events/domain-network.webp",
                      "registrationUrl": "https://example.com/bootcamp",
                      "published": true
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.published").value(true));

        // Unpublish toggle
        mockMvc.perform(patch("/api/admin/events/7/publish")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"published": false}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.published").value(false));

        // Delete existing & missing
        mockMvc.perform(delete("/api/admin/events/7")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token()))
            .andExpect(status().isOk());

        mockMvc.perform(delete("/api/admin/events/999")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token()))
            .andExpect(status().isNotFound());
    }

    @Test
    void multipartPosterUploadReplacementInvalidFileAndDraftPrivacy() throws Exception {
        byte[] pngHeader = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
        String pubFile = "11111111-1111-1111-1111-111111111111.png";
        String draftFile = "22222222-2222-2222-2222-222222222222.png";
        String pubPath = "/uploads/events/" + pubFile;
        String draftPath = "/uploads/events/" + draftFile;

        when(posterStorageService.isValidStoredFilename(pubFile)).thenReturn(true);
        when(posterStorageService.isValidStoredFilename(draftFile)).thenReturn(true);
        when(posterStorageService.isValidStoredFilename("bad.txt")).thenReturn(false);
        when(posterStorageService.getContentTypeForFilename(pubFile)).thenReturn("image/png");
        when(posterStorageService.getContentTypeForFilename(draftFile)).thenReturn("image/png");
        when(posterStorageService.loadPoster(pubFile)).thenReturn(new ByteArrayResource(pngHeader));
        when(posterStorageService.loadPoster(draftFile)).thenReturn(new ByteArrayResource(pngHeader));
        when(eventService.isPosterPublished(pubPath)).thenReturn(true);
        when(eventService.isPosterPublished(draftPath)).thenReturn(false);

        // Public published poster served read-only with nosniff
        mockMvc.perform(get("/uploads/events/" + pubFile))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Content-Type", "image/png"));

        // Draft poster hidden from unauthenticated users
        mockMvc.perform(get("/uploads/events/" + draftFile))
            .andExpect(status().isNotFound());

        // Invalid filename rejected
        mockMvc.perform(get("/uploads/events/bad.txt"))
            .andExpect(status().isNotFound());

        // Unauthenticated multipart upload rejected (403 without CSRF, 401 with CSRF)
        MockMultipartFile poster = new MockMultipartFile("poster", "poster.png", "image/png", pngHeader);
        CsrfSession anonCsrf = fetchCsrf(null);
        mockMvc.perform(multipart("/api/admin/events")
                .file(poster)
                .session(anonCsrf.session())
                .header("X-CSRF-TOKEN", anonCsrf.token())
                .param("title", "Unauth Event")
                .param("description", "Should be rejected because caller is not logged in.")
                .param("eventDate", "2027-04-01")
                .param("published", "false"))
            .andExpect(status().isUnauthorized());

        // Authenticated admin can view draft poster and upload/replace posters via multipart
        CsrfSession authCsrf = loginAsAdmin();
        mockMvc.perform(get("/uploads/events/" + draftFile).session(authCsrf.session()))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "image/png"));

        Event created = new Event("CTF Night", "Evening jeopardy-style CTF challenge.", LocalDate.of(2027, 4, 15), "Lab 2", pubPath, null, true);
        created.setId(21L);
        when(eventService.createEventWithPoster(any(Event.class), any())).thenReturn(created);

        mockMvc.perform(multipart("/api/admin/events")
                .file(poster)
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .param("title", "CTF Night")
                .param("description", "Evening jeopardy-style CTF challenge.")
                .param("eventDate", "2027-04-15")
                .param("location", "Lab 2")
                .param("published", "true"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.posterUrl").value(pubPath));

        Event replaced = new Event("CTF Night Updated", "Evening jeopardy-style CTF challenge.", LocalDate.of(2027, 4, 16), "Lab 2", draftPath, null, true);
        replaced.setId(21L);
        when(eventService.updateEventWithPoster(eq(21L), any(Event.class), any(), eq(false)))
            .thenReturn(Optional.of(replaced));

        mockMvc.perform(multipart("/api/admin/events/21")
                .file(poster)
                .with(req -> { req.setMethod("PUT"); return req; })
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .param("title", "CTF Night Updated")
                .param("description", "Evening jeopardy-style CTF challenge.")
                .param("eventDate", "2027-04-16")
                .param("location", "Lab 2")
                .param("published", "true")
                .param("removePoster", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.posterUrl").value(draftPath));

        // Invalid image content error returns 400 JSON
        when(eventService.createEventWithPoster(any(Event.class), any()))
            .thenThrow(new IllegalArgumentException("Invalid image file. Only genuine JPG, JPEG, PNG, and WebP images are allowed."));
        MockMultipartFile spoofed = new MockMultipartFile("poster", "fake.jpg", "image/jpeg", "not-an-image".getBytes());

        mockMvc.perform(multipart("/api/admin/events")
                .file(spoofed)
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .param("title", "Spoofed Event")
                .param("description", "Testing spoofed upload rejection.")
                .param("eventDate", "2027-04-20")
                .param("published", "false"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Invalid image file. Only genuine JPG, JPEG, PNG, and WebP images are allowed."));
    }

    @Test
    void featuredConferenceAndArchiveEndpointsWorkEndToEnd() throws Exception {
        // When no featured event exists -> 204 No Content publicly
        when(eventService.getFeaturedEvent()).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/events/featured"))
            .andExpect(status().isNoContent());

        // Auth required on featured & archive admin mutations
        mockMvc.perform(patch("/api/admin/events/1/featured")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"featured\":true}"))
            .andExpect(status().isForbidden());

        CsrfSession authCsrf = loginAsAdmin();

        // Trying to feature a draft/archived event returns 400
        when(eventService.setFeaturedStatus(12L, true))
            .thenThrow(new IllegalArgumentException("Only a published, non-archived event can be set as featured."));
        mockMvc.perform(patch("/api/admin/events/12/featured")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"featured\":true}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Only a published, non-archived event can be set as featured."));

        // Set published event as featured -> 200 and visible via public GET /api/events/featured
        Event featuredEvent = new Event(
            "CyberGyan Summit 2027",
            "Annual community cybersecurity summit with live CTFs and talks.",
            LocalDate.of(2027, 9, 13),
            "Main Auditorium",
            "/uploads/events/33333333-3333-3333-3333-333333333333.png",
            "https://forms.gle/example",
            true
        );
        featuredEvent.setId(30L);
        featuredEvent.setEventTime("10:00 AM – 4:00 PM IST");
        featuredEvent.setAgendaUrl("images/events/conference-agenda.jpg");
        featuredEvent.setBrochureUrl("images/events/cyber-brochure.jpg");
        featuredEvent.setRegistrationStatus(com.cybergyan.model.RegistrationStatus.OPEN);
        featuredEvent.setFeatured(true);

        when(eventService.setFeaturedStatus(30L, true)).thenReturn(Optional.of(featuredEvent));
        when(eventService.getFeaturedEvent()).thenReturn(Optional.of(featuredEvent));

        mockMvc.perform(patch("/api/admin/events/30/featured")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"featured\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.featured").value(true));

        mockMvc.perform(get("/api/events/featured"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(30))
            .andExpect(jsonPath("$.eventTime").value("10:00 AM – 4:00 PM IST"))
            .andExpect(jsonPath("$.registrationStatus").value("OPEN"))
            .andExpect(jsonPath("$.agendaUrl").value("images/events/conference-agenda.jpg"))
            .andExpect(jsonPath("$.brochureUrl").value("images/events/cyber-brochure.jpg"));

        // Archive event -> 200 and clears published & featured
        Event archivedEvent = new Event(
            "CyberGyan Summit 2027",
            "Annual community cybersecurity summit with live CTFs and talks.",
            LocalDate.of(2027, 9, 13),
            "Main Auditorium",
            null,
            null,
            false
        );
        archivedEvent.setId(30L);
        archivedEvent.setArchived(true);
        archivedEvent.setFeatured(false);
        when(eventService.setArchivedStatus(30L, true)).thenReturn(Optional.of(archivedEvent));

        mockMvc.perform(patch("/api/admin/events/30/archive")
                .session(authCsrf.session())
                .header("X-CSRF-TOKEN", authCsrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"archived\":true}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.archived").value(true))
            .andExpect(jsonPath("$.data.published").value(false))
            .andExpect(jsonPath("$.data.featured").value(false));
    }
}
