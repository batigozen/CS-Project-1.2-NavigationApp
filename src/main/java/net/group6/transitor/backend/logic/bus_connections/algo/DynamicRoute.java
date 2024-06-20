package net.group6.transitor.backend.logic.bus_connections.algo;

import java.sql.SQLException;
import java.util.*;

import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;
import lombok.Setter;
import net.group6.transitor.backend.database.SQLInterface;
import net.group6.transitor.backend.models.bus.Stop;
import net.group6.transitor.backend.models.routing.Coordinate;

@Getter
@Setter
public class DynamicRoute {
    private Coordinate from, to;
    private String fromId, toId;
    private double weight;
    private HikariDataSource ds;
    private Set<Integer> routeIds;

    public DynamicRoute(HikariDataSource ds, Set<Integer> routeIds, String fromId, String toId, double weight) {
        this.fromId = fromId;
        this.toId = toId;
        this.weight = weight;
        this.ds = ds;
        this.routeIds = new HashSet<>(routeIds);
    }

    public void addRouteId(int routeId) {
        routeIds.add(routeId);
    }

    public Coordinate getFrom() {
        try {
            return SQLInterface.getStop(ds, fromId).getCoordinate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Stop getStopFrom() {
        try {
            return SQLInterface.getStop(ds, fromId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Stop getStopTo() {
        try {
            return SQLInterface.getStop(ds, toId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Coordinate getTo() {
        try {
            return SQLInterface.getStop(ds, toId).getCoordinate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    @Override
    public String toString() {
        return "[" + getStopFrom().getStopName() + " -> " + getStopTo().getStopName() + " on: " + 
        routeIds.stream().map(id -> {
            try {
                return SQLInterface.getBusRouteById(ds, id).getRouteShortName() + " ";
            } catch (SQLException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return "";
            }
        }).toList().toString() + "]";
    }
}