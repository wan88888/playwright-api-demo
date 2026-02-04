package com.api.demo.tests;

import com.api.demo.models.Booking;
import com.api.demo.models.BookingDates;
import com.api.framework.base.BaseApiTest;
import com.api.framework.config.ApiConfig;
import com.api.framework.utils.AssertionUtils;
import com.api.framework.utils.JsonUtils;
import com.microsoft.playwright.APIResponse;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * API tests for Booking endpoints.
 * Demonstrates CRUD operations with proper JUnit 5 structure.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Booking API Tests")
public class BookingApiTest extends BaseApiTest {

    private static int createdBookingId;

    // ==================== Test Data Factory ====================

    private Booking createBooking(String firstname, String lastname, int price, boolean depositPaid,
                                  String checkin, String checkout, String additionalNeeds) {
        return Booking.builder()
                .firstname(firstname)
                .lastname(lastname)
                .totalprice(price)
                .depositpaid(depositPaid)
                .bookingdates(BookingDates.builder()
                        .checkin(checkin)
                        .checkout(checkout)
                        .build())
                .additionalneeds(additionalNeeds)
                .build();
    }

    private Booking createDefaultBooking() {
        return createBooking("Kiran", "Kumar", 123, true, "2025-01-01", "2025-01-23", "Breakfast");
    }

    private Booking createUpdatedBooking() {
        return createBooking("Mayur", "Kiran", 234, false, "2025-12-23", "2025-12-31", "Dinner");
    }

    private void requireCreatedBooking() {
        Assumptions.assumeTrue(createdBookingId > 0, "Requires a created booking");
    }

    // ==================== Authentication Tests ====================

    @Test
    @Order(1)
    @DisplayName("Should authenticate and receive a token")
    void testAuthentication() {
        String token = authenticate();

        assertNotNull(token, "Auth token should not be null");
        assertFalse(token.isEmpty(), "Auth token should not be empty");
        log.info("Received auth token: {}", token);
    }

    // ==================== GET Tests ====================

    @Test
    @Order(2)
    @DisplayName("Should get all booking IDs")
    void testGetAllBookingIds() {
        APIResponse response = get(ApiConfig.BOOKING_ENDPOINT);

        AssertionUtils.assertOk(response);
        AssertionUtils.assertBodyNotEmpty(response);

        String body = response.text();
        logResponse("GET All Bookings", response, body);

        assertTrue(body.contains("bookingid"), "Response should contain booking IDs");
    }

    @Test
    @Order(3)
    @DisplayName("Should return 404 for non-existent booking")
    void testGetNonExistentBooking() {
        APIResponse response = get(ApiConfig.bookingEndpoint(999999999));
        AssertionUtils.assertNotFound(response);
    }

    // ==================== POST Tests ====================

    @Test
    @Order(4)
    @DisplayName("Should create a new booking")
    void testCreateBooking() {
        Booking booking = createDefaultBooking();

        APIResponse response = post(ApiConfig.BOOKING_ENDPOINT, booking);
        AssertionUtils.assertOk(response);

        String body = response.text();
        logResponse("POST Create Booking", response, body);

        AssertionUtils.assertHasKey(body, "bookingid");
        createdBookingId = JsonUtils.getInt(body, "bookingid");
        assertTrue(createdBookingId > 0, "Booking ID should be positive");

        AssertionUtils.assertNestedJsonEquals(body, "booking", "firstname", booking.getFirstname());
        AssertionUtils.assertNestedJsonEquals(body, "booking", "lastname", booking.getLastname());

        log.info("Created booking with ID: {}", createdBookingId);
    }

    @Test
    @Order(5)
    @DisplayName("Should retrieve the created booking")
    void testGetCreatedBooking() {
        requireCreatedBooking();

        APIResponse response = get(ApiConfig.bookingEndpoint(createdBookingId));
        AssertionUtils.assertOk(response);

        String body = response.text();
        logResponse("GET Created Booking", response, body);

        AssertionUtils.assertJsonEquals(body, "firstname", "Kiran");
        AssertionUtils.assertJsonEquals(body, "lastname", "Kumar");
    }

    // ==================== PUT Tests ====================

    @Test
    @Order(6)
    @DisplayName("Should update an existing booking")
    void testUpdateBooking() {
        requireCreatedBooking();
        ensureAuthenticated();

        Booking updatedBooking = createUpdatedBooking();

        APIResponse response = put(ApiConfig.bookingEndpoint(createdBookingId), updatedBooking);
        AssertionUtils.assertOk(response);

        String body = response.text();
        logResponse("PUT Update Booking", response, body);

        AssertionUtils.assertJsonEquals(body, "firstname", updatedBooking.getFirstname());
        AssertionUtils.assertJsonEquals(body, "lastname", updatedBooking.getLastname());
        AssertionUtils.assertJsonEquals(body, "totalprice", updatedBooking.getTotalprice());
    }

    @Test
    @Order(7)
    @DisplayName("Should verify booking was updated")
    void testVerifyBookingUpdated() {
        requireCreatedBooking();

        APIResponse response = get(ApiConfig.bookingEndpoint(createdBookingId));
        AssertionUtils.assertOk(response);

        String body = response.text();
        logResponse("GET Verify Updated Booking", response, body);

        AssertionUtils.assertJsonEquals(body, "firstname", "Mayur");
        AssertionUtils.assertJsonEquals(body, "lastname", "Kiran");
    }

    // ==================== DELETE Tests ====================

    @Test
    @Order(8)
    @DisplayName("Should delete an existing booking")
    void testDeleteBooking() {
        requireCreatedBooking();
        ensureAuthenticated();

        APIResponse response = delete(ApiConfig.bookingEndpoint(createdBookingId));

        int status = response.status();
        assertTrue(status == 200 || status == 201 || status == 204,
                "Delete should return success status, got: " + status);

        log.info("Delete status: {} {}", status, response.statusText());
    }

    @Test
    @Order(9)
    @DisplayName("Should verify booking was deleted")
    void testVerifyBookingDeleted() {
        requireCreatedBooking();

        APIResponse response = get(ApiConfig.bookingEndpoint(createdBookingId));
        AssertionUtils.assertNotFound(response);

        log.info("Verified: Booking {} no longer exists", createdBookingId);
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("Should handle empty booking data gracefully")
    void testCreateBookingWithEmptyData() {
        APIResponse response = post(ApiConfig.BOOKING_ENDPOINT, new Booking());

        log.info("Empty booking response status: {}", response.status());
        assertNotNull(response);
    }
}
