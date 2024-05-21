package net.group6.transitor.backend.models.bus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BusRouteTest {
    private BusRoute busRoute;

    @BeforeEach
    public void setUp() {
        busRoute = new BusRoute(1, "1", "ShortName", "LongName", "Desc", 1, "#FFFFFF", "#000000", "http://routeurl.com");
    }

    @Test
    public void testConstructorInitialization() {
        assertEquals(1, busRoute.getRouteId());
        assertEquals("1", busRoute.getAgencyId());
        assertEquals("ShortName", busRoute.getRouteShortName());
        assertEquals("LongName", busRoute.getRouteLongName());
        assertEquals("Desc", busRoute.getRouteDesc());
        assertEquals(1, busRoute.getRouteType());
        assertEquals("#FFFFFF", busRoute.getRouteColor());
        assertEquals("#000000", busRoute.getRouteTextColor());
        assertEquals("http://routeurl.com", busRoute.getRouteUrl());
    }

    @Test
    public void testRouteId() {
        assertEquals(1, busRoute.getRouteId());
        busRoute.setRouteId(2);
        assertEquals(2, busRoute.getRouteId());
        busRoute.setRouteId(null);
        assertNull(busRoute.getRouteId());
    }

    @Test
    public void testAgencyId() {
        assertEquals("1", busRoute.getAgencyId());
        busRoute.setAgencyId("2");
        assertEquals("2", busRoute.getAgencyId());
        busRoute.setAgencyId(null);
        assertNull(busRoute.getAgencyId());
    }

    @Test
    public void testRouteShortName() {
        assertEquals("ShortName", busRoute.getRouteShortName());
        busRoute.setRouteShortName("NewShortName");
        assertEquals("NewShortName", busRoute.getRouteShortName());
        busRoute.setRouteShortName(null);
        assertNull(busRoute.getRouteShortName());
    }

    @Test
    public void testRouteLongName() {
        assertEquals("LongName", busRoute.getRouteLongName());
        busRoute.setRouteLongName("NewLongName");
        assertEquals("NewLongName", busRoute.getRouteLongName());
        busRoute.setRouteLongName(null);
        assertNull(busRoute.getRouteLongName());
    }

    @Test
    public void testRouteDesc() {
        assertEquals("Desc", busRoute.getRouteDesc());
        busRoute.setRouteDesc("NewDesc");
        assertEquals("NewDesc", busRoute.getRouteDesc());
        busRoute.setRouteDesc(null);
        assertNull(busRoute.getRouteDesc());
    }

    @Test
    public void testRouteType() {
        assertEquals(1, busRoute.getRouteType());
        busRoute.setRouteType(2);
        assertEquals(2, busRoute.getRouteType());
    }

    @Test
    public void testRouteColor() {
        assertEquals("#FFFFFF", busRoute.getRouteColor());
        busRoute.setRouteColor("#FF5733");
        assertEquals("#FF5733", busRoute.getRouteColor());
        busRoute.setRouteColor(null);
        assertNull(busRoute.getRouteColor());
        busRoute.setRouteColor("");
        assertEquals("", busRoute.getRouteColor());
        busRoute.setRouteColor("invalidColor");
        assertEquals("invalidColor", busRoute.getRouteColor());
    }

    @Test
    public void testRouteTextColor() {
        assertEquals("#000000", busRoute.getRouteTextColor());
        busRoute.setRouteTextColor("#333333");
        assertEquals("#333333", busRoute.getRouteTextColor());
        busRoute.setRouteTextColor(null);
        assertNull(busRoute.getRouteTextColor());
        busRoute.setRouteTextColor("");
        assertEquals("", busRoute.getRouteTextColor());
        busRoute.setRouteTextColor("invalidColor");
        assertEquals("invalidColor", busRoute.getRouteTextColor());
    }

    @Test
    public void testRouteUrl() {
        assertEquals("http://routeurl.com", busRoute.getRouteUrl());
        busRoute.setRouteUrl("http://newrouteurl.com");
        assertEquals("http://newrouteurl.com", busRoute.getRouteUrl());
        busRoute.setRouteUrl(null);
        assertNull(busRoute.getRouteUrl());
        busRoute.setRouteUrl("");
        assertEquals("", busRoute.getRouteUrl());
        busRoute.setRouteUrl("invalidUrl");
        assertEquals("invalidUrl", busRoute.getRouteUrl());
    }

    @Test
    public void testToString() {
        String expected = "BusRoute{routeId=1, agencyId='1', routeShortName='ShortName', routeLongName='LongName', routeDesc='Desc', routeType=1, routeColor='#FFFFFF', routeTextColor='#000000', routeUrl='http://routeurl.com'}";
        assertEquals(expected, busRoute.toString());

        busRoute.setRouteId(2);
        busRoute.setAgencyId("2");
        busRoute.setRouteShortName("NewShortName");
        busRoute.setRouteLongName("NewLongName");
        busRoute.setRouteDesc("NewDesc");
        busRoute.setRouteType(2);
        busRoute.setRouteColor("#FF5733");
        busRoute.setRouteTextColor("#333333");
        busRoute.setRouteUrl("http://newrouteurl.com");

        expected = "BusRoute{routeId=2, agencyId='2', routeShortName='NewShortName', routeLongName='NewLongName', routeDesc='NewDesc', routeType=2, routeColor='#FF5733', routeTextColor='#333333', routeUrl='http://newrouteurl.com'}";
        assertEquals(expected, busRoute.toString());
    }
}
