 CREATE TABLE IF NOT EXISTS reactor (
	id int PRIMARY KEY,
	name varchar(1000) null,
	type VARCHAR(50) null,
	model varchar(100) null,
	status_id int null,
	owner_id int null,
	operator_id int null,
	termal_capacity numeric null,
	first_grid_connection date null,
	shutdown_date date null,
	country_id int null
);

CREATE TABLE IF NOT EXISTS kium (
	reactor_id int,
	year int null,
	load_factor numeric null
);

CREATE TABLE IF NOT EXISTS operators (
	operator_id int PRIMARY KEY,
	operator_name varchar(1000) null
);

CREATE TABLE IF NOT EXISTS status (
	status_id int PRIMARY KEY,
	status_name varchar(1000) null
);

CREATE TABLE IF NOT EXISTS owners (
	owner_id int PRIMARY KEY,
	owner_name varchar(1000) null
);

CREATE TABLE IF NOT EXISTS regions (
	region_id int PRIMARY KEY,
	region_name varchar(1000) null
);

CREATE TABLE IF NOT EXISTS countries (
	country_id int PRIMARY KEY,
	region_id int null,
	country_name varchar(1000) null
);

CREATE TABLE IF NOT EXISTS burnup (
	reactor_type varchar,
	burnup numeric,
	first_load numeric
);