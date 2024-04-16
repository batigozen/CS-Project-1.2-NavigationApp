# Transitor

This JavaFX application calculates and renders the distance between two postal codes in Maastricht.

## Overview

Transitor is a JavaFX application designed to calculate the distance between two postal codes in Maastricht and render it on a map interface. It provides a user-friendly interface for users to input the codes and visualize the distance between them, while being able to switch between transportation types (biking, walking).

![alt text](https://cdn.discordapp.com/attachments/741289368341315602/1220480620631949442/WhatsApp_Image_2024-03-21_at_19.12.45.jpeg?ex=660f1827&is=65fca327&hm=4407f49f8d8df474297b41e1f79cc126dc1393e89358c4df4d2600599b52b717&)

## Features

- Input two postal codes to calculate the distance between them.
- Visualize the calculated distance on a map interface.
- User-friendly JavaFX GUI for easy interaction.
- Create a route between multiple postal codes and render them at the same time.

## Database
#### Postal Codes Schema
```sql
-- Creating the district table
CREATE TABLE IF NOT EXISTS district (
    key INTEGER PRIMARY KEY,
    name TEXT
);

-- Creating the district_postalcodes table
CREATE TABLE IF NOT EXISTS district_postalcodes (
    district_key INTEGER,
    postalcode INTEGER CHECK (postalcode >= 1000 AND postalcode <= 9999),
    PRIMARY KEY (district_key, postalcode),
    FOREIGN KEY (district_key) REFERENCES district(key)
);

-- Creating the postcodes table
CREATE TABLE IF NOT EXISTS postcodes (
    key TEXT PRIMARY KEY,
    number INTEGER,
    longitude REAL,
    latitude REAL
);

-- Creating the neighborhood table
CREATE TABLE IF NOT EXISTS neighborhood (
    key TEXT PRIMARY KEY,
    name TEXT,
    district_key INTEGER,
    start_postcode TEXT,
    end_postcode TEXT,
    FOREIGN KEY (district_key) REFERENCES district(key),
    FOREIGN KEY (start_postcode) REFERENCES postcodes(key),
    FOREIGN KEY (end_postcode) REFERENCES postcodes(key)
);
```

#### Bus routes Schema
```sql
-- Agency Table
CREATE TABLE Agency (
    agency_id TEXT PRIMARY KEY,
    agency_name TEXT,
    agency_url TEXT,
    agency_timezone TEXT,
    agency_lang TEXT,
    agency_phone TEXT,
    agency_fare_url TEXT
);

-- Routes Table
CREATE TABLE Routes (
    route_id TEXT PRIMARY KEY,
    agency_id TEXT,
    route_short_name TEXT,
    route_long_name TEXT,
    route_desc TEXT,
    route_type INTEGER,
    route_url TEXT,
    route_color TEXT,
    route_text_color TEXT,
    FOREIGN KEY (agency_id) REFERENCES Agency(agency_id)
);
CREATE INDEX idx_routes_agency_id ON Routes(agency_id);

-- Trips Table
CREATE TABLE Trips (
    trip_id TEXT PRIMARY KEY,
    route_id TEXT,
    service_id TEXT,
    trip_headsign TEXT,
    direction_id INTEGER,
    block_id TEXT,
    shape_id TEXT,
    FOREIGN KEY (route_id) REFERENCES Routes(route_id),
    FOREIGN KEY (service_id) REFERENCES CalendarDates(service_id),
    FOREIGN KEY (shape_id) REFERENCES Shapes(shape_id)
);
CREATE INDEX idx_trips_route_id ON Trips(route_id);
CREATE INDEX idx_trips_service_id ON Trips(service_id);
CREATE INDEX idx_trips_shape_id ON Trips(shape_id);

-- Stops Table
CREATE TABLE Stops (
    stop_id TEXT PRIMARY KEY,
    stop_code TEXT,
    stop_name TEXT,
    stop_desc TEXT,
    stop_lat REAL,
    stop_lon REAL,
    zone_id TEXT,
    stop_url TEXT,
    location_type INTEGER,
    parent_station TEXT
);
CREATE INDEX idx_stops_zone_id ON Stops(zone_id);

-- Shapes Table
CREATE TABLE Shapes (
    shape_id TEXT PRIMARY KEY,
    shape_pt_lat REAL,
    shape_pt_lon REAL,
    shape_pt_sequence INTEGER,
    shape_dist_traveled REAL
);

-- Calendar Dates Table
CREATE TABLE CalendarDates (
    service_id TEXT,
    date TEXT,
    exception_type INTEGER,
    PRIMARY KEY (service_id, date)
);

-- Feed Info Table
CREATE TABLE FeedInfo (
    feed_publisher_name TEXT,
    feed_publisher_url TEXT,
    feed_lang TEXT,
    feed_start_date TEXT,
    feed_end_date TEXT,
    feed_version TEXT
);

-- Transfers Table
CREATE TABLE Transfers (
    from_stop_id TEXT,
    to_stop_id TEXT,
    from_route_id TEXT,
    to_route_id TEXT,
    from_trip_id TEXT,
    to_trip_id TEXT,
    transfer_type INTEGER,
    FOREIGN KEY (from_stop_id) REFERENCES Stops(stop_id),
    FOREIGN KEY (to_stop_id) REFERENCES Stops(stop_id),
    FOREIGN KEY (from_route_id) REFERENCES Routes(route_id),
    FOREIGN KEY (to_route_id) REFERENCES Routes(route_id),
    FOREIGN KEY (from_trip_id) REFERENCES Trips(trip_id),
    FOREIGN KEY (to_trip_id) REFERENCES Trips(trip_id)
);
CREATE INDEX idx_transfers_from_stop_id ON Transfers(from_stop_id);
CREATE INDEX idx_transfers_to_stop_id ON Transfers(to_stop_id);
CREATE INDEX idx_transfers_from_route_id ON Transfers(from_route_id);
CREATE INDEX idx_transfers_to_route_id ON Transfers(to_route_id);
CREATE INDEX idx_transfers_from_trip_id ON Transfers(from_trip_id);
CREATE INDEX idx_transfers_to_trip_id ON Transfers(to_trip_id);
```

## Usage

- Clone or download the repository to your local machine.
- Compile the project by executing the Gradle task `application/run`.
- Follow the on-screen instructions to input two postal codes and view the distance on the map.

## Credits

This project was developed by Group 6, consisting of the following members:

- Ahmed Mukhtar 
- Alexandru-Ionuț Cioc
- Anton Haarmann
- Bati Gozen
- Botond Istvan Moksony
- David Henry Francis Wicker
- Vilmos Udvari

