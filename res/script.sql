CREATE TABLE IF NOT EXISTS books (
                                     id INTEGER PRIMARY KEY,
                                     author TEXT NOT NULL,
                                     title TEXT NOT NULL,
                                     year INTEGER NOT NULL
);

INSERT OR REPLACE INTO books (id, author, title, year) VALUES
    (1,  'Gabriel García Márquez', 'Cien años de soledad',        1967),
    (2,  'Miguel de Cervantes',    'Don Quijote de la Mancha',    1605),
    (3,  'George Orwell',          '1984',                        1949),
    (4,  'George Orwell',          'Rebelión en la granja',       1945),
    (5,  'Jane Austen',            'Orgullo y prejuicio',         1813),
    (6,  'Franz Kafka',            'La metamorfosis',             1915),
    (7,  'Antoine de Saint-Exupéry', 'El principito',             1943),
    (8,  'Mary Shelley',           'Frankenstein',                1818),
    (9,  'Ray Bradbury',           'Fahrenheit 451',              1953),
    (10, 'Aldous Huxley',          'Un mundo feliz',              1932),
    (11, 'Carlos Ruiz Zafón',      'La sombra del viento',        2001),
    (12, 'Isabel Allende',         'La casa de los espíritus',    1982);