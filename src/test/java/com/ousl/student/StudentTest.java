package com.ousl.student;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class StudentTest {
    @Test
    void storesName() {
        Student student = new Student();
        student.setName("Kasun");
        assertEquals("Kasun", student.getName());
    }
}
