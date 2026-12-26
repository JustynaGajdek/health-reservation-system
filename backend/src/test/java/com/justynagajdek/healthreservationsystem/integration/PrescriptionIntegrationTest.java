package com.justynagajdek.healthreservationsystem.integration;

import com.justynagajdek.healthreservationsystem.dto.PrescriptionDto;
import com.justynagajdek.healthreservationsystem.integration.util.BaseIntegrationTest;
import com.justynagajdek.healthreservationsystem.service.PrescriptionService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class PrescriptionIntegrationTest extends BaseIntegrationTest {

    @Autowired private PrescriptionService prescriptions;
    @Autowired private EntityManager entityManager;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void savesAndReloadsStructuredPrescriptionsAlongsideLegacyRows() {
        // Appointment 2001 and the free-text prescriptions come from Liquibase.
        PrescriptionDto request = new PrescriptionDto();
        request.setAppointmentId(2001L);
        request.setMedicineName("Test medication");
        request.setDosage("Test dosage");
        request.setInstructions("Test instructions");

        PrescriptionDto saved = prescriptions.createPrescription(request);
        entityManager.flush();
        entityManager.clear();

        assertThat(prescriptions.getPrescriptionsForAppointment(2001L))
                .singleElement().satisfies(row -> {
                    assertThat(row.getId()).isEqualTo(saved.getId());
                    assertThat(row.getMedicineName()).isEqualTo(request.getMedicineName());
                    assertThat(row.getDosage()).isEqualTo(request.getDosage());
                    assertThat(row.getInstructions()).isEqualTo(request.getInstructions());
                    assertThat(row.getIssuedAt()).isNotNull();
                });
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM prescriptions
                WHERE appointment_id IS NULL AND prescription_details IS NOT NULL
                  AND medicine_name IS NULL AND dosage IS NULL
                """, Integer.class)).isEqualTo(2);
    }
}
