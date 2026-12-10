package com.example.voltcheck.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.voltcheck.model.Bill;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/** Runs every CRUD query against the real SQLite database on a phone or emulator. */
@RunWith(AndroidJUnit4.class)
public class BillDaoTest {

    @Test
    public void crud_roundTrip() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        BillDao dao = new BillDao(context);

        // CREATE
        long id = dao.insert(new Bill(Bill.NO_ID, "May", 551, 2, 206.52, 202.39));
        assertTrue(id > 0);

        // READ one
        Bill saved = dao.getById(id);
        assertNotNull(saved);
        assertEquals("May", saved.getMonth());
        assertEquals(551, saved.getUnit());
        assertEquals(202.39, saved.getFinalCost(), 0.001);

        // READ all
        List<Bill> all = dao.getAll();
        boolean found = false;
        for (Bill b : all) {
            found |= b.getId() == id;
        }
        assertTrue(found);

        // UPDATE
        assertTrue(dao.update(new Bill(id, "June", 600, 3, 231.80, 224.85)));
        assertEquals(600, dao.getById(id).getUnit());

        // DELETE
        assertTrue(dao.delete(id));
        assertNull(dao.getById(id));
        assertFalse(dao.delete(id));
    }
}
