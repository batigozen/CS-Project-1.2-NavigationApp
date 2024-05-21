package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {
    private Transfer transfer;

    @BeforeEach
    public void setUp() {
        transfer = new Transfer("fromStop1", "toStop1", 1, 2, 101, 102, 1);
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals("fromStop1", transfer.getFromStopId());
        assertEquals("toStop1", transfer.getToStopId());
        assertEquals(1, transfer.getFromRouteId());
        assertEquals(2, transfer.getToRouteId());
        assertEquals(101, transfer.getFromTripId());
        assertEquals(102, transfer.getToTripId());
        assertEquals(1, transfer.getTransferType());
    }

    @Test
    public void testGettersAndSetters() {
        transfer.setFromStopId("fromStop2");
        assertEquals("fromStop2", transfer.getFromStopId());

        transfer.setToStopId("toStop2");
        assertEquals("toStop2", transfer.getToStopId());

        transfer.setFromRouteId(3);
        assertEquals(3, transfer.getFromRouteId());

        transfer.setToRouteId(4);
        assertEquals(4, transfer.getToRouteId());

        transfer.setFromTripId(103);
        assertEquals(103, transfer.getFromTripId());

        transfer.setToTripId(104);
        assertEquals(104, transfer.getToTripId());

        transfer.setTransferType(2);
        assertEquals(2, transfer.getTransferType());
    }

    @Test
    public void testToString() {
        String expected = "Transfer{fromStopId=fromStop1, toStopId=toStop1, fromRouteId=1, toRouteId=2, fromTripId=101, toTripId=102, transferType=1}";
        assertEquals(expected, transfer.toString());
    }

    @Test
    public void testNullFields() {
        transfer.setFromStopId(null);
        assertNull(transfer.getFromStopId());

        transfer.setToStopId(null);
        assertNull(transfer.getToStopId());
    }
}
