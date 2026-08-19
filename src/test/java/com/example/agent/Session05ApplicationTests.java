package com.example.agent;

import com.example.agent.tools.BookingTools;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Session05ApplicationTests {

    @SpringBootTest
    @ActiveProfiles("local")
    static class LocalProfileTest {

        @Autowired
        private BookingTools bookingTools;

        @Test
        void contextLoads() {
            assertNotNull(bookingTools);
        }

        @Test
        void testGetRoomAvailabilityNullParams() {
            String resultNullRoomType = bookingTools.getRoomAvailability(null, "2025-08-01");
            assertTrue(resultNullRoomType.contains("Vui lòng cung cấp loại phòng"));

            String resultNullDate = bookingTools.getRoomAvailability("Deluxe", null);
            assertTrue(resultNullDate.contains("Vui lòng cung cấp ngày"));
        }

        @Test
        void testCalculateTotalPriceNullRoomType() {
            String result = bookingTools.calculateTotalPrice(null, 2, 1);
            assertTrue(result.contains("Vui lòng cung cấp loại phòng"));
        }
    }

    @SpringBootTest
    @ActiveProfiles("cloud")
    static class CloudProfileTest {
        @Test
        void contextLoads() {
        }
    }
}

