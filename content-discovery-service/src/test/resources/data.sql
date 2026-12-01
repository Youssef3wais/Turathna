INSERT INTO places (id, title, description, location) VALUES
(1, 'The Egyptian Museum', 'A major museum of Egyptian antiquities', 'Cairo');

INSERT INTO places (id, title, description, location) VALUES
(2, 'Luxor Temple', 'An ancient Egyptian temple complex', 'Luxor');

INSERT INTO places (id, title, description, location) VALUES
(3, 'Giza Pyramids', 'Ancient pyramids and monuments', 'Giza');

INSERT INTO posts (id, title, body, place_id) VALUES
(1, 'Museum guide', 'An overview of the museum.', 1);
INSERT INTO posts (id, title, body, place_id) VALUES
(2, 'Museum collections', 'Highlights from the collection.', 1);
INSERT INTO posts (id, title, body, place_id) VALUES
(3, 'Luxor guide', 'A guide to the temple.', 2);
INSERT INTO posts (id, title, body, place_id) VALUES
(4, 'Luxor history', 'The history of Luxor.', 2);
INSERT INTO posts (id, title, body, place_id) VALUES
(5, 'Giza guide', 'A guide to the pyramids.', 3);
