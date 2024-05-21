package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AgencyTest {
    private Agency agency;

    @BeforeEach
    public void setUp() {
        agency = new Agency("1", "Test Agency", "http://testagency.com", "GMT", "+1234567890");
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals("1", agency.getAgencyId());
        assertEquals("Test Agency", agency.getAgencyName());
        assertEquals("http://testagency.com", agency.getAgencyUrl());
        assertEquals("GMT", agency.getAgencyTimezone());
        assertEquals("+1234567890", agency.getAgencyPhone());
    }

    @Test
    public void testAgencyId() {
        assertEquals("1", agency.getAgencyId());
        agency.setAgencyId("2");
        assertEquals("2", agency.getAgencyId());
        agency.setAgencyId(null);
        assertNull(agency.getAgencyId());
        agency.setAgencyId("");
        assertEquals("", agency.getAgencyId());
    }

    @Test
    public void testAgencyName() {
        assertEquals("Test Agency", agency.getAgencyName());
        agency.setAgencyName("New Test Agency");
        assertEquals("New Test Agency", agency.getAgencyName());
        agency.setAgencyName(null);
        assertNull(agency.getAgencyName());
        agency.setAgencyName("");
        assertEquals("", agency.getAgencyName());
    }

    @Test
    public void testAgencyUrl() {
        assertEquals("http://testagency.com", agency.getAgencyUrl());
        agency.setAgencyUrl("http://newtestagency.com");
        assertEquals("http://newtestagency.com", agency.getAgencyUrl());
        agency.setAgencyUrl(null);
        assertNull(agency.getAgencyUrl());
        agency.setAgencyUrl("");
        assertEquals("", agency.getAgencyUrl());
        agency.setAgencyUrl("invalid_url");
        assertEquals("invalid_url", agency.getAgencyUrl());
    }

    @Test
    public void testAgencyTimezone() {
        assertEquals("GMT", agency.getAgencyTimezone());
        agency.setAgencyTimezone("EST");
        assertEquals("EST", agency.getAgencyTimezone());
        agency.setAgencyTimezone(null);
        assertNull(agency.getAgencyTimezone());
        agency.setAgencyTimezone("");
        assertEquals("", agency.getAgencyTimezone());
    }

    @Test
    public void testAgencyPhone() {
        assertEquals("+1234567890", agency.getAgencyPhone());
        agency.setAgencyPhone("+0987654321");
        assertEquals("+0987654321", agency.getAgencyPhone());
        agency.setAgencyPhone(null);
        assertNull(agency.getAgencyPhone());
        agency.setAgencyPhone("");
        assertEquals("", agency.getAgencyPhone());
        agency.setAgencyPhone("invalid_phone");
        assertEquals("invalid_phone", agency.getAgencyPhone());
    }

    @Test
    public void testToString() {
        String expected = "Agency{agencyId='1', agencyName='Test Agency', agencyUrl='http://testagency.com', agencyTimezone='GMT', agencyPhone='+1234567890'}";
        assertEquals(expected, agency.toString());

        agency.setAgencyId("2");
        agency.setAgencyName("New Test Agency");
        agency.setAgencyUrl("http://newtestagency.com");
        agency.setAgencyTimezone("EST");
        agency.setAgencyPhone("+0987654321");

        expected = "Agency{agencyId='2', agencyName='New Test Agency', agencyUrl='http://newtestagency.com', agencyTimezone='EST', agencyPhone='+0987654321'}";
        assertEquals(expected, agency.toString());
    }
}
