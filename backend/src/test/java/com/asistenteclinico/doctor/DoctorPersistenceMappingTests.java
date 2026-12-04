package com.asistenteclinico.doctor;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DoctorPersistenceMappingTests {

    @Test
    void mapsDoctorAndSchedulesToExistingSchema() throws Exception {
        Class<?> doctor = Class.forName("com.asistenteclinico.doctor.model.Doctor");
        Class<?> schedule = Class.forName("com.asistenteclinico.doctor.model.DoctorSchedule");

        assertNotNull(doctor.getAnnotation(Entity.class));
        assertEquals("doctors", doctor.getAnnotation(Table.class).name());
        assertIdentity(doctor);
        assertNotNull(doctor.getDeclaredField("schedules").getAnnotation(OneToMany.class));

        assertNotNull(schedule.getAnnotation(Entity.class));
        assertEquals("doctor_schedules", schedule.getAnnotation(Table.class).name());
        assertIdentity(schedule);
        assertEquals(FetchType.LAZY, schedule.getDeclaredField("doctor").getAnnotation(ManyToOne.class).fetch());
        assertEquals("doctor_id", schedule.getDeclaredField("doctor").getAnnotation(JoinColumn.class).name());
        assertEquals("day_of_week", schedule.getDeclaredField("dayOfWeek").getAnnotation(jakarta.persistence.Column.class).name());
        assertEquals("start_time", schedule.getDeclaredField("startTime").getAnnotation(jakarta.persistence.Column.class).name());
        assertEquals("end_time", schedule.getDeclaredField("endTime").getAnnotation(jakarta.persistence.Column.class).name());
    }

    private static void assertIdentity(Class<?> type) throws Exception {
        Field id = type.getDeclaredField("id");
        assertNotNull(id.getAnnotation(Id.class));
        assertEquals(GenerationType.IDENTITY, id.getAnnotation(GeneratedValue.class).strategy());
    }
}
