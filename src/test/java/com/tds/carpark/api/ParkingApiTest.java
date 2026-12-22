package com.tds.carpark.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "carpark.capacity=2")
@AutoConfigureMockMvc
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
class ParkingApiTest {

    private static final Instant TIME_IN = Instant.parse("2026-01-01T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MutableClock clock;

    @Test
    void reportsAllSpacesAvailableWhenEmpty() throws Exception {
        mockMvc.perform(get("/parking"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.availableSpaces").value(2))
            .andExpect(jsonPath("$.occupiedSpaces").value(0));
    }

    @Test
    void parksAVehicleInTheFirstAvailableSpace() throws Exception {
        park("ab12 cde", 1)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.vehicleReg").value("AB12CDE"))
            .andExpect(jsonPath("$.spaceNumber").value(1))
            .andExpect(jsonPath("$.timeIn").value("2026-01-01T10:00:00Z"));

        mockMvc.perform(get("/parking"))
            .andExpect(jsonPath("$.availableSpaces").value(1))
            .andExpect(jsonPath("$.occupiedSpaces").value(1));
    }

    @Test
    void billsAVehicleAndFreesItsSpace() throws Exception {
        park("AB12CDE", 2);
        clock.setTo(TIME_IN.plusSeconds(600));

        bill("AB12CDE")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.billId").value(not(emptyOrNullString())))
            .andExpect(jsonPath("$.vehicleReg").value("AB12CDE"))
            .andExpect(jsonPath("$.vehicleCharge").value(4.0))
            .andExpect(jsonPath("$.timeIn").value("2026-01-01T10:00:00Z"))
            .andExpect(jsonPath("$.timeOut").value("2026-01-01T10:10:00Z"));

        mockMvc.perform(get("/parking"))
            .andExpect(jsonPath("$.availableSpaces").value(2))
            .andExpect(jsonPath("$.occupiedSpaces").value(0));
    }

    @Test
    void rejectsAnUnknownVehicleType() throws Exception {
        park("AB12CDE", 4)
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value(containsString("vehicleType")));
    }

    @Test
    void rejectsABlankRegistrationAndMissingVehicleType() throws Exception {
        postJson("/parking", "{\"vehicleReg\": \" \"}")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value(containsString("vehicleReg")))
            .andExpect(jsonPath("$.detail").value(containsString("vehicleType")));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        postJson("/parking", "{not json")
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsAVehicleThatIsAlreadyParked() throws Exception {
        park("AB12CDE", 1);

        park("ab12cde", 3)
            .andExpect(status().isConflict());
    }

    @Test
    void rejectsParkingWhenTheCarParkIsFull() throws Exception {
        park("AA11AAA", 1);
        park("BB22BBB", 1);

        park("CC33CCC", 1)
            .andExpect(status().isConflict());
    }

    @Test
    void rejectsBillingAVehicleThatIsNotParked() throws Exception {
        bill("ZZ99ZZZ")
            .andExpect(status().isNotFound());
    }

    private ResultActions park(final String vehicleReg, final int vehicleType) throws Exception {
        final var body = "{\"vehicleReg\": \"%s\", \"vehicleType\": %d}".formatted(vehicleReg, vehicleType);
        return postJson("/parking", body);
    }

    private ResultActions bill(final String vehicleReg) throws Exception {
        final var body = "{\"vehicleReg\": \"%s\"}".formatted(vehicleReg);
        return postJson("/parking/bill", body);
    }

    private ResultActions postJson(final String path, final String body) throws Exception {
        final var request = post(path)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body);
        return mockMvc.perform(request);
    }

    @TestConfiguration
    static class ClockConfiguration {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock(TIME_IN);
        }
    }
}
