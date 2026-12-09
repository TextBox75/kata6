CREATE TABLE IF NOT EXISTS cars (
                                    id INTEGER PRIMARY KEY,
                                    brand TEXT NOT NULL,
                                    model TEXT NOT NULL,
                                    year INTEGER NOT NULL
);

INSERT OR REPLACE INTO cars (id, brand, model, year) VALUES
    (1,  'Toyota',        'Corolla',     2018),
    (2,  'Volkswagen',    'Golf',        2015),
    (3,  'Ford',          'Focus',       2012),
    (4,  'Seat',          'Ibiza',       2020),
    (5,  'Renault',       'Clio',        2017),
    (6,  'BMW',           'Serie 3',     2019),
    (7,  'Audi',          'A4',          2016),
    (8,  'Mercedes-Benz', 'Clase A',     2021),
    (9,  'Honda',         'Civic',       2014),
    (10, 'Peugeot',       '208',         2022),
    (11, 'Tesla',         'Model 3',     2023),
    (12, 'Nissan',        'Qashqai',     2013);