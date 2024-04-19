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
-- Create the 'agency' table
CREATE TABLE agency (
    agency_id TEXT PRIMARY KEY,
    agency_name TEXT NOT NULL,
    agency_url TEXT NOT NULL,
    agency_timezone TEXT NOT NULL,
    agency_phone TEXT
);

-- Create the 'shapes' table
CREATE TABLE shapes (
    shape_id TEXT,
    shape_pt_sequence INTEGER,
    shape_pt_lat REAL,
    shape_pt_lon REAL,
    shape_dist_traveled REAL,
    PRIMARY KEY (shape_id, shape_pt_sequence)
);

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
-- Create the 'stops' table
CREATE TABLE stops (
    stop_id INTEGER PRIMARY KEY,
    stop_name TEXT NOT NULL,
    stop_lat REAL,
    stop_lon REAL
);

-- Index for stop_id in the 'stops' table
CREATE INDEX idx_stops_stop_id ON stops (stop_id);

-- Create the 'routes' table
CREATE TABLE routes (
    route_id INTEGER PRIMARY KEY,
    agency_id TEXT,
    route_short_name TEXT,
    route_long_name TEXT,
    route_type INTEGER
);

-- Index for route_id in the 'routes' table
CREATE INDEX idx_routes_route_id ON routes (route_id);

-- Create the 'trips' table
CREATE TABLE trips (
    trip_id INTEGER PRIMARY KEY,
    route_id INTEGER,
    service_id INTEGER,
    trip_headsign TEXT,
    direction_id INTEGER,
    FOREIGN KEY (route_id) REFERENCES routes (route_id)
);

-- Indexes for route_id and trip_id in the 'trips' table
CREATE INDEX idx_trips_route_id ON trips (route_id);
CREATE INDEX idx_trips_trip_id ON trips (trip_id);

-- Create the 'stop_times' table
CREATE TABLE stop_times (
    trip_id INTEGER,
    stop_id INTEGER,
    arrival_time TEXT,
    departure_time TEXT,
    stop_sequence INTEGER,
    pickup_type INTEGER,
    drop_off_type INTEGER,
    timepoint INTEGER,
    shape_dist_traveled REAL,
    fare_units_traveled REAL,
    PRIMARY KEY (trip_id, stop_id, stop_sequence),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    FOREIGN KEY (stop_id) REFERENCES stops (stop_id)
);

-- Indexes for trip_id and stop_id in the 'stop_times' table
CREATE INDEX idx_stop_times_trip_id ON stop_times (trip_id);
CREATE INDEX idx_stop_times_stop_id ON stop_times (stop_id);

-- Create the 'transfers' table
CREATE TABLE transfers (
    from_stop_id INTEGER,
    to_stop_id INTEGER,
    transfer_type INTEGER,
    min_transfer_time INTEGER,
    PRIMARY KEY (from_stop_id, to_stop_id),
    FOREIGN KEY (from_stop_id) REFERENCES stops (stop_id),
    FOREIGN KEY (to_stop_id) REFERENCES stops (stop_id)
);

-- Indexes for from_stop_id and to_stop_id in the 'transfers' table
CREATE INDEX idx_transfers_from_stop_id ON transfers (from_stop_id);
CREATE INDEX idx_transfers_to_stop_id ON transfers (to_stop_id);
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

