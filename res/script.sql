CREATE TABLE IF NOT EXISTS songs (
                                     id INTEGER PRIMARY KEY,
                                     artist TEXT NOT NULL,
                                     title TEXT NOT NULL,
                                     year INTEGER NOT NULL
);

INSERT OR REPLACE INTO songs (id, artist, title, year) VALUES
    (1,  'Queen',            'Bohemian Rhapsody',       1975),
    (2,  'Led Zeppelin',     'Stairway to Heaven',      1971),
    (3,  'Pink Floyd',       'Comfortably Numb',        1979),
    (4,  'The Beatles',      'Hey Jude',                1968),
    (5,  'The Beatles',      'Let It Be',               1970),
    (6,  'Nirvana',          'Smells Like Teen Spirit', 1991),
    (7,  'Michael Jackson',  'Billie Jean',             1982),
    (8,  'Prince',           'Purple Rain',             1984),
    (9,  'David Bowie',      'Heroes',                  1977),
    (10, 'Radiohead',        'Karma Police',            1997),
    (11, 'Amy Winehouse',    'Rehab',                   2006),
    (12, 'Daft Punk',        'Get Lucky',               2013);